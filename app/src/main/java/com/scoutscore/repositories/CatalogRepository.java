package com.scoutscore.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.ActivityCatalog;
import com.scoutscore.models.Criterion;
import com.scoutscore.utils.ScoreCalculator;

import java.util.ArrayList;
import java.util.List;

// Le catalogue d'activités de la commission (modèles réutilisables d'une édition à l'autre)
public class CatalogRepository {

    public static final int OK = 0;
    public static final int ERR_VALIDATION = 1;
    public static final int ERR_NO_CRITERIA = 2;
    public static final int ERR_SCALE = 3;
    public static final int ERR_DB = 4;

    private final DatabaseHelper dbHelper;

    public CatalogRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // ===================== LECTURE =====================

    public List<ActivityCatalog> getAll() {
        List<ActivityCatalog> list = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().query(DatabaseHelper.TABLE_ACTIVITY_CATALOG,
                null, null, null, null, null, "active DESC, id")) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }

    public ActivityCatalog getById(int id) {
        try (Cursor c = dbHelper.getReadableDatabase().query(DatabaseHelper.TABLE_ACTIVITY_CATALOG,
                null, "id = ?", new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    // Activités ACTIVES du catalogue pas encore associées à cette compétition
    public List<ActivityCatalog> getAvailableToAdd(int competitionId) {
        List<ActivityCatalog> list = new ArrayList<>();
        String sql = "SELECT * FROM ACTIVITY_CATALOG WHERE active = 1 AND id NOT IN "
                + "(SELECT activityId FROM COMPETITION_ACTIVITIES WHERE competitionId = ?) "
                + "ORDER BY id";
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(sql,
                new String[]{String.valueOf(competitionId)})) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        }
        return list;
    }

    public List<Criterion> getCriteria(int activityId) {
        List<Criterion> list = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().query(DatabaseHelper.TABLE_CRITERIA, null,
                "activityId = ?", new String[]{String.valueOf(activityId)}, null, null, "id")) {
            while (c.moveToNext()) {
                Criterion cr = new Criterion();
                cr.setId(c.getInt(c.getColumnIndexOrThrow("id")));
                cr.setActivityId(c.getInt(c.getColumnIndexOrThrow("activityId")));
                cr.setName(c.getString(c.getColumnIndexOrThrow("name")));
                cr.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
                cr.setMaxPoints(c.getDouble(c.getColumnIndexOrThrow("maxPoints")));
                cr.setBienPercentage(c.getDouble(c.getColumnIndexOrThrow("bienPercentage")));
                cr.setMoyenPercentage(c.getDouble(c.getColumnIndexOrThrow("moyenPercentage")));
                cr.setMediocrePercentage(c.getDouble(c.getColumnIndexOrThrow("mediocrePercentage")));
                list.add(cr);
            }
        }
        return list;
    }

    public int countCriteria(int activityId) {
        return (int) DatabaseUtils.queryNumEntries(dbHelper.getReadableDatabase(),
                DatabaseHelper.TABLE_CRITERIA, "activityId = ?",
                new String[]{String.valueOf(activityId)});
    }

    // ===================== ÉCRITURE =====================

    // Crée (id == 0) ou modifie une activité avec TOUS ses critères.
    // Le maximum de l'activité est la somme de ses critères, calculée ici : jamais saisie.
    public int save(ActivityCatalog activity, List<Criterion> criteria) {
        if (isBlank(activity.getTitle()) || isBlank(activity.getCategory())) {
            return ERR_VALIDATION;
        }
        if (criteria == null || criteria.isEmpty()) {
            return ERR_NO_CRITERIA;
        }

        double total = 0;
        for (Criterion c : criteria) {
            double max = c.getMaxPoints();
            if (isBlank(c.getName()) || Double.isNaN(max) || max <= 0) {
                return ERR_VALIDATION;
            }
            double bien = c.getBienPercentage();
            double moyen = c.getMoyenPercentage();
            double mediocre = c.getMediocrePercentage();
            boolean inRange = inPercent(bien) && inPercent(moyen) && inPercent(mediocre);
            if (!inRange || !(bien >= moyen && moyen >= mediocre)) {
                return ERR_SCALE;   // barème incohérent (comparaisons fausses si NaN)
            }
            total += max;
        }
        total = ScoreCalculator.round2(total);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues v = new ContentValues();
            v.put("title", activity.getTitle().trim());
            v.put("description", activity.getDescription() == null ? "" : activity.getDescription().trim());
            v.put("category", activity.getCategory().trim());
            v.put("maxPoints", total);
            v.put("active", activity.isActive() ? 1 : 0);

            long activityId = activity.getId();
            if (activityId == 0) {
                activityId = db.insertOrThrow(DatabaseHelper.TABLE_ACTIVITY_CATALOG, null, v);
            } else if (db.update(DatabaseHelper.TABLE_ACTIVITY_CATALOG, v, "id = ?",
                    new String[]{String.valueOf(activityId)}) != 1) {
                return ERR_DB;   // transaction non validée : rien n'est enregistré
            }

            // On remplace les critères. Les compétitions gardent leurs COPIES :
            // la clé d'origine (criterionId) y passe simplement à NULL.
            db.delete(DatabaseHelper.TABLE_CRITERIA, "activityId = ?",
                    new String[]{String.valueOf(activityId)});
            for (Criterion c : criteria) {
                ContentValues cv = new ContentValues();
                cv.put("activityId", activityId);
                cv.put("name", c.getName().trim());
                cv.put("description", c.getDescription());
                cv.put("maxPoints", c.getMaxPoints());
                cv.put("bienPercentage", c.getBienPercentage());
                cv.put("moyenPercentage", c.getMoyenPercentage());
                cv.put("mediocrePercentage", c.getMediocrePercentage());
                db.insertOrThrow(DatabaseHelper.TABLE_CRITERIA, null, cv);
            }
            db.setTransactionSuccessful();
            return OK;
        } catch (RuntimeException e) {
            return ERR_DB;
        } finally {
            db.endTransaction();
        }
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    private boolean inPercent(double value) {
        return value >= 0 && value <= 100;   // faux pour NaN
    }

    private ActivityCatalog fromCursor(Cursor c) {
        ActivityCatalog a = new ActivityCatalog();
        a.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        a.setTitle(c.getString(c.getColumnIndexOrThrow("title")));
        a.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
        a.setCategory(c.getString(c.getColumnIndexOrThrow("category")));
        a.setMaxPoints(c.getDouble(c.getColumnIndexOrThrow("maxPoints")));
        a.setActive(c.getInt(c.getColumnIndexOrThrow("active")) == 1);
        return a;
    }
}