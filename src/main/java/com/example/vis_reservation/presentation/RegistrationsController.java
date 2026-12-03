package com.example.vis_reservation.presentation;

import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Registration;
import com.example.vis_reservation.domain.RegistrationStatus;
import com.example.vis_reservation.domain.Role;
import com.example.vis_reservation.domain.User;
import com.example.vis_reservation.domain.service.AuthService;
import com.example.vis_reservation.domain.service.CompetitionService;
import com.example.vis_reservation.domain.service.CompetitorService;
import com.example.vis_reservation.domain.service.RegistrationService;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;

public class RegistrationsController {

    @FXML
    private ComboBox<Competition> competitionComboBox;
    @FXML
    private ComboBox<Competitor> competitorComboBox;
    @FXML
    private VBox competitorSelectionBox;
    @FXML
    private Button registerButton;
    @FXML
    private Button confirmButton;
    @FXML
    private Button cancelButton;

    @FXML
    private TableView<Registration> registrationTable;
    @FXML
    private TableColumn<Registration, String> competitorColumn;
    @FXML
    private TableColumn<Registration, String> dateColumn;
    @FXML
    private TableColumn<Registration, String> statusColumn;
    @FXML
    private TableColumn<Registration, String> paidColumn;

    @FXML
    private Label infoLabel;
    @FXML
    private Label statusLabel;

    private final ObservableList<Registration> registrations = FXCollections.observableArrayList();

    private RegistrationService registrationService;
    private CompetitionService competitionService;
    private CompetitorService competitorService;
    private AuthService authService;

    private boolean loading;

