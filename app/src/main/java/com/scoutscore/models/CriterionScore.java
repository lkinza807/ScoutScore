package com.scoutscore.models;

import com.scoutscore.utils.Constants;

public class CriterionScore {

    private int id;
    private int scoreId;
    private int competitionCriterionId;  // critère figé de l'édition (COMPETITION_CRITERIA)
    private double criterionMaxPoints;   // maximum du critère, copié au moment de l'évaluation
    private String evaluationMode;       // LEVEL ou MANUAL
    private String selectedLevel;        // BIEN, MOYEN, MEDIOCRE (null si MANUAL)
    private Double selectedPercentage;   // 100, 50 ou 10 (null si MANUAL)
    private Double manualScore;          // note saisie à la main (null si LEVEL)
    private double awardedPoints;        // points finalement attribués

    public CriterionScore() {
    }

    public CriterionScore(int scoreId, int competitionCriterionId, double criterionMaxPoints,
                          String evaluationMode, String selectedLevel,
                          Double selectedPercentage, Double manualScore,
                          double awardedPoints) {
        this.scoreId = scoreId;
        this.competitionCriterionId = competitionCriterionId;
        this.criterionMaxPoints = criterionMaxPoints;
        this.evaluationMode = evaluationMode;
        this.selectedLevel = selectedLevel;
        this.selectedPercentage = selectedPercentage;
        this.manualScore = manualScore;
        this.awardedPoints = awardedPoints;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getScoreId() { return scoreId; }
    public void setScoreId(int scoreId) { this.scoreId = scoreId; }

    public int getCompetitionCriterionId() { return competitionCriterionId; }
    public void setCompetitionCriterionId(int competitionCriterionId) { this.competitionCriterionId = competitionCriterionId; }

    public double getCriterionMaxPoints() { return criterionMaxPoints; }
    public void setCriterionMaxPoints(double criterionMaxPoints) { this.criterionMaxPoints = criterionMaxPoints; }

    public String getEvaluationMode() { return evaluationMode; }
    public void setEvaluationMode(String evaluationMode) { this.evaluationMode = evaluationMode; }

    public String getSelectedLevel() { return selectedLevel; }
    public void setSelectedLevel(String selectedLevel) { this.selectedLevel = selectedLevel; }

    public Double getSelectedPercentage() { return selectedPercentage; }
    public void setSelectedPercentage(Double selectedPercentage) { this.selectedPercentage = selectedPercentage; }

    public Double getManualScore() { return manualScore; }
    public void setManualScore(Double manualScore) { this.manualScore = manualScore; }

    public double getAwardedPoints() { return awardedPoints; }
    public void setAwardedPoints(double awardedPoints) { this.awardedPoints = awardedPoints; }

    public boolean isManual() {
        return Constants.MODE_MANUAL.equals(evaluationMode);
    }
}