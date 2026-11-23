package com.scoutscore.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.RankingEntry;
import com.scoutscore.models.TroopRegistration;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

// Gestion des compétitions par la commission : toutes les règles du cycle de vie sont ici
public class CompetitionAdminRepository {

    public static final int OK = 0;
    public static final int ERR_VALIDATION = 1;
    public static final int ERR_FINALIZED = 2;        // édition finalisée : plus de modification
    public static final int ERR_STATE = 3;            // statut incompatible avec l'action
    public static final int ERR_OTHER_ACTIVE = 4;     // une autre compétition est déjà active
    public static final int ERR_NO_ACTIVITIES = 5;    // aucune activité configurée
    public static final int ERR_PENDING = 6;          // des soumissions attendent une décision
    public static final int ERR_NOT_FINALIZED = 7;
    public static final int ERR_ALREADY_PUBLISHED = 8;
    public static final int ERR_HAS_SUBMISSIONS = 9;  // troupe qui a déjà déposé
    public static final int ERR_DB = 10;

    private interface Work {
        int run(SQLiteDatabase db);
    }

    private final Context context;
    private final DatabaseHelper dbHelper;

    public CompetitionAdminRepository(Context context) {
        this.context = context;
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // ===================== LECTURE =====================

    public int countPending(int competitionId) {
        return (int) DatabaseUtils.queryNumEntries(dbHelper.getReadableDatabase(),
                DatabaseHelper.TABLE_SUBMISSIONS, "competitionId = ? AND status IN (?, ?)",
                new String[]{String.valueOf(competitionId), Constants.STATUS_SUBMITTED,
                        Constants.STATUS_UNDER_EVALUATION});
    }

    // Toutes les troupes actives, avec leur état d'inscription à cette compétition
    public List<TroopRegistration> getTroopRegistrations(int competitionId) {
        List<TroopRegistration> list = new ArrayList<>();
        String sql = "SELECT t.id, t.name, t.groupName, "
                + "CASE WHEN ct.id IS NULL THEN 0 ELSE 1 END "
                + "FROM TROOPS t LEFT JOIN COMPETITION_TROOPS ct "
                + "ON ct.troopId = t.id AND ct.competitionId = ? "
                + "WHERE t.active = 1 ORDER BY t.name";
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(sql,
                new String[]{String.valueOf(competitionId)})) {
            while (c.moveToNext()) {
                TroopRegistration r = new TroopRegistration();
                r.setTroopId(c.getInt(0));
                r.setTroopName(c.getString(1));
                r.setGroupName(c.getString(2));
                r.setRegistered(c.getInt(3) == 1);
                list.add(r);
            }
        }
        return list;
    }

    // ===================== CRÉATION ET MODIFICATION =====================

    public int create(String title, int year, String startDate, String endDate) {
        if (!isValid(title, year, startDate, endDate)) {
            return ERR_VALIDATION;
        }
        ContentValues v = new ContentValues();
        v.put("title", title.trim());
        v.put("year", year);
        v.put("startDate", startDate);
        v.put("endDate", endDate);
        v.put("status", Constants.COMPETITION_INACTIVE);   // une nouvelle édition n'est jamais active d'office
        v.put("registrationOpen", 0);
        v.put("submissionsOpen", 0);
        v.put("rankingPublished", 0);
        try {
            dbHelper.getWritableDatabase().insertOrThrow(DatabaseHelper.TABLE_COMPETITIONS, null, v);
            return OK;
        } catch (RuntimeException e) {
            return ERR_DB;
        }
    }

    public int update(int id, String title, int year, String startDate, String endDate) {
        if (!isValid(title, year, startDate, endDate)) {
            return ERR_VALIDATION;
        }
        return inTransaction(db -> {
            String status = statusOf(db, id);
            if (status == null) {
                return ERR_STATE;
            }
            if (Constants.COMPETITION_FINALIZED.equals(status)) {
                return ERR_FINALIZED;
            }
            ContentValues v = new ContentValues();
            v.put("title", title.trim());
            v.put("year", year);
            v.put("startDate", startDate);
            v.put("endDate", endDate);
            db.update(DatabaseHelper.TABLE_COMPETITIONS, v, "id = ?", new String[]{String.valueOf(id)});
            return OK;
        });
    }