    @FXML
    private void initialize() {
        registrationTable.setItems(registrations);
        competitorColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getCompetitor() != null
                        ? data.getValue().getCompetitor().getFullName()
                        : "-"));
        dateColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                UiFormat.dateTime(data.getValue().getRegistrationDateTime())));
        statusColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                statusText(data.getValue().getStatus())));
        paidColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().isPaid() ? "Ano" : "Ne"));

        competitionComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Competition competition) {
                return competition == null ? "" : competition.getName();
            }

            @Override
            public Competition fromString(String string) {
                return null;
            }
        });
        competitorComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Competitor competitor) {
                return competitor == null ? "" : competitor.getFullName();
            }

            @Override
            public Competitor fromString(String string) {
                return null;
            }
        });

        competitionComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> refreshTable());
    }

    public void setServices(RegistrationService registrationService,
                            CompetitionService competitionService,
                            CompetitorService competitorService,
                            AuthService authService) {
        this.registrationService = registrationService;
        this.competitionService = competitionService;
        this.competitorService = competitorService;
        this.authService = authService;
        refresh();
    }

    public void refresh() {
        if (registrationService == null) {
            return;
        }
        loading = true;
        try {
            Competition selectedCompetition = competitionComboBox.getValue();
            competitionComboBox.setItems(
                    FXCollections.observableArrayList(competitionService.getAllCompetitions()));
            selectCompetition(selectedCompetition);

            Competitor selectedCompetitor = competitorComboBox.getValue();
            competitorComboBox.setItems(
                    FXCollections.observableArrayList(competitorService.getAllCompetitors()));
            selectCompetitor(selectedCompetitor);
        } finally {
            loading = false;
        }
        applyRoleVisibility();
        refreshTable();
    }

    private void refreshTable() {
        if (loading || registrationService == null) {
            return;
        }
        Competition competition = competitionComboBox.getValue();
        if (competition == null) {
            registrations.clear();
            infoLabel.setText("Vyberte soutěž.");
            return;
        }

        List<Registration> list = registrationService.getByCompetition(competition.getId());
        User current = authService != null ? authService.getCurrentUser() : null;
        if (current != null && current.getRole() == Role.COMPETITOR && current.getCompetitor() != null) {
            long competitorId = current.getCompetitor().getId();
            list = list.stream()
                    .filter(registration -> registration.getCompetitor() != null
                            && registration.getCompetitor().getId() == competitorId)
                    .toList();
        }
        registrations.setAll(list);
        infoLabel.setText("Soutěž: " + competition.getName()
                + " (kapacita " + competition.getMaxCapacity() + ")");
    }

    public void applyRoleVisibility() {
        boolean admin = authService != null && authService.isAdmin();
        boolean loggedIn = authService != null && authService.getCurrentUser() != null;

        if (competitorSelectionBox != null) {
            competitorSelectionBox.setVisible(admin);
            competitorSelectionBox.setManaged(admin);
        }
        if (confirmButton != null) {
            confirmButton.setVisible(admin);
            confirmButton.setManaged(admin);
        }
        if (registerButton != null) {
            registerButton.setDisable(!loggedIn);
        }
    }

    @FXML
    private void onRegisterClick() {
        try {
            User current = authService.requireLoggedIn();
            Competition competition = competitionComboBox.getValue();
            if (competition == null) {
                throw new IllegalArgumentException("Vyberte soutěž.");
            }

            Competitor competitor;
            if (current.getRole() == Role.ADMIN) {
                competitor = competitorComboBox.getValue();
            } else {
                competitor = current.getCompetitor();
                if (competitor == null) {
                    throw new IllegalStateException(
                            "Přihlášený účet není navázaný na soutěžícího.");
                }
            }
            if (competitor == null) {
                throw new IllegalArgumentException("Vyberte soutěžícího.");
            }

            Registration registration = registrationService.register(competition, competitor);
            statusLabel.setText("Registrace byla vytvořena (id=" + registration.getId()
                    + ", stav " + statusText(registration.getStatus()) + ").");
            refreshTable();
        } catch (RuntimeException e) {
            statusLabel.setText("Chyba: " + e.getMessage());
        }
    }

    @FXML
    private void onConfirmClick() {
        try {
            authService.requireAdmin();
            Registration selected = registrationTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                throw new IllegalArgumentException("Vyberte registraci v tabulce.");
            }
            registrationService.confirmPayment(selected.getId());
            statusLabel.setText("Platba byla potvrzena, registrace je CONFIRMED.");
            refreshTable();
        } catch (RuntimeException e) {
            statusLabel.setText("Chyba: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelClick() {
        try {
            User current = authService.requireLoggedIn();
            Registration selected = registrationTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                throw new IllegalArgumentException("Vyberte registraci v tabulce.");
            }
            if (current.getRole() != Role.ADMIN) {
                Competitor own = current.getCompetitor();
                if (own == null || selected.getCompetitor() == null
                        || selected.getCompetitor().getId() != own.getId()) {
                    throw new IllegalStateException("Můžete zrušit jen svou registraci.");
                }
            }
            registrationService.cancel(selected.getId());
            statusLabel.setText("Registrace byla zrušena.");
            refreshTable();
        } catch (RuntimeException e) {
            statusLabel.setText("Chyba: " + e.getMessage());
        }
    }

    private void selectCompetition(Competition competition) {
        if (competition == null) {
            if (!competitionComboBox.getItems().isEmpty()) {
                competitionComboBox.getSelectionModel().selectFirst();
            }
            return;
        }
        for (Competition item : competitionComboBox.getItems()) {
            if (item.getId() == competition.getId()) {
                competitionComboBox.setValue(item);
                return;
            }
        }
        if (!competitionComboBox.getItems().isEmpty()) {
            competitionComboBox.getSelectionModel().selectFirst();
        }
    }

    private void selectCompetitor(Competitor competitor) {
        if (competitor == null) {
            return;
        }
        for (Competitor item : competitorComboBox.getItems()) {
            if (item.getId() == competitor.getId()) {
                competitorComboBox.setValue(item);
                return;
            }
        }
    }

    private String statusText(RegistrationStatus status) {
        if (status == null) {
            return "-";
        }
        return switch (status) {
            case PENDING -> "Čeká";
            case CONFIRMED -> "Potvrzeno";
            case CANCELLED -> "Zrušeno";
        };
    }
}
