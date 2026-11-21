package com.scoutscore.models;

public class AuditLog {

    private int id;
    private int actorId;        // qui a fait l'action (table USERS)
    private String action;      // ex. "VALIDATE_SCORE"
    private Integer targetId;   // élément concerné (peut être null)
    private String details;     // explication libre
    private String timestamp;   // date et heure de l'action

    public AuditLog() {
    }

    public AuditLog(int actorId, String action, Integer targetId,
                    String details, String timestamp) {
        this.actorId = actorId;
        this.action = action;
        this.targetId = targetId;
        this.details = details;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getActorId() { return actorId; }
    public void setActorId(int actorId) { this.actorId = actorId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public Integer getTargetId() { return targetId; }
    public void setTargetId(Integer targetId) { this.targetId = targetId; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}