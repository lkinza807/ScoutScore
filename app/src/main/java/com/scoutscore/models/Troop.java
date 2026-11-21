package com.scoutscore.models;

public class Troop {

    private int id;
    private String name;
    private String groupName;
    private String responsibleName;
    private String contact;
    private boolean active;

    // Constructeur vide : on remplit ensuite avec les setters
    public Troop() {
    }

    // Constructeur sans id : pour une nouvelle troupe (l'id est donné par SQLite)
    public Troop(String name, String groupName, String responsibleName,
                 String contact, boolean active) {
        this.name = name;
        this.groupName = groupName;
        this.responsibleName = responsibleName;
        this.contact = contact;
        this.active = active;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public String getResponsibleName() { return responsibleName; }
    public void setResponsibleName(String responsibleName) { this.responsibleName = responsibleName; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}