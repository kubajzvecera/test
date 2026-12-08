package com.example.vis_reservation.presentation;

/**
 * Posluchač (Observer) reagující na přihlášení nebo odhlášení uživatele.
 */
@FunctionalInterface
public interface UserStateListener {

    void onUserStateChanged();
}
