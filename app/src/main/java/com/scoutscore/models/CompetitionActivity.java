package com.scoutscore.models;

import com.scoutscore.utils.Constants;

public class CompetitionActivity {

    private int id;
    private int competitionId;
    private int activityId;             // référence vers le catalogue (origine)
    private String activityType;        // MANDATORY ou BONUS
    private String titleSnapshot;       // copie du titre au moment de l'association
    private String descriptionSnapshot; // copie de la description
    private String categorySnapshot;    // copie de la catégorie
    private double maxPointsSnapshot;   // copie du maximum de points
    private String status;              // ACTIVE (visible par les troupes) ou INACTIVE

    public CompetitionActivity() {
    }

    public CompetitionActivity(int competitionId, int activityId, String activityType,
                               String titleSnapshot, String descriptionSnapshot,
                               String categorySnapshot, double maxPointsSnapshot,
                               String status) {
        this.competitionId = competitionId;
        this.activityId = activityId;
        this.activityType = activityType;
        this.titleSnapshot = titleSnapshot;
        this.descriptionSnapshot = descriptionSnapshot;
        this.categorySnapshot = categorySnapshot;
        this.maxPointsSnapshot = maxPointsSnapshot;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCompetitionId() { return competitionId; }
    public void setCompetitionId(int competitionId) { this.competitionId = competitionId; }

    public int getActivityId() { return activityId; }
    public void setActivityId(int activityId) { this.activityId = activityId; }

    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }

    public String getTitleSnapshot() { return titleSnapshot; }
    public void setTitleSnapshot(String titleSnapshot) { this.titleSnapshot = titleSnapshot; }

    public String getDescriptionSnapshot() { return descriptionSnapshot; }
    public void setDescriptionSnapshot(String descriptionSnapshot) { this.descriptionSnapshot = descriptionSnapshot; }

    public String getCategorySnapshot() { return categorySnapshot; }
    public void setCategorySnapshot(String categorySnapshot) { this.categorySnapshot = categorySnapshot; }

    public double getMaxPointsSnapshot() { return maxPointsSnapshot; }
    public void setMaxPointsSnapshot(double maxPointsSnapshot) { this.maxPointsSnapshot = maxPointsSnapshot; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isMandatory() {
        return Constants.ACTIVITY_MANDATORY.equals(activityType);
    }

    public boolean isBonus() {
        return Constants.ACTIVITY_BONUS.equals(activityType);
    }

    public boolean isVisibleToTroops() {
        return Constants.COMP_ACTIVITY_ACTIVE.equals(status);
    }
}