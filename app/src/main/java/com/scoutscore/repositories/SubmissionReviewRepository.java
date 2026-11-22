package com.scoutscore.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import com.scoutscore.models.CriterionInput;
import com.scoutscore.utils.DateUtils;
import com.scoutscore.utils.ScoreCalculator;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import com.scoutscore.database.DatabaseHelper;
import com.scoutscore.models.CommissionStats;
import com.scoutscore.models.Submission;
import com.scoutscore.models.SubmissionSummary;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.SubmissionStatusRules;

import java.util.ArrayList;
import java.util.List;

// Tout ce que fait la commission sur les soumissions (lecture et décisions)
public class SubmissionReviewRepository {

    // Codes de résultat des actions
    public static final int OK = 0;
    public static final int ERR_STATE = 1;       // statut incompatible (déjà traitée, par exemple)
    public static final int ERR_INCOMPLETE = 2;  // évaluation incomplète
    public static final int ERR_VALUE = 3;       // valeur de note invalide
    public static final int ERR_CLOSED = 4;      // compétition finalisée
    public static final int ERR_COMMENT = 5;     // commentaire obligatoire manquant
    public static final int ERR_DB = 6;          // erreur technique

    // Un travail à exécuter dans une transaction
    private interface Work {
        int run(SQLiteDatabase db);
    }

    private final Context context;
    private final DatabaseHelper dbHelper;

