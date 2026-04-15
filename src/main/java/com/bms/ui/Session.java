package com.bms.ui;

import com.bms.model.User;

public class Session {
    private static User currentUser;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }

    public static boolean isOwner() {
        return currentUser != null && "OWNER".equals(currentUser.getRole());
    }
}