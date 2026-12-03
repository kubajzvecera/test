package com.example.vis_reservation.presentation;

import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.service.AuthService;
import com.example.vis_reservation.domain.service.CompetitorService;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class CompetitorsController {

    @FXML
    private TableView<Competitor> competitorTable;
    @FXML
    private TableColumn<Competitor, String> wcaColumn;
    @FXML
    private TableColumn<Competitor, String> nameColumn;
    @FXML
    private TableColumn<Competitor, String> nationalityColumn;
    @FXML
    private TableColumn<Competitor, String> birthDateColumn;

    @FXML
    private VBox adminBox;
    @FXML
    private TextField wcaField;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private TextField nationalityField;
    @FXML
    private TextField birthDateField;
    @FXML
    private Button saveButton;
    @FXML
    private Button clearButton;
    @FXML
    private Label statusLabel;

    private final ObservableList<Competitor> competitors = FXCollections.observableArrayList();

    private CompetitorService competitorService;
    private AuthService authService;

    @FXML
    private void initialize() {
        competitorTable.setItems(competitors);
        wcaColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getWcaId() != null ? data.getValue().getWcaId() : "-"));
        nameColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getFullName()));
        nationalityColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getNationality()));
        birthDateColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                UiFormat.date(data.getValue().getBirthDate())));

        competitorTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, selected) -> fillForm(selected));
    }

    public void setServices(CompetitorService competitorService, AuthService authService) {
        this.competitorService = competitorService;
        this.authService = authService;
        refresh();
    }

    public void refresh() {
        if (competitorService == null) {
            return;
        }
        Competitor selected = competitorTable.getSelectionModel().getSelectedItem();
        competitors.setAll(competitorService.getAllCompetitors());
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
            authService.requireAdmin();
            String wcaId = text(wcaField);
            String firstName = text(firstNameField);
            String lastName = text(lastNameField);
            String nationality = text(nationalityField);
            LocalDate birthDate = parseDate(text(birthDateField));

            Competitor selected = competitorTable.getSelectionModel().getSelectedItem();
            long id = selected != null ? selected.getId() : competitorService.nextId();
            Competitor competitor = new Competitor(id,
                    wcaId.isBlank() ? null : wcaId,
                    firstName, lastName, nationality, birthDate);
            competitorService.save(competitor);

            statusLabel.setText("Soutěžící byl uložen.");
            refresh();
            selectById(id);
        } catch (RuntimeException e) {
            statusLabel.setText("Chyba: " + e.getMessage());
        }
    }

    @FXML
    private void onClearClick() {
        competitorTable.getSelectionModel().clearSelection();
        wcaField.clear();
        firstNameField.clear();
        lastNameField.clear();
        nationalityField.clear();
        birthDateField.clear();
        statusLabel.setText("");
    }

    private void fillForm(Competitor competitor) {
        if (competitor == null) {
            return;
        }
        wcaField.setText(competitor.getWcaId() != null ? competitor.getWcaId() : "");
        firstNameField.setText(competitor.getFirstName());
        lastNameField.setText(competitor.getLastName());
        nationalityField.setText(competitor.getNationality());
        birthDateField.setText(competitor.getBirthDate() != null
                ? competitor.getBirthDate().toString()
                : "");
    }

    private void selectById(long id) {
        for (Competitor competitor : competitors) {
            if (competitor.getId() == id) {
                competitorTable.getSelectionModel().select(competitor);
                return;
            }
        }
    }

    private String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private LocalDate parseDate(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Datum narození je povinné.");
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Datum musí být ve formátu RRRR-MM-DD.");
        }
    }
}
