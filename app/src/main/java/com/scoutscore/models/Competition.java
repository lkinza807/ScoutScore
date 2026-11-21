package com.scoutscore.models;

import com.scoutscore.utils.Constants;

public class Competition {

    private int id;
    private String title;
    private int year;
    private String startDate;          // format "yyyy-MM-dd"
    private String endDate;            // format "yyyy-MM-dd"
    private String status;             // INACTIVE, ACTIVE ou FINALIZED
    private boolean registrationOpen;  // inscriptions ouvertes ?
    private boolean submissionsOpen;   // dépôts ouverts ?
    private boolean rankingPublished;  // classement final publié ?

    public Competition() {
    }

    public Competition(String title, int year, String startDate, String endDate,
                       String status, boolean registrationOpen,
                       boolean submissionsOpen, boolean rankingPublished) {
        this.title = title;
        this.year = year;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.registrationOpen = registrationOpen;
        this.submissionsOpen = submissionsOpen;
        this.rankingPublished = rankingPublished;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isRegistrationOpen() { return registrationOpen; }
    public void setRegistrationOpen(boolean registrationOpen) { this.registrationOpen = registrationOpen; }

    public boolean isSubmissionsOpen() { return submissionsOpen; }
    public void setSubmissionsOpen(boolean submissionsOpen) { this.submissionsOpen = submissionsOpen; }

    public boolean isRankingPublished() { return rankingPublished; }
    public void setRankingPublished(boolean rankingPublished) { this.rankingPublished = rankingPublished; }

    // Méthodes pratiques
    public boolean isActive() {
        return Constants.COMPETITION_ACTIVE.equals(status);
    }

    public boolean isFinalized() {
        return Constants.COMPETITION_FINALIZED.equals(status);
    }
}