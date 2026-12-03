package com.example.vis_reservation.domain.security;

import com.example.vis_reservation.domain.User;

public final class CurrentUserContext {

    private static User currentUser;

    private CurrentUserContext() {
    }

    public static synchronized User getCurrentUser() {
        return currentUser;
    }

    public static synchronized void setCurrentUser(User user) {
        currentUser = user;
    }

    public static synchronized void clear() {
        currentUser = null;
    }

}
