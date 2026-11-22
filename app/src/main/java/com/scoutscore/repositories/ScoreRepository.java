package com.scoutscore.repositories;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.CriterionScoreRow;

import java.util.ArrayList;
import java.util.List;

public class ScoreRepository {

    private final DatabaseHelper dbHelper;

    public ScoreRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // Note officielle d'une soumission (null s'il n'y en a pas)
    public Double getFinalScore(int submissionId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_SCORES, new String[]{"finalScore"},
                "submissionId = ? AND validatedAt IS NOT NULL",
                new String[]{String.valueOf(submissionId)}, null, null, null)) {
            return c.moveToFirst() ? c.getDouble(0) : null;
        }
    }

    public String getValidatedAt(int submissionId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_SCORES, new String[]{"validatedAt"},
                "submissionId = ?", new String[]{String.valueOf(submissionId)}, null, null, null)) {
            return c.moveToFirst() ? c.getString(0) : null;
        }
    }

    // Détail critère par critère d'une note officielle
    public List<CriterionScoreRow> getCriterionRows(int submissionId) {
        List<CriterionScoreRow> rows = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT cc.name, cs.criterionMaxPoints, cs.evaluationMode, cs.selectedLevel, "
                + "cs.manualScore, cs.awardedPoints "
                + "FROM CRITERION_SCORES cs "
                + "JOIN SCORES sc ON sc.id = cs.scoreId "
                + "JOIN COMPETITION_CRITERIA cc ON cc.id = cs.competitionCriterionId "
                + "WHERE sc.submissionId = ? ORDER BY cs.id";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(submissionId)})) {
            while (c.moveToNext()) {
                CriterionScoreRow row = new CriterionScoreRow();
                row.setName(c.getString(0));
                row.setMaxPoints(c.getDouble(1));
                row.setMode(c.getString(2));
                row.setLevel(c.getString(3));
                row.setManualScore(c.isNull(4) ? null : c.getDouble(4));
                row.setAwardedPoints(c.getDouble(5));
                rows.add(row);
            }
        }
        return rows;
    }
}