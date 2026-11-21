package com.scoutscore.utils;

public final class Constants {

    // Empêche de créer un objet Constants : la classe ne sert qu'à lire ses valeurs
    private Constants() {
    }

    // ---------- Rôles ----------
    public static final String ROLE_TROOP = "TROOP";
    public static final String ROLE_COMMISSION = "COMMISSION";

    // ---------- Statuts des soumissions ----------
    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_SUBMITTED = "SUBMITTED";
    public static final String STATUS_UNDER_EVALUATION = "UNDER_EVALUATION";
    public static final String STATUS_REVISION_REQUESTED = "REVISION_REQUESTED";
    public static final String STATUS_VALIDATED = "VALIDATED";
    public static final String STATUS_REJECTED = "REJECTED";

    // ---------- Types d'activité ----------
    public static final String ACTIVITY_MANDATORY = "MANDATORY";
    public static final String ACTIVITY_BONUS = "BONUS";

    // ---------- Statut d'une activité dans une compétition ----------
    public static final String COMP_ACTIVITY_ACTIVE = "ACTIVE";       // visible par les troupes
    public static final String COMP_ACTIVITY_INACTIVE = "INACTIVE";   // masquée

    // ---------- Statuts d'une compétition ----------
    public static final String COMPETITION_INACTIVE = "INACTIVE";
    public static final String COMPETITION_ACTIVE = "ACTIVE";
    public static final String COMPETITION_FINALIZED = "FINALIZED";

    // ---------- Évaluation d'un critère ----------
    public static final String MODE_LEVEL = "LEVEL";
    public static final String MODE_MANUAL = "MANUAL";

    public static final String LEVEL_BIEN = "BIEN";
    public static final String LEVEL_MOYEN = "MOYEN";
    public static final String LEVEL_MEDIOCRE = "MEDIOCRE";

    // ---------- Types de fichiers justificatifs ----------
    public static final String FILE_PHOTO = "PHOTO";
    public static final String FILE_DOCUMENT = "DOCUMENT";

    // ---------- Types de notification ----------
    public static final String NOTIF_SUBMISSION_RECEIVED = "SUBMISSION_RECEIVED";     // pour la commission
    public static final String NOTIF_UNDER_EVALUATION = "UNDER_EVALUATION";           // pour la troupe
    public static final String NOTIF_REVISION_REQUESTED = "REVISION_REQUESTED";       // pour la troupe
    public static final String NOTIF_SUBMISSION_VALIDATED = "SUBMISSION_VALIDATED";   // pour la troupe
    public static final String NOTIF_SUBMISSION_REJECTED = "SUBMISSION_REJECTED";     // pour la troupe
    public static final String NOTIF_RANKING_PUBLISHED = "RANKING_PUBLISHED";         // pour tous

    // ---------- Actions du journal d'audit ----------
    public static final String AUDIT_VALIDATE_SCORE = "VALIDATE_SCORE";
    public static final String AUDIT_REQUEST_REVISION = "REQUEST_REVISION";
    public static final String AUDIT_REJECT_SUBMISSION = "REJECT_SUBMISSION";
    public static final String AUDIT_FINALIZE_COMPETITION = "FINALIZE_COMPETITION";
    public static final String AUDIT_PUBLISH_RANKING = "PUBLISH_RANKING";
    public static final String AUDIT_CORRECT_SCORE = "CORRECT_SCORE";   // correction exceptionnelle
}