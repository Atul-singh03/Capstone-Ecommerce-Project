package com.epam.util;

import com.epam.model.User;

/**
 * Holds the currently logged-in user for the console session.
 * Simple singleton-style holder since this is a single-user console application.
 */
public final class Session {

    private static User currentUser;

    private Session() {
        // utility class
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
