package com.scoutscore.repositories;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.Troop;

import java.util.ArrayList;
import java.util.List;

public class TroopRepository {

    private final DatabaseHelper dbHelper;

    public TroopRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public Troop getById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_TROOPS, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            if (c.moveToFirst()) {
                return fromCursor(c);
            }
        }
        return null;
    }

    // Toutes les troupes actives, classées par nom
    public List<Troop> getAllActive() {
        List<Troop> troops = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_TROOPS, null, "active = 1",
                null, null, null, "name")) {
            while (c.moveToNext()) {
                troops.add(fromCursor(c));
            }
        }
        return troops;
    }

    private Troop fromCursor(Cursor c) {
        Troop troop = new Troop();
        troop.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        troop.setName(c.getString(c.getColumnIndexOrThrow("name")));
        troop.setGroupName(c.getString(c.getColumnIndexOrThrow("groupName")));
        troop.setResponsibleName(c.getString(c.getColumnIndexOrThrow("responsibleName")));
        troop.setContact(c.getString(c.getColumnIndexOrThrow("contact")));
        troop.setActive(c.getInt(c.getColumnIndexOrThrow("active")) == 1);
        return troop;
    }
}