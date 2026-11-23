package com.scoutscore.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.utils.Constants;

import java.util.ArrayList;
import java.util.List;

// Associe des activités du catalogue à une compétition, en COPIANT leurs règles
public class CompetitionConfigRepository {

    public static final int OK = 0;
    public static final int ERR_VALIDATION = 1;
    public static final int ERR_FINALIZED = 2;
    public static final int ERR_STATE = 3;
    public static final int ERR_DUPLICATE = 4;
    public static final int ERR_HAS_SUBMISSIONS = 5;
    public static final int ERR_DB = 6;

    private interface Work {
        int run(SQLiteDatabase db);
    }

    private final DatabaseHelper dbHelper;

    public CompetitionConfigRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // Ajoute une activité du catalogue à la compétition.
    // C'est ICI que se fait la copie figée : titre, description, catégorie, maximum, critères.
    public int addActivity(int competitionId, int activityId, String type) {
        return inTransaction(db -> {
            String status = competitionStatus(db, competitionId);
            if (status == null) {
                return ERR_STATE;
            }
            if (Constants.COMPETITION_FINALIZED.equals(status)) {
                return ERR_FINALIZED;
            }
            if (!Constants.ACTIVITY_MANDATORY.equals(type) && !Constants.ACTIVITY_BONUS.equals(type)) {
                return ERR_VALIDATION;
            }
            if (DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_COMPETITION_ACTIVITIES,
                    "competitionId = ? AND activityId = ?",
                    new String[]{String.valueOf(competitionId), String.valueOf(activityId)}) > 0) {
                return ERR_DUPLICATE;
            }

            // 1. Lire l'activité du catalogue (elle doit exister et être active)
            String title;
            String description;
            String category;
            double maxPoints;
            try (Cursor c = db.query(DatabaseHelper.TABLE_ACTIVITY_CATALOG,
                    new String[]{"title", "description", "category", "maxPoints", "active"},
                    "id = ?", new String[]{String.valueOf(activityId)}, null, null, null)) {
                if (!c.moveToFirst() || c.getInt(4) != 1) {
                    return ERR_STATE;
                }
                title = c.getString(0);
                description = c.getString(1);
                category = c.getString(2);
                maxPoints = c.getDouble(3);
            }

            // 2. Lire ses critères (au moins un)
            List<ContentValues> copies = new ArrayList<>();
            try (Cursor c = db.query(DatabaseHelper.TABLE_CRITERIA,
                    new String[]{"id", "name", "description", "maxPoints", "bienPercentage",
                            "moyenPercentage", "mediocrePercentage"},
                    "activityId = ?", new String[]{String.valueOf(activityId)}, null, null, "id")) {
                while (c.moveToNext()) {
                    ContentValues cc = new ContentValues();
                    cc.put("criterionId", c.getInt(0));   // origine, pour mémoire
                    cc.put("name", c.getString(1));
                    cc.put("description", c.getString(2));
                    cc.put("maxPoints", c.getDouble(3));
                    cc.put("bienPercentage", c.getDouble(4));
                    cc.put("moyenPercentage", c.getDouble(5));
                    cc.put("mediocrePercentage", c.getDouble(6));
                    copies.add(cc);
                }
            }
            if (copies.isEmpty()) {
                return ERR_VALIDATION;
            }

            // 3. Écrire les copies figées
            ContentValues ca = new ContentValues();
            ca.put("competitionId", competitionId);
            ca.put("activityId", activityId);
            ca.put("activityType", type);
            ca.put("titleSnapshot", title);
            ca.put("descriptionSnapshot", description);
            ca.put("categorySnapshot", category);
            ca.put("maxPointsSnapshot", maxPoints);
            ca.put("status", Constants.COMP_ACTIVITY_ACTIVE);
            long competitionActivityId =
                    db.insertOrThrow(DatabaseHelper.TABLE_COMPETITION_ACTIVITIES, null, ca);

            for (ContentValues cc : copies) {
                cc.put("competitionActivityId", competitionActivityId);
                db.insertOrThrow(DatabaseHelper.TABLE_COMPETITION_CRITERIA, null, cc);
            }
            return OK;
        });
    }

    // Obligatoire <-> bonus
    public int setType(int competitionActivityId, String type) {
        return update(competitionActivityId, "activityType", type,
                Constants.ACTIVITY_MANDATORY.equals(type) || Constants.ACTIVITY_BONUS.equals(type));
    }

    // Visible ou masquée pour les troupes
    public int setVisible(int competitionActivityId, boolean visible) {
        return update(competitionActivityId, "status",
                visible ? Constants.COMP_ACTIVITY_ACTIVE : Constants.COMP_ACTIVITY_INACTIVE, true);
    }

    private int update(int competitionActivityId, String column, String value, boolean valid) {
        if (!valid) {
            return ERR_VALIDATION;
        }
        return inTransaction(db -> {
            String status = competitionStatusOfActivity(db, competitionActivityId);
            if (status == null) {
                return ERR_STATE;
            }
            if (Constants.COMPETITION_FINALIZED.equals(status)) {
                return ERR_FINALIZED;
            }
            ContentValues v = new ContentValues();
            v.put(column, value);
            db.update(DatabaseHelper.TABLE_COMPETITION_ACTIVITIES, v, "id = ?",
                    new String[]{String.valueOf(competitionActivityId)});
            return OK;
        });
    }

    // Retire l'activité de la compétition (ses critères copiés partent avec elle).
    // Refusé si des troupes ont déjà déposé : on ne détruit jamais de données d'évaluation.
    public int remove(int competitionActivityId) {
        return inTransaction(db -> {
            String status = competitionStatusOfActivity(db, competitionActivityId);
            if (status == null) {
                return ERR_STATE;
            }
            if (Constants.COMPETITION_FINALIZED.equals(status)) {
                return ERR_FINALIZED;
            }
            if (DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_SUBMISSIONS,
                    "competitionActivityId = ?", new String[]{String.valueOf(competitionActivityId)}) > 0) {
                return ERR_HAS_SUBMISSIONS;
            }
            db.delete(DatabaseHelper.TABLE_COMPETITION_ACTIVITIES, "id = ?",
                    new String[]{String.valueOf(competitionActivityId)});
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
            db.endTransaction();
        }
        return result;
    }

    private String competitionStatus(SQLiteDatabase db, int competitionId) {
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITIONS, new String[]{"status"},
                "id = ?", new String[]{String.valueOf(competitionId)}, null, null, null)) {
            return c.moveToFirst() ? c.getString(0) : null;
        }
    }

    private String competitionStatusOfActivity(SQLiteDatabase db, int competitionActivityId) {
        String sql = "SELECT c.status FROM COMPETITION_ACTIVITIES ca "
                + "JOIN COMPETITIONS c ON c.id = ca.competitionId WHERE ca.id = ?";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(competitionActivityId)})) {
            return c.moveToFirst() ? c.getString(0) : null;
        }
    }
}