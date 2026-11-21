package com.scoutscore.models;

import com.scoutscore.utils.Constants;

public class User {

    private int id;
    private String email;
    private String passwordHash;   // jamais le mot de passe en clair
    private String role;           // "TROOP" ou "COMMISSION"
    private Integer troopId;       // null pour un membre de la commission
    private boolean active;

    public User() {
    }

    public User(String email, String passwordHash, String role,
                Integer troopId, boolean active) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.troopId = troopId;
        this.active = active;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getTroopId() { return troopId; }
    public void setTroopId(Integer troopId) { this.troopId = troopId; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    // Méthodes pratiques : rendent le code des écrans plus lisible
    public boolean isTroop() {
        return Constants.ROLE_TROOP.equals(role);
    }

    public boolean isCommission() {
        return Constants.ROLE_COMMISSION.equals(role);
    }
}