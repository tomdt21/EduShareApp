package com.edushare.util;

import com.edushare.model.User;

public class SessionContext {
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

    public static boolean isGuest() {
        return currentUser == null;
    }

    public static boolean isAdmin() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getVaiTro());
    }

    public static boolean isStudent() {
        return currentUser != null && "STUDENT".equalsIgnoreCase(currentUser.getVaiTro());
    }
}