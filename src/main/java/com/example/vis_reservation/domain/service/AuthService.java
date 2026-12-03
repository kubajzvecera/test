package com.example.vis_reservation.domain.service;

import com.example.vis_reservation.data.dao.IUserDao;
import com.example.vis_reservation.domain.Role;
import com.example.vis_reservation.domain.User;
import com.example.vis_reservation.domain.security.AuthenticationException;
import com.example.vis_reservation.domain.security.AuthorizationException;
import com.example.vis_reservation.domain.security.CurrentUserContext;

public class AuthService {

    private final IUserDao userDao;

    public AuthService(IUserDao userDao) {
        this.userDao = userDao;
    }

    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null) {
            throw new AuthenticationException("Uživatelské jméno a heslo musí být vyplněno.");
        }

        User user = userDao.findByUsername(username.trim());
        if (user == null || !user.getPassword().equals(password)) {
            throw new AuthenticationException("Neplatné uživatelské jméno nebo heslo.");
        }

        CurrentUserContext.setCurrentUser(user);
        return user;
    }

    public void logout() {
        CurrentUserContext.clear();
    }

    public User getCurrentUser() {
        return CurrentUserContext.getCurrentUser();
    }

    public User requireLoggedIn() {
        User user = CurrentUserContext.getCurrentUser();
        if (user == null) {
            throw new AuthorizationException("Akce vyžaduje přihlášení.");
        }
        return user;
    }

    public User requireAdmin() {
        User user = requireLoggedIn();
        if (user.getRole() != Role.ADMIN) {
            throw new AuthorizationException("Akce je dostupná jen administrátorovi.");
        }
        return user;
    }

    public boolean isAdmin() {
        User user = CurrentUserContext.getCurrentUser();
        return user != null && user.getRole() == Role.ADMIN;
    }
}
