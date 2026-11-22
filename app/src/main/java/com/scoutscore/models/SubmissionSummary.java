package com.scoutscore.models;

// Résumé d'une soumission pour les listes (titre de l'activité, troupe et points obtenus inclus)
public class SubmissionSummary {

    private int submissionId;
    private int competitionActivityId;
    private int troopId;
    private String troopName;
    private String activityTitle;
    private String activityType;
    private String status;
    private String date;            // date d'envoi, ou de réalisation pour un brouillon
    private double maxPoints;
    private Double points;          // null tant que la soumission n'est pas validée
    private String reviewComment;

    public int getSubmissionId() { return submissionId; }
    public void setSubmissionId(int submissionId) { this.submissionId = submissionId; }

    public int getCompetitionActivityId() { return competitionActivityId; }
    public void setCompetitionActivityId(int competitionActivityId) { this.competitionActivityId = competitionActivityId; }

    public int getTroopId() { return troopId; }
    public void setTroopId(int troopId) { this.troopId = troopId; }

    public String getTroopName() { return troopName; }
    public void setTroopName(String troopName) { this.troopName = troopName; }

    public String getActivityTitle() { return activityTitle; }
    public void setActivityTitle(String activityTitle) { this.activityTitle = activityTitle; }

    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public double getMaxPoints() { return maxPoints; }
    public void setMaxPoints(double maxPoints) { this.maxPoints = maxPoints; }

    public Double getPoints() { return points; }
    public void setPoints(Double points) { this.points = points; }

    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }
}