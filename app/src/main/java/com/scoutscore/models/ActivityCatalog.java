package com.scoutscore.models;

public class ActivityCatalog {

    private int id;
    private String title;
    private String description;
    private String category;
    private double maxPoints;
    private boolean active;

    public ActivityCatalog() {
    }

    public ActivityCatalog(String title, String description, String category,
                           double maxPoints, boolean active) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.maxPoints = maxPoints;
        this.active = active;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getMaxPoints() { return maxPoints; }
    public void setMaxPoints(double maxPoints) { this.maxPoints = maxPoints; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}