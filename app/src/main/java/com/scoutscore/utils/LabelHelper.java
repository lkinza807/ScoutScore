package com.scoutscore.utils;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.scoutscore.R;

// Transforme les codes stockés en base (ex. "VALIDATED") en textes traduits
public final class LabelHelper {

    private LabelHelper() {
    }

    // ---------- Statut d'une soumission ----------
    public static String submissionStatus(Context context, String status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case Constants.STATUS_DRAFT:
                return context.getString(R.string.status_draft);
            case Constants.STATUS_SUBMITTED:
                return context.getString(R.string.status_submitted);
            case Constants.STATUS_UNDER_EVALUATION:
                return context.getString(R.string.status_under_evaluation);
            case Constants.STATUS_REVISION_REQUESTED:
                return context.getString(R.string.status_revision_requested);
            case Constants.STATUS_VALIDATED:
                return context.getString(R.string.status_validated);
            case Constants.STATUS_REJECTED:
                return context.getString(R.string.status_rejected);
            default:
                return status;   // code inconnu : on l'affiche tel quel, sans planter
        }
    }

    // ---------- Couleur du badge d'un statut ----------
    public static int statusColor(Context context, String status) {
        int colorRes;
        if (status == null) {
            colorRes = R.color.status_draft;
        } else {
            switch (status) {
                case Constants.STATUS_SUBMITTED:
                    colorRes = R.color.status_submitted;
                    break;
                case Constants.STATUS_UNDER_EVALUATION:
                    colorRes = R.color.status_under_evaluation;
                    break;
                case Constants.STATUS_REVISION_REQUESTED:
                    colorRes = R.color.status_revision_requested;
                    break;
                case Constants.STATUS_VALIDATED:
                    colorRes = R.color.status_validated;
                    break;
                case Constants.STATUS_REJECTED:
                    colorRes = R.color.status_rejected;
                    break;
                default:
                    colorRes = R.color.status_draft;
                    break;
            }
        }
        return ContextCompat.getColor(context, colorRes);
    }

    // ---------- Type d'activité ----------
    public static String activityType(Context context, String type) {
        if (type == null) {
            return "";
        }
        switch (type) {
            case Constants.ACTIVITY_MANDATORY:
                return context.getString(R.string.activity_type_mandatory);
            case Constants.ACTIVITY_BONUS:
                return context.getString(R.string.activity_type_bonus);
            default:
                return type;
        }
    }

    // ---------- Statut d'une compétition ----------
    public static String competitionStatus(Context context, String status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case Constants.COMPETITION_INACTIVE:
                return context.getString(R.string.competition_status_inactive);
            case Constants.COMPETITION_ACTIVE:
                return context.getString(R.string.competition_status_active);
            case Constants.COMPETITION_FINALIZED:
                return context.getString(R.string.competition_status_finalized);
            default:
                return status;
        }
    }

    // ---------- Rôle d'un utilisateur ----------
    public static String role(Context context, String role) {
        if (role == null) {
            return "";
        }
        switch (role) {
            case Constants.ROLE_TROOP:
                return context.getString(R.string.role_troop);
            case Constants.ROLE_COMMISSION:
                return context.getString(R.string.role_commission);
            default:
                return role;
        }
    }

    // ---------- Niveau d'évaluation (BIEN, MOYEN, MEDIOCRE) ou mode MANUEL ----------
    public static String evaluationLevel(Context context, String level) {
        if (level == null) {
            return "";
        }
        switch (level) {
            case Constants.LEVEL_BIEN:
                return context.getString(R.string.level_bien);
            case Constants.LEVEL_MOYEN:
                return context.getString(R.string.level_moyen);
            case Constants.LEVEL_MEDIOCRE:
                return context.getString(R.string.level_mediocre);
            case Constants.MODE_MANUAL:
                return context.getString(R.string.level_manual);
            default:
                return level;
        }
    }

    // ---------- Type de fichier justificatif ----------
    public static String fileType(Context context, String fileType) {
        if (fileType == null) {
            return "";
        }
        switch (fileType) {
            case Constants.FILE_PHOTO:
                return context.getString(R.string.file_type_photo);
            case Constants.FILE_DOCUMENT:
                return context.getString(R.string.file_type_document);
            default:
                return fileType;
        }
    }

    // ---------- Notifications ----------
    public static String notificationTitle(Context context, String type) {
        if (type == null) {
            return "";
        }
        switch (type) {
            case Constants.NOTIF_SUBMISSION_RECEIVED:
                return context.getString(R.string.notif_submission_received_title);
            case Constants.NOTIF_UNDER_EVALUATION:
                return context.getString(R.string.notif_under_evaluation_title);
            case Constants.NOTIF_REVISION_REQUESTED:
                return context.getString(R.string.notif_revision_requested_title);
            case Constants.NOTIF_SUBMISSION_VALIDATED:
                return context.getString(R.string.notif_submission_validated_title);
            case Constants.NOTIF_SUBMISSION_REJECTED:
                return context.getString(R.string.notif_submission_rejected_title);
            case Constants.NOTIF_RANKING_PUBLISHED:
                return context.getString(R.string.notif_ranking_published_title);
            default:
                return type;
        }
    }

    // detail = titre de l'activité (ou de la compétition pour RANKING_PUBLISHED)
    public static String notificationMessage(Context context, String type, String detail) {
        if (type == null) {
            return "";
        }
        String value = (detail == null) ? "" : detail;
        switch (type) {
            case Constants.NOTIF_SUBMISSION_RECEIVED:
                return context.getString(R.string.notif_submission_received_message, value);
            case Constants.NOTIF_UNDER_EVALUATION:
                return context.getString(R.string.notif_under_evaluation_message, value);
            case Constants.NOTIF_REVISION_REQUESTED:
                return context.getString(R.string.notif_revision_requested_message, value);
            case Constants.NOTIF_SUBMISSION_VALIDATED:
                return context.getString(R.string.notif_submission_validated_message, value);
            case Constants.NOTIF_SUBMISSION_REJECTED:
                return context.getString(R.string.notif_submission_rejected_message, value);
            case Constants.NOTIF_RANKING_PUBLISHED:
                return context.getString(R.string.notif_ranking_published_message, value);
            default:
                return type;
        }
    }
}