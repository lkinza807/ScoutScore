package com.scoutscore.models;

// Une troupe et son état d'inscription à une compétition (résultat de requête)
public class TroopRegistration {

    private int troopId;
    private String troopName;
    private String groupName;
    private boolean registered;

    public int getTroopId() { return troopId; }
    public void setTroopId(int troopId) { this.troopId = troopId; }

    public String getTroopName() { return troopName; }
    public void setTroopName(String troopName) { this.troopName = troopName; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public boolean isRegistered() { return registered; }
    public void setRegistered(boolean registered) { this.registered = registered; }
}