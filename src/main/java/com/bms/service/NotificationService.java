package com.bms.service;

import com.bms.dao.NotificationDAO;
import com.bms.model.Notification;

import java.util.List;

public class NotificationService {

    private final NotificationDAO dao = new NotificationDAO();

    public boolean create(String title, String body, int createdBy) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Notification title cannot be empty.");
        if (body == null || body.isBlank())
            throw new IllegalArgumentException("Notification message cannot be empty.");
        if (title.trim().length() > 100)
            throw new IllegalArgumentException("Title must be under 100 characters.");
        return dao.create(title.trim(), body.trim(), createdBy);
    }

    public boolean update(int id, String title, String body) {
        if (id <= 0) throw new IllegalArgumentException("Invalid notification ID.");
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Title cannot be empty.");
        if (body == null || body.isBlank())
            throw new IllegalArgumentException("Message cannot be empty.");
        return dao.update(id, title.trim(), body.trim());
    }

    /** Soft delete — keeps in history, marks as deleted */
    public boolean delete(int id) {
        if (id <= 0) throw new IllegalArgumentException("Invalid notification ID.");
        return dao.softDelete(id);
    }

    /** All notifications including deleted — for owner history view */
    public List<Notification> getAll()    { return dao.getAll(); }

    /** Active-only — for staff reading */
    public List<Notification> getActive() { return dao.getActive(); }

    public int getUnreadCount()           { return dao.getUnreadCount(); }
    public boolean markAllRead()          { return dao.markAllRead(); }
}