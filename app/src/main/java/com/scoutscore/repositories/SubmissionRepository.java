package com.scoutscore.repositories;

import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.Submission;
import com.scoutscore.models.SubmissionSummary;
import com.scoutscore.utils.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubmissionRepository {

    private final DatabaseHelper dbHelper;

    public SubmissionRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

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