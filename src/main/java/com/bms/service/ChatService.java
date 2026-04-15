package com.bms.service;

import com.bms.dao.ChatDAO;
import com.bms.model.ChatMessage;

import java.util.List;

public class ChatService {

    private final ChatDAO dao = new ChatDAO();

    public boolean sendMessage(int senderId, int receiverId, String senderRole, String message) {
        if (message == null || message.isBlank())
            throw new IllegalArgumentException("Message cannot be empty.");
        if (message.trim().length() > 1000)
            throw new IllegalArgumentException("Message too long (max 1000 chars).");
        return dao.sendMessage(senderId, receiverId, senderRole, message.trim());
    }

    public List<ChatMessage> getConversation(int ownerId, int customerId) {
        return dao.getConversation(ownerId, customerId);
    }

    public int getUnreadCount(int receiverId) {
        return dao.getUnreadCount(receiverId);
    }

    public int getUnreadFromCustomer(int customerId, int ownerId) {
        return dao.getUnreadFromCustomer(customerId, ownerId);
    }

    public void markRead(int senderId, int receiverId) {
        dao.markRead(senderId, receiverId);
    }

    public List<Integer> getCustomerConversations(int ownerId) {
        return dao.getCustomerConversations(ownerId);
    }
}