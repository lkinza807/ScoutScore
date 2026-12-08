package com.scoutscore.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.Submission;
import com.scoutscore.models.SubmissionSummary;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.DateUtils;
import com.scoutscore.utils.SubmissionStatusRules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubmissionRepository {

    private final Context context;
    private final DatabaseHelper dbHelper;

    public SubmissionRepository(Context context) {
        this.context = context;
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // ===================== LECTURE =====================

    // Total des points VALIDÉS d'une troupe pour une compétition
    public double getValidatedTotal(int troopId, int competitionId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT COALESCE(SUM(sc.finalScore), 0) FROM SCORES sc "
                + "JOIN SUBMISSIONS s ON s.id = sc.submissionId "
                + "WHERE s.troopId = ? AND s.competitionId = ? AND s.status = ?";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(troopId),
                String.valueOf(competitionId), Constants.STATUS_VALIDATED})) {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        }
    }

    public int countByStatus(int troopId, int competitionId, String status) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return (int) DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_SUBMISSIONS,
                "troopId = ? AND competitionId = ? AND status = ?",
                new String[]{String.valueOf(troopId), String.valueOf(competitionId), status});
    }

    // Soumissions envoyées qui attendent une décision de la commission
    public int countPending(int troopId, int competitionId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return (int) DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_SUBMISSIONS,
                "troopId = ? AND competitionId = ? AND status IN (?, ?)",
                new String[]{String.valueOf(troopId), String.valueOf(competitionId),
                        Constants.STATUS_SUBMITTED, Constants.STATUS_UNDER_EVALUATION});
    }

    // La soumission d'une troupe pour une activité (null si elle n'a rien commencé)
    public Submission getByTroopAndActivity(int troopId, int competitionActivityId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_SUBMISSIONS, null,
                "troopId = ? AND competitionActivityId = ?",
                new String[]{String.valueOf(troopId), String.valueOf(competitionActivityId)},
                null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    // Statut de la troupe pour chaque activité : id de l'activité -> statut
    public Map<Integer, String> getStatusByActivity(int troopId, int competitionId) {
        Map<Integer, String> map = new HashMap<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_SUBMISSIONS,
                new String[]{"competitionActivityId", "status"},
                "troopId = ? AND competitionId = ?",
                new String[]{String.valueOf(troopId), String.valueOf(competitionId)},
                null, null, null)) {
            while (c.moveToNext()) {
                map.put(c.getInt(0), c.getString(1));
            }
        }
        return map;
    }

    // Soumissions d'une troupe, les plus récentes d'abord (limit <= 0 : toutes)
    public List<SubmissionSummary> getSummariesByTroop(int troopId, int competitionId, int limit) {
        List<SubmissionSummary> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT s.id, s.competitionActivityId, s.status, s.submittedAt, "
                + "s.completionDate, s.reviewComment, ca.titleSnapshot, ca.activityType, "
                + "ca.maxPointsSnapshot, sc.finalScore "
                + "FROM SUBMISSIONS s "
                + "JOIN COMPETITION_ACTIVITIES ca ON ca.id = s.competitionActivityId "
                + "LEFT JOIN SCORES sc ON sc.submissionId = s.id AND s.status = ? "
                + "WHERE s.troopId = ? AND s.competitionId = ? "
                + "ORDER BY s.id DESC"
                + (limit > 0 ? " LIMIT " + limit : "");
        try (Cursor c = db.rawQuery(sql, new String[]{Constants.STATUS_VALIDATED,
                String.valueOf(troopId), String.valueOf(competitionId)})) {
            while (c.moveToNext()) {
                SubmissionSummary s = new SubmissionSummary();
                s.setSubmissionId(c.getInt(0));
                s.setCompetitionActivityId(c.getInt(1));
                s.setStatus(c.getString(2));
                String submittedAt = c.getString(3);
                s.setDate(submittedAt != null ? submittedAt : c.getString(4));
                s.setReviewComment(c.getString(5));
                s.setActivityTitle(c.getString(6));
                s.setActivityType(c.getString(7));
                s.setMaxPoints(c.getDouble(8));
                s.setPoints(c.isNull(9) ? null : c.getDouble(9));
                list.add(s);
            }
        }
        return list;
    }

    // ===================== ÉCRITURE (côté troupe) =====================

    // Crée un brouillon (id == 0) ou met à jour une soumission modifiable.
    // Retourne l'id de la soumission, ou -1 si l'enregistrement est refusé.
    public long save(Submission s, int troopId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("description", s.getDescription());
        v.put("completionDate", s.getCompletionDate());
        v.put("achievedObjectives", s.getAchievedObjectives());

        if (s.getId() == 0) {
            // La troupe doit être inscrite à la compétition
            if (DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_COMPETITION_TROOPS,
                    "competitionId = ? AND troopId = ?",
                    new String[]{String.valueOf(s.getCompetitionId()), String.valueOf(troopId)}) == 0) {
                return -1;
            }
            // Les dépôts doivent être ouverts (compétition active, dépôts ouverts)
            if (!isOpenForSubmissions(db, s.getCompetitionId())) {
                return -1;
            }
            v.put("competitionId", s.getCompetitionId());
            v.put("competitionActivityId", s.getCompetitionActivityId());
            v.put("troopId", troopId);   // toujours celui de la session, jamais celui d'un Intent
            v.put("status", Constants.STATUS_DRAFT);
            return db.insertOrThrow(DatabaseHelper.TABLE_SUBMISSIONS, null, v);
        }

        // Mise à jour : seulement pour sa propre soumission, et si elle est modifiable
        int rows = db.update(DatabaseHelper.TABLE_SUBMISSIONS, v,
                "id = ? AND troopId = ? AND status IN (?, ?) AND competitionId IN "
                        + "(SELECT id FROM COMPETITIONS WHERE submissionsOpen = 1 AND status = 'ACTIVE')",
                new String[]{String.valueOf(s.getId()), String.valueOf(troopId),
                        Constants.STATUS_DRAFT, Constants.STATUS_REVISION_REQUESTED});
        return rows > 0 ? s.getId() : -1;
    }

    // Envoie la soumission à la commission : statut SUBMITTED + notification, en une transaction
    public boolean submit(int submissionId, int troopId) {
        Submission current = findForTroop(submissionId, troopId);
        if (current == null
                || !SubmissionStatusRules.canTransition(current.getStatus(), Constants.STATUS_SUBMITTED)
                || !isOpenForSubmissions(dbHelper.getReadableDatabase(), current.getCompetitionId())) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("status", Constants.STATUS_SUBMITTED);
        v.put("submittedAt", DateUtils.now());
        v.putNull("reviewComment");   // l'ancien commentaire de la commission n'a plus lieu d'être

        boolean success = false;
        db.beginTransaction();
        try {
            int rows = db.update(DatabaseHelper.TABLE_SUBMISSIONS, v, "id = ? AND troopId = ?",
                    new String[]{String.valueOf(submissionId), String.valueOf(troopId)});
            if (rows == 1) {
                new NotificationRepository(context)
                        .notifyCommission(Constants.NOTIF_SUBMISSION_RECEIVED, submissionId);
                db.setTransactionSuccessful();
                success = true;
            }
        } finally {
            db.endTransaction();   // annule tout si setTransactionSuccessful n'a pas été appelé
        }
        return success;
    }

    // ===================== OUTILS =====================

    private Submission findForTroop(int submissionId, int troopId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_SUBMISSIONS, null,
                "id = ? AND troopId = ?",
                new String[]{String.valueOf(submissionId), String.valueOf(troopId)},
                null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }
    // Les dépôts sont-ils ouverts pour cette compétition ?
    private boolean isOpenForSubmissions(SQLiteDatabase db, int competitionId) {
        return DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_COMPETITIONS,
                "id = ? AND submissionsOpen = 1 AND status = ?",
                new String[]{String.valueOf(competitionId), Constants.COMPETITION_ACTIVE}) > 0;
    }
    private Submission fromCursor(Cursor c) {
        Submission s = new Submission();
        s.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        s.setCompetitionId(c.getInt(c.getColumnIndexOrThrow("competitionId")));
        s.setCompetitionActivityId(c.getInt(c.getColumnIndexOrThrow("competitionActivityId")));
        s.setTroopId(c.getInt(c.getColumnIndexOrThrow("troopId")));
        s.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
        s.setCompletionDate(c.getString(c.getColumnIndexOrThrow("completionDate")));
        s.setAchievedObjectives(c.getString(c.getColumnIndexOrThrow("achievedObjectives")));
        s.setReviewComment(c.getString(c.getColumnIndexOrThrow("reviewComment")));
        s.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
        s.setSubmittedAt(c.getString(c.getColumnIndexOrThrow("submittedAt")));
        return s;
    }
}