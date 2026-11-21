package com.scoutscore.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.Notification;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    private final Context context;
    private final DatabaseHelper dbHelper;

    public NotificationRepository(Context context) {
        this.context = context;
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // Crée une notification pour un utilisateur
    public void create(int userId, String type, Integer relatedId) {
        ContentValues v = new ContentValues();
        v.put("userId", userId);
        v.put("type", type);
        if (relatedId != null) {
            v.put("relatedId", relatedId);
        }
        v.put("isRead", 0);
        v.put("createdAt", DateUtils.now());
        dbHelper.getWritableDatabase().insert(DatabaseHelper.TABLE_NOTIFICATIONS, null, v);
    }

    // Envoie la même notification à tous les comptes de la commission
    public void notifyCommission(String type, Integer relatedId) {
        for (int userId : new UserRepository(context).getCommissionUserIds()) {
            create(userId, type, relatedId);
        }
    }

    public List<Notification> getForUser(int userId, int limit) {
        List<Notification> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_NOTIFICATIONS, null, "userId = ?",
                new String[]{String.valueOf(userId)}, null, null, "id DESC",
                String.valueOf(limit))) {
            while (c.moveToNext()) {
                Notification n = new Notification();
                n.setId(c.getInt(c.getColumnIndexOrThrow("id")));
                n.setUserId(c.getInt(c.getColumnIndexOrThrow("userId")));
                n.setType(c.getString(c.getColumnIndexOrThrow("type")));
                int relatedIndex = c.getColumnIndexOrThrow("relatedId");
                n.setRelatedId(c.isNull(relatedIndex) ? null : c.getInt(relatedIndex));
                n.setRead(c.getInt(c.getColumnIndexOrThrow("isRead")) == 1);
                n.setCreatedAt(c.getString(c.getColumnIndexOrThrow("createdAt")));
                list.add(n);
            }
        }
        return list;
    }

    public int countUnread(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM NOTIFICATIONS WHERE userId = ? AND isRead = 0",
                new String[]{String.valueOf(userId)})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public void markAllRead(int userId) {
        ContentValues v = new ContentValues();
        v.put("isRead", 1);
        dbHelper.getWritableDatabase().update(DatabaseHelper.TABLE_NOTIFICATIONS, v,
                "userId = ?", new String[]{String.valueOf(userId)});
    }

    // Texte variable de la notification : titre de l'activité (ou de la compétition)
    public String getDetailText(Notification n) {
        if (n.getRelatedId() == null) {
            return "";
        }
        String sql = Constants.NOTIF_RANKING_PUBLISHED.equals(n.getType())
                ? "SELECT title FROM COMPETITIONS WHERE id = ?"
                : "SELECT ca.titleSnapshot FROM SUBMISSIONS s "
                + "JOIN COMPETITION_ACTIVITIES ca ON ca.id = s.competitionActivityId "
                + "WHERE s.id = ?";
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(n.getRelatedId())})) {
            return c.moveToFirst() ? c.getString(0) : "";
        }
    }
}