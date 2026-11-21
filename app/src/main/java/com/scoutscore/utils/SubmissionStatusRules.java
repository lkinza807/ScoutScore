package com.scoutscore.utils;

// Règles sur les statuts d'une soumission : un seul endroit pour toute l'application
public final class SubmissionStatusRules {

    private SubmissionStatusRules() {
    }

    // Le passage de "from" à "to" est-il autorisé ?
    public static boolean canTransition(String from, String to) {
        if (from == null || to == null) {
            return false;
        }
        switch (from) {
            case Constants.STATUS_DRAFT:
            case Constants.STATUS_REVISION_REQUESTED:
                // La troupe envoie (ou renvoie après correction)
                return Constants.STATUS_SUBMITTED.equals(to);

            case Constants.STATUS_SUBMITTED:
                return Constants.STATUS_UNDER_EVALUATION.equals(to)
                        || Constants.STATUS_REVISION_REQUESTED.equals(to)
                        || Constants.STATUS_REJECTED.equals(to);

            case Constants.STATUS_UNDER_EVALUATION:
                return Constants.STATUS_REVISION_REQUESTED.equals(to)
                        || Constants.STATUS_REJECTED.equals(to)
                        || Constants.STATUS_VALIDATED.equals(to);

            default:
                // VALIDATED et REJECTED sont définitifs
                return false;
        }
    }

    // Statut définitif : plus aucun changement possible
    public static boolean isFinal(String status) {
        return Constants.STATUS_VALIDATED.equals(status)
                || Constants.STATUS_REJECTED.equals(status);
    }

    // Un commentaire de la commission est obligatoire pour ces décisions (B.6)
    public static boolean requiresComment(String targetStatus) {
        return Constants.STATUS_REVISION_REQUESTED.equals(targetStatus)
                || Constants.STATUS_REJECTED.equals(targetStatus);
    }

    // Seules les soumissions validées donnent des points (B.8)
    public static boolean countsForRanking(String status) {
        return Constants.STATUS_VALIDATED.equals(status);
    }
}