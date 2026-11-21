package com.scoutscore.models;

public class CompetitionCriterion {

    private int id;
    private int competitionActivityId;  // l'activité de la compétition concernée
    private Integer criterionId;        // critère d'origine du catalogue (peut être null)
    private String name;
    private String description;
    private double maxPoints;
    private double bienPercentage;
    private double moyenPercentage;
    private double mediocrePercentage;

    public CompetitionCriterion() {
        // Valeurs par défaut des trois niveaux
        this.bienPercentage = 100;
        this.moyenPercentage = 50;
        this.mediocrePercentage = 10;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCompetitionActivityId() { return competitionActivityId; }
    public void setCompetitionActivityId(int competitionActivityId) { this.competitionActivityId = competitionActivityId; }

    public Integer getCriterionId() { return criterionId; }
    public void setCriterionId(Integer criterionId) { this.criterionId = criterionId; }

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