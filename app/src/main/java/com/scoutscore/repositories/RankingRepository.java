package com.scoutscore.repositories;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.RankingEntry;
import com.scoutscore.utils.ScoreCalculator;

import java.util.ArrayList;
import java.util.List;

public class RankingRepository {

    private final DatabaseHelper dbHelper;

    public RankingRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // Le classement final a-t-il été publié (donc figé) ?
    public boolean isPublished(int competitionId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITIONS, new String[]{"rankingPublished"},
                "id = ?", new String[]{String.valueOf(competitionId)}, null, null, null)) {
            return c.moveToFirst() && c.getInt(0) == 1;
        }
    }

    // Classement final figé si publié, sinon classement provisoire calculé
    public List<RankingEntry> getRanking(int competitionId) {
        return isPublished(competitionId) ? getFinalRanking(competitionId)
                : computeProvisional(competitionId);
    }

    // Position d'une troupe (0 si elle n'est pas classée)
    public int getPosition(int competitionId, int troopId) {
        for (RankingEntry entry : getRanking(competitionId)) {
            if (entry.getTroopId() == troopId) {
                return entry.getRankPosition();
            }
        }
        return 0;
    }

    // Score total d'une troupe = somme des notes officielles de SES soumissions VALIDÉES.
    // Une soumission n'a qu'une note (UNIQUE sur SCORES.submissionId) : jamais comptée deux fois.
    public List<RankingEntry> computeProvisional(int competitionId) {
        List<RankingEntry> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT t.id, t.name, "
                + "COALESCE(SUM(CASE WHEN s.status = 'VALIDATED' AND sc.validatedAt IS NOT NULL "
                + "THEN sc.finalScore END), 0) AS total "
                + "FROM COMPETITION_TROOPS ct "
                + "JOIN TROOPS t ON t.id = ct.troopId "
                + "LEFT JOIN SUBMISSIONS s ON s.troopId = t.id AND s.competitionId = ct.competitionId "
                + "LEFT JOIN SCORES sc ON sc.submissionId = s.id "
                + "WHERE ct.competitionId = ? "
                + "GROUP BY t.id, t.name "
                + "ORDER BY total DESC, t.name";

        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(competitionId)})) {
            int index = 0;
            double previousScore = Double.NaN;
            int previousPosition = 0;
            while (c.moveToNext()) {
                index++;
                double total = ScoreCalculator.round2(c.getDouble(2));
                // Égalité de score : même position (1, 1, 3...)
                int position = (index > 1 && total == previousScore) ? previousPosition : index;
                list.add(new RankingEntry(c.getInt(0), c.getString(1), total, position));
                previousScore = total;
                previousPosition = position;
            }
        }
        return list;
    }

    // Classement figé à la publication
    private List<RankingEntry> getFinalRanking(int competitionId) {
        List<RankingEntry> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT fr.troopId, t.name, fr.totalScore, fr.rankPosition "
                + "FROM FINAL_RANKING fr JOIN TROOPS t ON t.id = fr.troopId "
                + "WHERE fr.competitionId = ? ORDER BY fr.rankPosition, t.name";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(competitionId)})) {
            while (c.moveToNext()) {
                list.add(new RankingEntry(c.getInt(0), c.getString(1), c.getDouble(2), c.getInt(3)));
            }
        }
        return list;
    }
}