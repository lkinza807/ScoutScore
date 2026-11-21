package com.scoutscore.utils;

// Clés communes pour passer des données d'un écran à l'autre avec un Intent
public final class IntentKeys {

    private IntentKeys() {
    }

    public static final String EXTRA_COMPETITION_ID = "extra_competition_id";
    public static final String EXTRA_COMPETITION_ACTIVITY_ID = "extra_competition_activity_id";
    public static final String EXTRA_ACTIVITY_ID = "extra_activity_id";   // activité du catalogue
    public static final String EXTRA_SUBMISSION_ID = "extra_submission_id";
    public static final String EXTRA_TROOP_ID = "extra_troop_id";         // interface COMMISSION seulement
    public static final String EXTRA_SCORE_ID = "extra_score_id";
}