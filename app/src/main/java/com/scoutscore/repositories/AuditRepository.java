package com.scoutscore.repositories;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.utils.DateUtils;

// Journal de traçabilité : on ajoute des lignes, on ne les modifie jamais
public final class AuditRepository {

    private AuditRepository() {
    }

    // Prend la base en paramètre pour s'inscrire dans la transaction en cours
    public static void log(SQLiteDatabase db, int actorId, String action, Integer targetId, String details) {
        ContentValues v = new ContentValues();
        v.put("actorId", actorId);
        v.put("\"action\"", action);
        if (targetId != null) {
            v.put("targetId", targetId);
        }
        v.put("details", details);
        v.put("timestamp", DateUtils.now());
        db.insertOrThrow(DatabaseHelper.TABLE_AUDIT_LOGS, null, v);
    }
}