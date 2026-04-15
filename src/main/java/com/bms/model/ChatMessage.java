package com.bms.model;

import java.time.LocalDateTime;

public class ChatMessage {
    private int id;
    private int senderId;
    private int receiverId;
    private String senderRole; // "OWNER" or "CUSTOMER"
    private String message;
    private LocalDateTime sentAt;
    private boolean isRead;

    public ChatMessage(int id, int senderId, int receiverId, String senderRole,
                       String message, LocalDateTime sentAt, boolean isRead) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.senderRole = senderRole;
        this.message = message;
        this.sentAt = sentAt;
        this.isRead = isRead;
    }

    public int getId()             { return id; }
    public int getSenderId()       { return senderId; }
    public int getReceiverId()     { return receiverId; }
    public String getSenderRole()  { return senderRole; }
    public String getMessage()     { return message; }
    public LocalDateTime getSentAt(){ return sentAt; }
    public boolean isRead()        { return isRead; }
}