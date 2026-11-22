package com.scoutscore.models;

import com.scoutscore.utils.Constants;

// Une ligne du détail d'une note officielle (nom du critère inclus), pour l'affichage
public class CriterionScoreRow {

    private String name;
    private double maxPoints;
    private String mode;
    private String level;
    private Double manualScore;
    private double awardedPoints;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getMaxPoints() { return maxPoints; }
    public void setMaxPoints(double maxPoints) { this.maxPoints = maxPoints; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public Double getManualScore() { return manualScore; }
    public void setManualScore(Double manualScore) { this.manualScore = manualScore; }

    public double getAwardedPoints() { return awardedPoints; }
    public void setAwardedPoints(double awardedPoints) { this.awardedPoints = awardedPoints; }

    public boolean isManual() {
        return Constants.MODE_MANUAL.equals(mode);
    }
}