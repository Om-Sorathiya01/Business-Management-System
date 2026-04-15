package com.bms.model;

import java.time.LocalDateTime;

public class Notification {
    private int id;
    private String title;
    private String body;
    private int createdBy;
    private LocalDateTime createdAt;
    private boolean isRead;
    private boolean isDeleted;
    private LocalDateTime editedAt;

    public Notification(int id, String title, String body, int createdBy,
                        LocalDateTime createdAt, boolean isRead,
                        boolean isDeleted, LocalDateTime editedAt) {
        this.id = id;
        this.title = title;
        this.body = body;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.isRead = isRead;
        this.isDeleted = isDeleted;
        this.editedAt = editedAt;
    }

    // Backward-compat constructor
    public Notification(int id, String title, String body, int createdBy,
                        LocalDateTime createdAt, boolean isRead) {
        this(id, title, body, createdBy, createdAt, isRead, false, null);
    }

    public int getId()                  { return id; }
    public String getTitle()            { return title; }
    public String getBody()             { return body; }
    public int getCreatedBy()           { return createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isRead()             { return isRead; }
    public boolean isDeleted()          { return isDeleted; }
    public LocalDateTime getEditedAt()  { return editedAt; }
}