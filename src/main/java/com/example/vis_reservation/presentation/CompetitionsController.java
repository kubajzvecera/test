package com.example.vis_reservation.presentation;

import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.service.AuthService;
import com.example.vis_reservation.domain.service.CompetitionService;
import com.example.vis_reservation.domain.service.OrganizerService;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class CompetitionsController {

    @FXML
    private TableView<Competition> competitionTable;
    @FXML
    private TableColumn<Competition, String> nameColumn;
    @FXML
    private TableColumn<Competition, String> cityColumn;
    @FXML
    private TableColumn<Competition, String> dateColumn;
    @FXML
    private TableColumn<Competition, Integer> capacityColumn;
    @FXML
    private TableColumn<Competition, String> organizerColumn;

    @FXML
    private VBox adminBox;
    @FXML
    private TextField nameField;
    @FXML
    private TextField cityField;
    @FXML
    private TextField dateField;
    @FXML
    private TextField capacityField;
    @FXML
    private ComboBox<Organizer> organizerComboBox;
    @FXML
    private Button saveButton;
    @FXML
    private Button clearButton;
    @FXML
    private Label statusLabel;

    private final ObservableList<Competition> competitions = FXCollections.observableArrayList();

    private CompetitionService competitionService;
    private OrganizerService organizerService;
    private AuthService authService;

    @FXML
    private void initialize() {
        competitionTable.setItems(competitions);
        nameColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getName()));
        cityColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getCity()));
        dateColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(UiFormat.date(data.getValue().getStartDate())));
        capacityColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getMaxCapacity()));
        organizerColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getOrganizer() != null ? data.getValue().getOrganizer().getName() : "-"));

        competitionTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, selected) -> fillForm(selected));

        organizerComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Organizer organizer) {
                return organizer == null ? "" : organizer.getName();
            }

            @Override
            public Organizer fromString(String string) {
                return null;
            }
        });
    }

    public void setServices(CompetitionService competitionService,
                            OrganizerService organizerService,
                            AuthService authService) {
        this.competitionService = competitionService;
        this.organizerService = organizerService;
        this.authService = authService;
        organizerComboBox.setItems(FXCollections.observableArrayList(organizerService.getAllOrganizers()));
        refresh();
    }

    public void refresh() {
        if (competitionService == null) {
            return;
        }
        Competition selected = competitionTable.getSelectionModel().getSelectedItem();
        competitions.setAll(competitionService.getAllCompetitions());
        if (selected != null) {
            selectById(selected.getId());
        }
        applyRoleVisibility();
    }

    public void applyRoleVisibility() {
        boolean admin = authService != null && authService.isAdmin();
        adminBox.setVisible(admin);
        adminBox.setManaged(admin);
    }

    @FXML
    private void onSaveClick() {
        try {
            if (authService != null) {
                authService.requireAdmin();
            }
            String name = text(nameField);
            String city = text(cityField);
            LocalDate startDate = parseDate(text(dateField));
            int capacity = parseCapacity(text(capacityField));
            Organizer organizer = organizerComboBox.getValue();

            Competition selected = competitionTable.getSelectionModel().getSelectedItem();
            long id = selected != null ? selected.getId() : competitionService.nextId();
            Competition competition = new Competition(id, name, city, startDate, capacity, organizer);
            competitionService.save(competition);

            statusLabel.setText("Soutěž byla uložena.");
            refresh();
            selectById(id);
        } catch (RuntimeException e) {
            statusLabel.setText("Chyba: " + e.getMessage());
        }
    }

    @FXML
    private void onClearClick() {
        competitionTable.getSelectionModel().clearSelection();
        nameField.clear();
        cityField.clear();
        dateField.clear();
        capacityField.clear();
        organizerComboBox.getSelectionModel().clearSelection();
        statusLabel.setText("");
    }

    private void fillForm(Competition competition) {
        if (competition == null) {
            return;
        }
        nameField.setText(competition.getName());
        cityField.setText(competition.getCity());
        dateField.setText(competition.getStartDate() != null ? competition.getStartDate().toString() : "");
        capacityField.setText(String.valueOf(competition.getMaxCapacity()));
        organizerComboBox.setValue(competition.getOrganizer());
    }

    private void selectById(long id) {
        for (Competition competition : competitions) {
            if (competition.getId() == id) {
                competitionTable.getSelectionModel().select(competition);
                return;
            }
        }
    }

    private String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private LocalDate parseDate(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Datum soutěže je povinné.");
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Datum musí být ve formátu RRRR-MM-DD.");
        }
    }

    private int parseCapacity(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapacita musí být celé číslo.");
        }
    }
}
