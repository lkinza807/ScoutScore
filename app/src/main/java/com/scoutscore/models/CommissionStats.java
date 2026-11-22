package com.scoutscore.models;

// Chiffres du tableau de bord de la commission (résultat de requêtes, pas une table)
public class CommissionStats {

    private int troops;
    private int mandatoryActivities;
    private int bonusActivities;
    private int pending;
    private int validated;
    private int validatedMandatory;

    public int getTroops() { return troops; }
    public void setTroops(int troops) { this.troops = troops; }

    public int getMandatoryActivities() { return mandatoryActivities; }
    public void setMandatoryActivities(int mandatoryActivities) { this.mandatoryActivities = mandatoryActivities; }

    public int getBonusActivities() { return bonusActivities; }
    public void setBonusActivities(int bonusActivities) { this.bonusActivities = bonusActivities; }

    public int getPending() { return pending; }
    public void setPending(int pending) { this.pending = pending; }

    public int getValidated() { return validated; }
    public void setValidated(int validated) { this.validated = validated; }

    public int getValidatedMandatory() { return validatedMandatory; }
    public void setValidatedMandatory(int validatedMandatory) { this.validatedMandatory = validatedMandatory; }

    // Soumissions obligatoires validées / soumissions obligatoires attendues (troupes x activités)
    public int getProgressPercent() {
        int expected = troops * mandatoryActivities;
        if (expected <= 0) {
            return 0;
        }
        return Math.min(100, validatedMandatory * 100 / expected);
    }
}