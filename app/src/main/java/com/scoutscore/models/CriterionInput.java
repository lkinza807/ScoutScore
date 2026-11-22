package com.scoutscore.models;

import com.scoutscore.utils.Constants;

// Le choix de la commission pour UN critère (ce que l'écran envoie au repository)
public class CriterionInput {

    private final int competitionCriterionId;
    private final String mode;         // LEVEL ou MANUAL
    private final String level;        // BIEN, MOYEN, MEDIOCRE (null en mode MANUAL)
    private final double manualValue;  // NaN en mode LEVEL

    private CriterionInput(int competitionCriterionId, String mode, String level, double manualValue) {
        this.competitionCriterionId = competitionCriterionId;
        this.mode = mode;
        this.level = level;
        this.manualValue = manualValue;
    }

    public static CriterionInput level(int competitionCriterionId, String level) {
        return new CriterionInput(competitionCriterionId, Constants.MODE_LEVEL, level, Double.NaN);
    }

    public static CriterionInput manual(int competitionCriterionId, double value) {
        return new CriterionInput(competitionCriterionId, Constants.MODE_MANUAL, null, value);
    }

    public int getCompetitionCriterionId() { return competitionCriterionId; }
    public String getMode() { return mode; }
    public String getLevel() { return level; }
    public double getManualValue() { return manualValue; }
}