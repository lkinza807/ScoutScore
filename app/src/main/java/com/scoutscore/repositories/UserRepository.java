package com.scoutscore.repositories;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.User;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.PasswordHasher;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    private final DatabaseHelper dbHelper;

    public UserRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // Retourne l'utilisateur si e-mail + mot de passe sont corrects et le compte actif.
    // Retourne null sinon (on ne dit jamais lequel des deux est faux).
    public User authenticate(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // Un compte de troupe n'est valide que si sa troupe est active
        String where = "email = ? AND active = 1 AND "
                + "(troopId IS NULL OR troopId IN (SELECT id FROM TROOPS WHERE active = 1))";
        try (Cursor c = db.query(DatabaseHelper.TABLE_USERS, null, where,
                new String[]{email.trim()}, null, null, null)) {
            if (c.moveToFirst()) {
                User user = fromCursor(c);
                if (PasswordHasher.verify(password, user.getPasswordHash())) {
                    return user;
                }
            }
        }
        return null;
    }

    public User getById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_USERS, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            if (c.moveToFirst()) {
                return fromCursor(c);
            }
        }
        return null;
    }

    // Tous les comptes actifs de la commission (pour leur envoyer des notifications)
    public List<Integer> getCommissionUserIds() {
        List<Integer> ids = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_USERS, new String[]{"id"},
                "role = ? AND active = 1", new String[]{Constants.ROLE_COMMISSION},
                null, null, null)) {
            while (c.moveToNext()) {
                ids.add(c.getInt(0));
            }
        }
        return ids;
    }
    // Comptes actifs d'une troupe (pour lui envoyer des notifications)
    public List<Integer> getTroopUserIds(int troopId) {
        List<Integer> ids = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_USERS, new String[]{"id"},
                "role = ? AND troopId = ? AND active = 1",
                new String[]{Constants.ROLE_TROOP, String.valueOf(troopId)}, null, null, null)) {
            while (c.moveToNext()) {
                ids.add(c.getInt(0));
            }
        }
        return ids;
    }
    // Convertit la ligne courante du curseur en objet User
    private User fromCursor(Cursor c) {
        User user = new User();
        user.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        user.setEmail(c.getString(c.getColumnIndexOrThrow("email")));
        user.setPasswordHash(c.getString(c.getColumnIndexOrThrow("passwordHash")));
        user.setRole(c.getString(c.getColumnIndexOrThrow("role")));
        int troopIndex = c.getColumnIndexOrThrow("troopId");
        user.setTroopId(c.isNull(troopIndex) ? null : c.getInt(troopIndex));
        user.setActive(c.getInt(c.getColumnIndexOrThrow("active")) == 1);
        return user;
    }
}