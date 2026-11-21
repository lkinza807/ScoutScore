package com.scoutscore.models;

import com.scoutscore.utils.Constants;

public class Submission {

    private int id;
    private int competitionId;
    private int competitionActivityId;
    private int troopId;
    private String description;
    private String completionDate;      // format "yyyy-MM-dd"
    private String achievedObjectives;  // objectifs atteints (activités bonus), peut être null
    private String reviewComment;       // dernier commentaire ou motif de la commission, peut être null
    private String status;              // DRAFT, SUBMITTED, UNDER_EVALUATION, ...
    private String submittedAt;         // date et heure d'envoi, null tant que c'est un brouillon

    public Submission() {
    }

    public Submission(int competitionId, int competitionActivityId, int troopId,
                      String description, String completionDate,
                      String status, String submittedAt) {
        this.competitionId = competitionId;
        this.competitionActivityId = competitionActivityId;
        this.troopId = troopId;
        this.description = description;
        this.completionDate = completionDate;
        this.status = status;
        this.submittedAt = submittedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCompetitionId() { return competitionId; }
    public void setCompetitionId(int competitionId) { this.competitionId = competitionId; }

    public int getCompetitionActivityId() { return competitionActivityId; }
    public void setCompetitionActivityId(int competitionActivityId) { this.competitionActivityId = competitionActivityId; }

    public int getTroopId() { return troopId; }
    public void setTroopId(int troopId) { this.troopId = troopId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCompletionDate() { return completionDate; }
    public void setCompletionDate(String completionDate) { this.completionDate = completionDate; }

    public String getAchievedObjectives() { return achievedObjectives; }
    public void setAchievedObjectives(String achievedObjectives) { this.achievedObjectives = achievedObjectives; }

    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }

    // ---------- Méthodes pratiques ----------

    public boolean isDraft() {
        return Constants.STATUS_DRAFT.equals(status);
    }

    public boolean isValidated() {
        return Constants.STATUS_VALIDATED.equals(status);
    }

    // La troupe peut modifier : brouillon, ou correction demandée. Jamais si validée.
    public boolean isEditableByTroop() {
        return Constants.STATUS_DRAFT.equals(status)
                || Constants.STATUS_REVISION_REQUESTED.equals(status);
    }
}