    private boolean isValid(String title, int year, String startDate, String endDate) {
        return title != null && !title.trim().isEmpty()
                && year >= 2000 && year <= 2100
                && DateUtils.isValidDate(startDate) && DateUtils.isValidDate(endDate)
                && DateUtils.isEndNotBeforeStart(startDate, endDate);
    }

    // ===================== PARAMÈTRES =====================

    public int setRegistrationOpen(int id, boolean open) {
        return setFlag(id, "registrationOpen", open);
    }

    public int setSubmissionsOpen(int id, boolean open) {
        return setFlag(id, "submissionsOpen", open);
    }

    private int setFlag(int id, String column, boolean value) {
        return inTransaction(db -> {
            String status = statusOf(db, id);
            if (status == null) {
                return ERR_STATE;
            }
            if (Constants.COMPETITION_FINALIZED.equals(status)) {
                return ERR_FINALIZED;
            }
            ContentValues v = new ContentValues();
            v.put(column, value ? 1 : 0);
            db.update(DatabaseHelper.TABLE_COMPETITIONS, v, "id = ?", new String[]{String.valueOf(id)});
            return OK;
        });
    }

    // ===================== CYCLE DE VIE =====================

    // INACTIVE -> ACTIVE : une seule compétition active à la fois, avec au moins une activité
    public int activate(int id) {
        return inTransaction(db -> {
            String status = statusOf(db, id);
            if (status == null) {
                return ERR_STATE;
            }
            if (Constants.COMPETITION_FINALIZED.equals(status)) {
                return ERR_FINALIZED;
            }
            if (!Constants.COMPETITION_INACTIVE.equals(status)) {
                return ERR_STATE;
            }
            if (DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_COMPETITIONS,
                    "status = ?", new String[]{Constants.COMPETITION_ACTIVE}) > 0) {
                return ERR_OTHER_ACTIVE;
            }
            if (DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_COMPETITION_ACTIVITIES,
                    "competitionId = ? AND status = ?",
                    new String[]{String.valueOf(id), Constants.COMP_ACTIVITY_ACTIVE}) == 0) {
                return ERR_NO_ACTIVITIES;
            }
            return setStatus(db, id, Constants.COMPETITION_ACTIVE);
        });
    }

    // ACTIVE -> INACTIVE
    public int deactivate(int id) {
        return inTransaction(db -> {
            String status = statusOf(db, id);
            if (Constants.COMPETITION_FINALIZED.equals(status)) {
                return ERR_FINALIZED;
            }
            if (!Constants.COMPETITION_ACTIVE.equals(status)) {
                return ERR_STATE;
            }
            return setStatus(db, id, Constants.COMPETITION_INACTIVE);
        });
    }

    // ACTIVE -> FINALIZED : inscriptions et dépôts fermés pour toujours
    public int finalizeCompetition(int id, int actorId) {
        return inTransaction(db -> {
            String status = statusOf(db, id);
            if (Constants.COMPETITION_FINALIZED.equals(status)) {
                return ERR_FINALIZED;
            }
            if (!Constants.COMPETITION_ACTIVE.equals(status)) {
                return ERR_STATE;
            }
            // On ne ferme pas une édition tant que des soumissions attendent une décision
            if (DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_SUBMISSIONS,
                    "competitionId = ? AND status IN (?, ?)",
                    new String[]{String.valueOf(id), Constants.STATUS_SUBMITTED,
                            Constants.STATUS_UNDER_EVALUATION}) > 0) {
                return ERR_PENDING;
            }
            ContentValues v = new ContentValues();
            v.put("status", Constants.COMPETITION_FINALIZED);
            v.put("registrationOpen", 0);
            v.put("submissionsOpen", 0);
            db.update(DatabaseHelper.TABLE_COMPETITIONS, v, "id = ?", new String[]{String.valueOf(id)});
            AuditRepository.log(db, actorId, Constants.AUDIT_FINALIZE_COMPETITION, id, "competition=" + id);
            return OK;
        });
    }

    // Publie le classement final : il est COPIÉ dans FINAL_RANKING puis figé.
    // Tout est fait dans une transaction : le classement publié est complet ou n'existe pas.
    public int publishRanking(int id, int actorId) {
        return inTransaction(db -> {
            int published = 0;
            String status = null;
            try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITIONS,
                    new String[]{"status", "rankingPublished"}, "id = ?",
                    new String[]{String.valueOf(id)}, null, null, null)) {
                if (c.moveToFirst()) {
                    status = c.getString(0);
                    published = c.getInt(1);
                }
            }
            if (status == null) {
                return ERR_STATE;
            }
            if (!Constants.COMPETITION_FINALIZED.equals(status)) {
                return ERR_NOT_FINALIZED;
            }
            if (published == 1) {
                return ERR_ALREADY_PUBLISHED;
            }

            // Photographie du classement au moment de la publication
            List<RankingEntry> entries = new RankingRepository(context).computeProvisional(id);
            for (RankingEntry e : entries) {
                ContentValues v = new ContentValues();
                v.put("competitionId", id);
                v.put("troopId", e.getTroopId());
                v.put("totalScore", e.getTotalScore());
                v.put("rankPosition", e.getRankPosition());
                db.insertOrThrow(DatabaseHelper.TABLE_FINAL_RANKING, null, v);
            }

            ContentValues flag = new ContentValues();
            flag.put("rankingPublished", 1);
            db.update(DatabaseHelper.TABLE_COMPETITIONS, flag, "id = ?", new String[]{String.valueOf(id)});

            // Chaque troupe classée est prévenue
            NotificationRepository notifications = new NotificationRepository(context);
            UserRepository users = new UserRepository(context);
            for (RankingEntry e : entries) {
                for (int userId : users.getTroopUserIds(e.getTroopId())) {
                    notifications.create(userId, Constants.NOTIF_RANKING_PUBLISHED, id);
                }
            }

            AuditRepository.log(db, actorId, Constants.AUDIT_PUBLISH_RANKING, id,
                    "troops=" + entries.size());
            return OK;
        });
    }

    // ===================== TROUPES PARTICIPANTES =====================

    public int setTroopRegistered(int competitionId, int troopId, boolean registered) {
        return inTransaction(db -> {
            String status = statusOf(db, competitionId);
            if (status == null) {
                return ERR_STATE;
            }
            if (Constants.COMPETITION_FINALIZED.equals(status)) {
                return ERR_FINALIZED;
            }
            String[] args = {String.valueOf(competitionId), String.valueOf(troopId)};

            if (registered) {
                if (DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_COMPETITION_TROOPS,
                        "competitionId = ? AND troopId = ?", args) == 0) {
                    ContentValues v = new ContentValues();
                    v.put("competitionId", competitionId);
                    v.put("troopId", troopId);
                    v.put("registeredAt", DateUtils.now());
                    db.insertOrThrow(DatabaseHelper.TABLE_COMPETITION_TROOPS, null, v);
                }
                return OK;
            }

            // Une troupe qui a déjà déposé ne peut plus être retirée (on garde ses données)
            if (DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_SUBMISSIONS,
                    "competitionId = ? AND troopId = ?", args) > 0) {
                return ERR_HAS_SUBMISSIONS;
            }
            db.delete(DatabaseHelper.TABLE_COMPETITION_TROOPS,
                    "competitionId = ? AND troopId = ?", args);
            return OK;
        });
    }

    // ===================== OUTILS =====================

    private int inTransaction(Work work) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result;
        db.beginTransaction();
        try {
            result = work.run(db);
            if (result == OK) {
                db.setTransactionSuccessful();
            }
        } catch (RuntimeException e) {
            result = ERR_DB;
        } finally {
            db.endTransaction();   // annule tout si setTransactionSuccessful n'a pas été appelé
        }
        return result;
    }

    private String statusOf(SQLiteDatabase db, int id) {
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITIONS, new String[]{"status"},
                "id = ?", new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? c.getString(0) : null;
        }
    }

    private int setStatus(SQLiteDatabase db, int id, String newStatus) {
        ContentValues v = new ContentValues();
        v.put("status", newStatus);
        db.update(DatabaseHelper.TABLE_COMPETITIONS, v, "id = ?", new String[]{String.valueOf(id)});
        return OK;
    }
}