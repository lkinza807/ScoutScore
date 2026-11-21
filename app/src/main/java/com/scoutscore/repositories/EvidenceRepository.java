package com.scoutscore.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.Evidence;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.FileStorageHelper;

import java.util.ArrayList;
import java.util.List;

public class EvidenceRepository {

    private final DatabaseHelper dbHelper;

    public EvidenceRepository(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public long add(int submissionId, String filePath, String fileType) {
        ContentValues v = new ContentValues();
        v.put("submissionId", submissionId);
        v.put("filePath", filePath);
        v.put("fileType", fileType);
        return dbHelper.getWritableDatabase().insertOrThrow(DatabaseHelper.TABLE_EVIDENCE, null, v);
    }

    public List<Evidence> getBySubmission(int submissionId) {
        List<Evidence> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_EVIDENCE, null, "submissionId = ?",
                new String[]{String.valueOf(submissionId)}, null, null, "id")) {
            while (c.moveToNext()) {
                Evidence e = new Evidence();
                e.setId(c.getInt(c.getColumnIndexOrThrow("id")));
                e.setSubmissionId(c.getInt(c.getColumnIndexOrThrow("submissionId")));
                e.setFilePath(c.getString(c.getColumnIndexOrThrow("filePath")));
                e.setFileType(c.getString(c.getColumnIndexOrThrow("fileType")));
                list.add(e);
            }
        }
        return list;
    }

    public int count(int submissionId) {
        return (int) DatabaseUtils.queryNumEntries(dbHelper.getReadableDatabase(),
                DatabaseHelper.TABLE_EVIDENCE, "submissionId = ?",
                new String[]{String.valueOf(submissionId)});
    }

    // Supprime la pièce ET son fichier, seulement si elle appartient à une soumission
    // modifiable de cette troupe
    public boolean delete(int evidenceId, int troopId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String path = null;
        String sql = "SELECT e.filePath FROM EVIDENCE e "
                + "JOIN SUBMISSIONS s ON s.id = e.submissionId "
                + "WHERE e.id = ? AND s.troopId = ? AND s.status IN (?, ?)";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(evidenceId),
                String.valueOf(troopId), Constants.STATUS_DRAFT, Constants.STATUS_REVISION_REQUESTED})) {
            if (c.moveToFirst()) {
                path = c.getString(0);
            }
        }
        if (path == null) {
            return false;
        }
        db.delete(DatabaseHelper.TABLE_EVIDENCE, "id = ?", new String[]{String.valueOf(evidenceId)});
        FileStorageHelper.deleteFile(path);
        return true;
    }
}