package com.scoutscore.models;

public class Notification {

    private int id;
    private int userId;        // le destinataire
    private String type;       // code, ex. "SUBMISSION_VALIDATED" (voir Constants)
    private Integer relatedId; // soumission ou compétition concernée, peut être null
    private boolean read;      // déjà lue ?
    private String createdAt;  // date et heure de création

    public Notification() {
    }

    public Notification(int userId, String type, Integer relatedId,
                        boolean read, String createdAt) {
        this.userId = userId;
        this.type = type;
        this.relatedId = relatedId;
        this.read = read;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Integer getRelatedId() { return relatedId; }
    public void setRelatedId(Integer relatedId) { this.relatedId = relatedId; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}