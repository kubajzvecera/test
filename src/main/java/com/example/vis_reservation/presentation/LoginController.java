package com.example.vis_reservation.presentation;

import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.User;
import com.example.vis_reservation.domain.security.AuthenticationException;
import com.example.vis_reservation.domain.security.CurrentUserContext;
import com.example.vis_reservation.domain.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class LoginController {

    @FXML
    private VBox loginBox;

    @FXML
    private VBox userInfoBox;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label currentUsernameLabel;

    @FXML
    private Label currentRoleLabel;

    @FXML
    private Label currentCompetitorLabel;

    @FXML
    private Label statusLabel;

    private AuthService authService;
    private final List<UserStateListener> userStateListeners = new ArrayList<>();

    public void setServices(AuthService authService) {
        this.authService = authService;
        updateView();
    }

    public void addUserStateListener(UserStateListener listener) {
        if (listener != null) {
            userStateListeners.add(listener);
        }
    }

    private void notifyUserStateChanged() {
        for (UserStateListener listener : userStateListeners) {
            listener.onUserStateChanged();
        }
    }

    @FXML
    private void initialize() {
        updateView();
    }

    @FXML
    private void onLoginClick() {
        if (authService == null) {
            statusLabel.setText("Chyba: AuthService není inicializován.");
            return;
        }

        String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        try {
            User user = authService.login(username, password);
            statusLabel.setText("Přihlášení proběhlo úspěšně. Vítejte, " + user.getUsername() + "!");
            passwordField.clear();
            updateView();
            notifyUserStateChanged();
        } catch (AuthenticationException e) {
            statusLabel.setText("Chyba přihlášení: " + e.getMessage());
        } catch (RuntimeException e) {
            statusLabel.setText("Neočekávaná chyba: " + e.getMessage());
        }
    }

    @FXML
    private void onLogoutClick() {
        if (authService != null) {
            authService.logout();
        } else {
            CurrentUserContext.clear();
        }
        statusLabel.setText("Byli jste úspěšně odhlášeni.");
        updateView();
        notifyUserStateChanged();
    }

    public void updateView() {
        User current = authService != null ? authService.getCurrentUser() : CurrentUserContext.getCurrentUser();
        if (current != null) {
            if (loginBox != null) {
                loginBox.setVisible(false);
                loginBox.setManaged(false);
            }
            if (userInfoBox != null) {
                userInfoBox.setVisible(true);
                userInfoBox.setManaged(true);
            }
            if (currentUsernameLabel != null) {
                currentUsernameLabel.setText(current.getUsername());
            }
            if (currentRoleLabel != null) {
                currentRoleLabel.setText(current.getRole() != null ? current.getRole().name() : "-");
            }
            if (currentCompetitorLabel != null) {
                Competitor competitor = current.getCompetitor();
                if (competitor != null) {
                    currentCompetitorLabel.setText(competitor.getFullName()
                            + (competitor.getWcaId() != null ? " (" + competitor.getWcaId() + ")" : ""));
                } else {
                    currentCompetitorLabel.setText("Žádný (systémový účet)");
                }
            }
        } else {
            if (loginBox != null) {
                loginBox.setVisible(true);
                loginBox.setManaged(true);
            }
            if (userInfoBox != null) {
                userInfoBox.setVisible(false);
                userInfoBox.setManaged(false);
            }
        }
    }
}
