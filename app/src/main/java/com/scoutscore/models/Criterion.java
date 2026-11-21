package com.scoutscore.models;

public class Criterion {

    private int id;
    private int activityId;            // l'activité à laquelle appartient ce critère
    private String name;
    private String description;
    private double maxPoints;
    private double bienPercentage;      // 100 par défaut
    private double moyenPercentage;     // 50 par défaut
    private double mediocrePercentage;  // 10 par défaut

    public Criterion() {
        // Valeurs par défaut des trois niveaux
        this.bienPercentage = 100;
        this.moyenPercentage = 50;
        this.mediocrePercentage = 10;
    }

    public Criterion(int activityId, String name, String description, double maxPoints) {
        this();   // appelle le constructeur vide pour mettre les pourcentages par défaut
        this.activityId = activityId;
        this.name = name;
        this.description = description;
        this.maxPoints = maxPoints;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getActivityId() { return activityId; }
    public void setActivityId(int activityId) { this.activityId = activityId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getMaxPoints() { return maxPoints; }
    public void setMaxPoints(double maxPoints) { this.maxPoints = maxPoints; }

    public double getBienPercentage() { return bienPercentage; }
    public void setBienPercentage(double bienPercentage) { this.bienPercentage = bienPercentage; }

    public double getMoyenPercentage() { return moyenPercentage; }
    public void setMoyenPercentage(double moyenPercentage) { this.moyenPercentage = moyenPercentage; }

    public double getMediocrePercentage() { return mediocrePercentage; }
    public void setMediocrePercentage(double mediocrePercentage) { this.mediocrePercentage = mediocrePercentage; }

    // Points correspondant à chaque niveau : maximum x pourcentage / 100
    public double getBienPoints() {
        return maxPoints * bienPercentage / 100.0;
    }

    public double getMoyenPoints() {
        return maxPoints * moyenPercentage / 100.0;
    }

    public double getMediocrePoints() {
        return maxPoints * mediocrePercentage / 100.0;
    }
}