    public SubmissionReviewRepository(Context context) {
        this.context = context;
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    // ===================== LECTURE =====================

    // Recherche avec filtres (null ou 0 = pas de filtre). Les brouillons ne sont jamais listés.
    public List<SubmissionSummary> search(int competitionId, String status, int troopId,
                                          String type, int competitionActivityId) {
        List<SubmissionSummary> list = new ArrayList<>();
        List<String> args = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT s.id, s.competitionActivityId, s.troopId, t.name, s.status, s.submittedAt, "
                        + "s.completionDate, s.reviewComment, ca.titleSnapshot, ca.activityType, "
                        + "ca.maxPointsSnapshot, sc.finalScore "
                        + "FROM SUBMISSIONS s "
                        + "JOIN TROOPS t ON t.id = s.troopId "
                        + "JOIN COMPETITION_ACTIVITIES ca ON ca.id = s.competitionActivityId "
                        + "LEFT JOIN SCORES sc ON sc.submissionId = s.id AND s.status = ? "
                        + "WHERE s.competitionId = ? AND s.status <> ?");
        args.add(Constants.STATUS_VALIDATED);
        args.add(String.valueOf(competitionId));
        args.add(Constants.STATUS_DRAFT);

        if (status != null) {
            sql.append(" AND s.status = ?");
            args.add(status);
        }
        if (troopId > 0) {
            sql.append(" AND s.troopId = ?");
            args.add(String.valueOf(troopId));
        }
        if (type != null) {
            sql.append(" AND ca.activityType = ?");
            args.add(type);
        }
        if (competitionActivityId > 0) {
            sql.append(" AND s.competitionActivityId = ?");
            args.add(String.valueOf(competitionActivityId));
        }
        // À traiter d'abord, puis les plus récentes
        sql.append(" ORDER BY CASE s.status WHEN 'SUBMITTED' THEN 0 WHEN 'UNDER_EVALUATION' THEN 1 "
                + "WHEN 'REVISION_REQUESTED' THEN 2 ELSE 3 END, s.submittedAt DESC");

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]))) {
            while (c.moveToNext()) {
                SubmissionSummary s = new SubmissionSummary();
                s.setSubmissionId(c.getInt(0));
                s.setCompetitionActivityId(c.getInt(1));
                s.setTroopId(c.getInt(2));
                s.setTroopName(c.getString(3));
                s.setStatus(c.getString(4));
                String submittedAt = c.getString(5);
                s.setDate(submittedAt != null ? submittedAt : c.getString(6));
                s.setReviewComment(c.getString(7));
                s.setActivityTitle(c.getString(8));
                s.setActivityType(c.getString(9));
                s.setMaxPoints(c.getDouble(10));
                s.setPoints(c.isNull(11) ? null : c.getDouble(11));
                list.add(s);
            }
        }
        return list;
    }

    public Submission getSubmission(int id) {
        return load(dbHelper.getReadableDatabase(), id);
    }

    // Chiffres du tableau de bord
    public CommissionStats getStats(int competitionId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String id = String.valueOf(competitionId);
        CommissionStats stats = new CommissionStats();

        stats.setTroops((int) DatabaseUtils.queryNumEntries(db,
                DatabaseHelper.TABLE_COMPETITION_TROOPS, "competitionId = ?", new String[]{id}));
        stats.setMandatoryActivities((int) DatabaseUtils.queryNumEntries(db,
                DatabaseHelper.TABLE_COMPETITION_ACTIVITIES,
                "competitionId = ? AND activityType = ? AND status = ?",
                new String[]{id, Constants.ACTIVITY_MANDATORY, Constants.COMP_ACTIVITY_ACTIVE}));
        stats.setBonusActivities((int) DatabaseUtils.queryNumEntries(db,
                DatabaseHelper.TABLE_COMPETITION_ACTIVITIES,
                "competitionId = ? AND activityType = ? AND status = ?",
                new String[]{id, Constants.ACTIVITY_BONUS, Constants.COMP_ACTIVITY_ACTIVE}));
        stats.setPending((int) DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_SUBMISSIONS,
                "competitionId = ? AND status IN (?, ?)",
                new String[]{id, Constants.STATUS_SUBMITTED, Constants.STATUS_UNDER_EVALUATION}));
        stats.setValidated((int) DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_SUBMISSIONS,
                "competitionId = ? AND status = ?", new String[]{id, Constants.STATUS_VALIDATED}));

        String sql = "SELECT COUNT(*) FROM SUBMISSIONS s "
                + "JOIN COMPETITION_ACTIVITIES ca ON ca.id = s.competitionActivityId "
                + "WHERE s.competitionId = ? AND s.status = ? AND ca.activityType = ?";
        try (Cursor c = db.rawQuery(sql, new String[]{id, Constants.STATUS_VALIDATED,
                Constants.ACTIVITY_MANDATORY})) {
            stats.setValidatedMandatory(c.moveToFirst() ? c.getInt(0) : 0);
        }
        return stats;
    }

    // ===================== DÉCISIONS =====================

    // SUBMITTED -> UNDER_EVALUATION
    public int startEvaluation(int submissionId) {
        return inTransaction(db -> {
            Submission s = load(db, submissionId);
            if (s == null || !SubmissionStatusRules.canTransition(
                    s.getStatus(), Constants.STATUS_UNDER_EVALUATION)) {
                return ERR_STATE;
            }
            if (isClosed(db, s.getCompetitionId())) {
                return ERR_CLOSED;
            }
            if (!updateStatus(db, s, Constants.STATUS_UNDER_EVALUATION, null)) {
                return ERR_STATE;
            }
            notifyTroop(s.getTroopId(), Constants.NOTIF_UNDER_EVALUATION, submissionId);
            return OK;
        });
    }

    // -> REVISION_REQUESTED (commentaire obligatoire)
    public int requestRevision(int submissionId, int evaluatorId, String comment) {
        return decide(submissionId, evaluatorId, comment, Constants.STATUS_REVISION_REQUESTED,
                Constants.NOTIF_REVISION_REQUESTED, Constants.AUDIT_REQUEST_REVISION);
    }

    // -> REJECTED (motif obligatoire)
    public int reject(int submissionId, int evaluatorId, String reason) {
        return decide(submissionId, evaluatorId, reason, Constants.STATUS_REJECTED,
                Constants.NOTIF_SUBMISSION_REJECTED, Constants.AUDIT_REJECT_SUBMISSION);
    }

    private int decide(int submissionId, int evaluatorId, String comment, String newStatus,
                       String notificationType, String auditAction) {
        if (comment == null || comment.trim().isEmpty()) {
            return ERR_COMMENT;
        }
        final String text = comment.trim();

        return inTransaction(db -> {
            Submission s = load(db, submissionId);
            if (s == null || !SubmissionStatusRules.canTransition(s.getStatus(), newStatus)) {
                return ERR_STATE;
            }
            if (isClosed(db, s.getCompetitionId())) {
                return ERR_CLOSED;
            }
            ContentValues extra = new ContentValues();
            extra.put("reviewComment", text);
            if (!updateStatus(db, s, newStatus, extra)) {
                return ERR_STATE;
            }
            notifyTroop(s.getTroopId(), notificationType, submissionId);
            AuditRepository.log(db, evaluatorId, auditAction, submissionId, text);
            return OK;
        });
    }
    // ===================== VALIDATION DE LA NOTE =====================

    // Calcule et enregistre la note officielle.
    // Tout est RECALCULÉ ici à partir de la base : on ne fait jamais confiance
    // aux chiffres affichés par l'écran, seulement aux choix de la commission.
    public int validate(int submissionId, int evaluatorId, List<CriterionInput> inputs) {
        return inTransaction(db -> {

            // 1. Seule une soumission en cours d'évaluation peut être validée,
            //    dans une compétition encore ouverte
            Submission s = load(db, submissionId);
            if (s == null || !SubmissionStatusRules.canTransition(
                    s.getStatus(), Constants.STATUS_VALIDATED)) {
                return ERR_STATE;
            }
            if (isClosed(db, s.getCompetitionId())) {
                return ERR_CLOSED;
            }

            // 2. Jamais deux notes pour la même soumission
            if (DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_SCORES,
                    "submissionId = ?", new String[]{String.valueOf(submissionId)}) > 0) {
                return ERR_STATE;
            }

            // 3. Maximum de l'activité (copie figée)
            double activityMax;
            try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITION_ACTIVITIES,
                    new String[]{"maxPointsSnapshot"}, "id = ?",
                    new String[]{String.valueOf(s.getCompetitionActivityId())}, null, null, null)) {
                if (!c.moveToFirst()) {
                    return ERR_STATE;
                }
                activityMax = c.getDouble(0);
            }

            // 4. Critères figés de l'activité : id -> {maximum, % bien, % moyen, % médiocre}
            Map<Integer, double[]> criteria = new LinkedHashMap<>();
            try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITION_CRITERIA,
                    new String[]{"id", "maxPoints", "bienPercentage", "moyenPercentage",
                            "mediocrePercentage"},
                    "competitionActivityId = ?",
                    new String[]{String.valueOf(s.getCompetitionActivityId())},
                    null, null, "id")) {
                while (c.moveToNext()) {
                    criteria.put(c.getInt(0), new double[]{c.getDouble(1), c.getDouble(2),
                            c.getDouble(3), c.getDouble(4)});
                }
            }

            // 5. TOUS les critères doivent être évalués, une seule fois chacun
            if (criteria.isEmpty() || inputs == null || inputs.size() != criteria.size()) {
                return ERR_INCOMPLETE;
            }

            double total = 0;
            Set<Integer> seen = new HashSet<>();
            List<ContentValues> rows = new ArrayList<>();

            for (CriterionInput input : inputs) {
                int criterionId = input.getCompetitionCriterionId();
                double[] def = criteria.get(criterionId);
                if (def == null || !seen.add(criterionId)) {
                    return ERR_INCOMPLETE;   // critère inconnu ou évalué deux fois
                }
                double max = def[0];

                ContentValues row = new ContentValues();
                row.put("competitionCriterionId", criterionId);
                row.put("criterionMaxPoints", max);

                double awarded;
                if (Constants.MODE_MANUAL.equals(input.getMode())) {
                    double value = input.getManualValue();
                    if (Double.isNaN(value) || !ScoreCalculator.isValidManual(value, max)) {
                        return ERR_VALUE;    // la note manuelle sort de 0..maximum
                    }
                    awarded = ScoreCalculator.round2(value);
                    row.put("evaluationMode", Constants.MODE_MANUAL);
                    row.putNull("selectedLevel");
                    row.putNull("selectedPercentage");
                    row.put("manualScore", awarded);
                } else if (Constants.MODE_LEVEL.equals(input.getMode())) {
                    double percentage = ScoreCalculator.percentageForLevel(
                            input.getLevel(), def[1], def[2], def[3]);
                    if (percentage < 0) {
                        return ERR_VALUE;    // niveau inconnu
                    }
                    awarded = ScoreCalculator.levelPoints(max, percentage);
                    row.put("evaluationMode", Constants.MODE_LEVEL);
                    row.put("selectedLevel", input.getLevel());
                    row.put("selectedPercentage", percentage);
                    row.putNull("manualScore");
                } else {
                    return ERR_VALUE;
                }
                row.put("awardedPoints", awarded);
                total += awarded;
                rows.add(row);
            }

            // 6. Le total ne dépasse jamais le maximum de l'activité
            total = ScoreCalculator.clampTotal(total, activityMax);

            // 7. Enregistrement : note officielle (verrouillée par sa date de validation)
            ContentValues score = new ContentValues();
            score.put("submissionId", submissionId);
            score.put("evaluatorId", evaluatorId);
            score.put("automaticTotal", total);
            score.put("finalScore", total);
            score.put("validatedAt", DateUtils.now());
            long scoreId = db.insertOrThrow(DatabaseHelper.TABLE_SCORES, null, score);

            for (ContentValues row : rows) {
                row.put("scoreId", scoreId);
                db.insertOrThrow(DatabaseHelper.TABLE_CRITERION_SCORES, null, row);
            }

            // 8. Statut final, notification de la troupe, journal d'audit
            if (!updateStatus(db, s, Constants.STATUS_VALIDATED, null)) {
                return ERR_STATE;            // quelqu'un l'a modifiée entre-temps : tout est annulé
            }
            notifyTroop(s.getTroopId(), Constants.NOTIF_SUBMISSION_VALIDATED, submissionId);
            AuditRepository.log(db, evaluatorId, Constants.AUDIT_VALIDATE_SCORE,
                    submissionId, "score=" + total);
            return OK;
        });
    }
    // ===================== OUTILS =====================

    // Exécute le travail dans une transaction : tout est enregistré, ou rien
    private int inTransaction(Work work) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result;
        db.beginTransaction();
        try {
            result = work.run(db);
            if (result == OK) {
                db.setTransactionSuccessful();
            }
        } catch (RuntimeException e) {
            result = ERR_DB;
        } finally {
            db.endTransaction();   // annule tout si setTransactionSuccessful n'a pas été appelé
        }
        return result;
    }

    // Change le statut seulement si la soumission est toujours dans le statut qu'on a lu
    private boolean updateStatus(SQLiteDatabase db, Submission s, String newStatus, ContentValues extra) {
        ContentValues v = extra == null ? new ContentValues() : extra;
        v.put("status", newStatus);
        return db.update(DatabaseHelper.TABLE_SUBMISSIONS, v, "id = ? AND status = ?",
                new String[]{String.valueOf(s.getId()), s.getStatus()}) == 1;
    }

    // Une compétition finalisée ou au classement publié n'accepte plus de décision
    private boolean isClosed(SQLiteDatabase db, int competitionId) {
        try (Cursor c = db.query(DatabaseHelper.TABLE_COMPETITIONS,
                new String[]{"status", "rankingPublished"}, "id = ?",
                new String[]{String.valueOf(competitionId)}, null, null, null)) {
            if (!c.moveToFirst()) {
                return true;
            }
            return Constants.COMPETITION_FINALIZED.equals(c.getString(0)) || c.getInt(1) == 1;
        }
    }

    private void notifyTroop(int troopId, String type, int submissionId) {
        NotificationRepository notifications = new NotificationRepository(context);
        for (int userId : new UserRepository(context).getTroopUserIds(troopId)) {
            notifications.create(userId, type, submissionId);
        }
    }

    private Submission load(SQLiteDatabase db, int id) {
        try (Cursor c = db.query(DatabaseHelper.TABLE_SUBMISSIONS, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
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