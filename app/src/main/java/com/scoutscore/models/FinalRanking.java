package com.scoutscore.models;

public class FinalRanking {

    private int id;
    private int competitionId;
    private int troopId;
    private double totalScore;
    private int rankPosition;   // 1 = première place ; une égalité de score donne la même position

    public FinalRanking() {
    }

    public FinalRanking(int competitionId, int troopId, double totalScore, int rankPosition) {
        this.competitionId = competitionId;
        this.troopId = troopId;
        this.totalScore = totalScore;
        this.rankPosition = rankPosition;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCompetitionId() { return competitionId; }
    public void setCompetitionId(int competitionId) { this.competitionId = competitionId; }

    public int getTroopId() { return troopId; }
    public void setTroopId(int troopId) { this.troopId = troopId; }

    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) { this.totalScore = totalScore; }

    public int getRankPosition() { return rankPosition; }
    public void setRankPosition(int rankPosition) { this.rankPosition = rankPosition; }

    // Pour mettre en évidence les trois premières troupes
    public boolean isPodium() {
        return rankPosition >= 1 && rankPosition <= 3;
    }
}