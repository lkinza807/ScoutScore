package com.scoutscore.repositories;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.DatabaseUtils;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.Competition;
import com.scoutscore.models.CompetitionActivity;
import com.scoutscore.models.CompetitionCriterion;
import com.scoutscore.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class CompetitionRepository {

    private final DatabaseHelper dbHelper;

    public CompetitionRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // La compétition active, ou null s'il n'y en a pas
    public Competition getActiveCompetition() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITIONS, null, "status = ?",
                new String[]{Constants.COMPETITION_ACTIVE}, null, null, null, "1")) {
            return c.moveToFirst() ? competitionFromCursor(c) : null;
        }
    }

    public Competition getById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITIONS, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? competitionFromCursor(c) : null;
        }
    }

    // Activités visibles par les troupes : obligatoires d'abord, puis bonus
    public List<CompetitionActivity> getVisibleActivities(int competitionId) {
        List<CompetitionActivity> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITION_ACTIVITIES, null,
                "competitionId = ? AND status = ?",
                new String[]{String.valueOf(competitionId), Constants.COMP_ACTIVITY_ACTIVE},
                null, null, "CASE activityType WHEN 'MANDATORY' THEN 0 ELSE 1 END, id")) {
            while (c.moveToNext()) {
                list.add(activityFromCursor(c));
            }
        }
        return list;
    }

    public CompetitionActivity getActivityById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITION_ACTIVITIES, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? activityFromCursor(c) : null;
        }
    }

    // Critères figés d'une activité de compétition
    public List<CompetitionCriterion> getCriteria(int competitionActivityId) {
        List<CompetitionCriterion> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITION_CRITERIA, null,
                "competitionActivityId = ?",
                new String[]{String.valueOf(competitionActivityId)}, null, null, "id")) {
            while (c.moveToNext()) {
                list.add(criterionFromCursor(c));
            }
        }
        return list;
    }
    // Toutes les compétitions, les plus récentes d'abord
    public List<Competition> getAll() {
        List<Competition> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITIONS, null, null, null,
                null, null, "year DESC, id DESC")) {
            while (c.moveToNext()) {
                list.add(competitionFromCursor(c));
            }
        }
        return list;
    }

    // Éditions dont on peut consulter le classement : l'active, puis celles au classement publié
    public List<Competition> getRankingEditions() {
        List<Competition> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITIONS, null,
                "status = ? OR rankingPublished = 1", new String[]{Constants.COMPETITION_ACTIVE},
                null, null, "CASE status WHEN 'ACTIVE' THEN 0 ELSE 1 END, year DESC, id DESC")) {
            while (c.moveToNext()) {
                list.add(competitionFromCursor(c));
            }
        }
        return list;
    }

    public boolean isTroopRegistered(int competitionId, int troopId) {
        return DatabaseUtils.queryNumEntries(dbHelper.getReadableDatabase(),
                DatabaseHelper.TABLE_COMPETITION_TROOPS, "competitionId = ? AND troopId = ?",
                new String[]{String.valueOf(competitionId), String.valueOf(troopId)}) > 0;
    }
    // Toutes les activités d'une compétition, visibles ou masquées (vue de la commission)
    public List<CompetitionActivity> getAllActivities(int competitionId) {
        List<CompetitionActivity> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITION_ACTIVITIES, null,
                "competitionId = ?", new String[]{String.valueOf(competitionId)},
                null, null, "CASE activityType WHEN 'MANDATORY' THEN 0 ELSE 1 END, id")) {
            while (c.moveToNext()) {
                list.add(activityFromCursor(c));
            }
        }
        return list;
    }
    // ---------- Conversion curseur -> objet ----------

    private Competition competitionFromCursor(Cursor c) {
        Competition comp = new Competition();
        comp.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        comp.setTitle(c.getString(c.getColumnIndexOrThrow("title")));
        comp.setYear(c.getInt(c.getColumnIndexOrThrow("year")));
        comp.setStartDate(c.getString(c.getColumnIndexOrThrow("startDate")));
        comp.setEndDate(c.getString(c.getColumnIndexOrThrow("endDate")));
        comp.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
        comp.setRegistrationOpen(c.getInt(c.getColumnIndexOrThrow("registrationOpen")) == 1);
        comp.setSubmissionsOpen(c.getInt(c.getColumnIndexOrThrow("submissionsOpen")) == 1);
        comp.setRankingPublished(c.getInt(c.getColumnIndexOrThrow("rankingPublished")) == 1);
        return comp;
    }

    private CompetitionActivity activityFromCursor(Cursor c) {
        CompetitionActivity a = new CompetitionActivity();
        a.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        a.setCompetitionId(c.getInt(c.getColumnIndexOrThrow("competitionId")));
        a.setActivityId(c.getInt(c.getColumnIndexOrThrow("activityId")));
        a.setActivityType(c.getString(c.getColumnIndexOrThrow("activityType")));
        a.setTitleSnapshot(c.getString(c.getColumnIndexOrThrow("titleSnapshot")));
        a.setDescriptionSnapshot(c.getString(c.getColumnIndexOrThrow("descriptionSnapshot")));
        a.setCategorySnapshot(c.getString(c.getColumnIndexOrThrow("categorySnapshot")));
        a.setMaxPointsSnapshot(c.getDouble(c.getColumnIndexOrThrow("maxPointsSnapshot")));
        a.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
        return a;
    }

    private CompetitionCriterion criterionFromCursor(Cursor c) {
        CompetitionCriterion cr = new CompetitionCriterion();
        cr.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        cr.setCompetitionActivityId(c.getInt(c.getColumnIndexOrThrow("competitionActivityId")));
        int originIndex = c.getColumnIndexOrThrow("criterionId");
        cr.setCriterionId(c.isNull(originIndex) ? null : c.getInt(originIndex));
        cr.setName(c.getString(c.getColumnIndexOrThrow("name")));
        cr.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
        cr.setMaxPoints(c.getDouble(c.getColumnIndexOrThrow("maxPoints")));
        cr.setBienPercentage(c.getDouble(c.getColumnIndexOrThrow("bienPercentage")));
        cr.setMoyenPercentage(c.getDouble(c.getColumnIndexOrThrow("moyenPercentage")));
        cr.setMediocrePercentage(c.getDouble(c.getColumnIndexOrThrow("mediocrePercentage")));
        return cr;
    }
}