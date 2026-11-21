package com.scoutscore.models;

public class CompetitionTroop {

    private int id;
    private int competitionId;
    private int troopId;
    private String registeredAt;   // date et heure d'inscription

    public CompetitionTroop() {
    }

    public CompetitionTroop(int competitionId, int troopId, String registeredAt) {
        this.competitionId = competitionId;
        this.troopId = troopId;
        this.registeredAt = registeredAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCompetitionId() { return competitionId; }
    public void setCompetitionId(int competitionId) { this.competitionId = competitionId; }

    public int getTroopId() { return troopId; }
    public void setTroopId(int troopId) { this.troopId = troopId; }

    public String getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(String registeredAt) { this.registeredAt = registeredAt; }
}