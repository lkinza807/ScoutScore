package com.scoutscore.models;

public class Score {

    private int id;
    private int submissionId;
    private int evaluatorId;       // id du membre de la commission (table USERS)
    private double automaticTotal; // somme calculée des points des critères
    private double finalScore;     // note officielle, copiée de automaticTotal à la validation
    private String validatedAt;    // date et heure de validation, null avant validation

    public Score() {
    }

    public Score(int submissionId, int evaluatorId, double automaticTotal,
                 double finalScore, String validatedAt) {
        this.submissionId = submissionId;
        this.evaluatorId = evaluatorId;
        this.automaticTotal = automaticTotal;
        this.finalScore = finalScore;
        this.validatedAt = validatedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSubmissionId() { return submissionId; }
    public void setSubmissionId(int submissionId) { this.submissionId = submissionId; }

    public int getEvaluatorId() { return evaluatorId; }
    public void setEvaluatorId(int evaluatorId) { this.evaluatorId = evaluatorId; }

    public double getAutomaticTotal() { return automaticTotal; }
    public void setAutomaticTotal(double automaticTotal) { this.automaticTotal = automaticTotal; }

    public double getFinalScore() { return finalScore; }
    public void setFinalScore(double finalScore) { this.finalScore = finalScore; }

    public String getValidatedAt() { return validatedAt; }
    public void setValidatedAt(String validatedAt) { this.validatedAt = validatedAt; }

    // Une note est officielle (et verrouillée) dès qu'elle a une date de validation
    public boolean isOfficial() {
        return validatedAt != null;
    }
}