package com.scoutscore.models;

// Une ligne d'un classement (résultat d'une requête, pas une table)
public class RankingEntry {

    private int troopId;
    private String troopName;
    private double totalScore;
    private int rankPosition;   // 1 = première place ; une égalité de score donne la même position

    public RankingEntry() {
    }

    public RankingEntry(int troopId, String troopName, double totalScore, int rankPosition) {
        this.troopId = troopId;
        this.troopName = troopName;
        this.totalScore = totalScore;
        this.rankPosition = rankPosition;
    }

    public int getTroopId() { return troopId; }
    public void setTroopId(int troopId) { this.troopId = troopId; }

    public String getTroopName() { return troopName; }
    public void setTroopName(String troopName) { this.troopName = troopName; }

    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) { this.totalScore = totalScore; }

    public int getRankPosition() { return rankPosition; }
    public void setRankPosition(int rankPosition) { this.rankPosition = rankPosition; }

    // Pour mettre en évidence les trois premières troupes
    public boolean isPodium() {
        return rankPosition >= 1 && rankPosition <= 3;
    }
}