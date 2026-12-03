package com.example.vis_reservation.presentation;

import com.example.vis_reservation.domain.Category;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Penalty;
import com.example.vis_reservation.domain.Registration;
import com.example.vis_reservation.domain.RegistrationStatus;
import com.example.vis_reservation.domain.Result;
import com.example.vis_reservation.domain.Role;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.RoundType;
import com.example.vis_reservation.domain.Solve;
import com.example.vis_reservation.domain.User;
import com.example.vis_reservation.domain.service.AuthService;
import com.example.vis_reservation.domain.service.CategoryService;
import com.example.vis_reservation.domain.service.CompetitionService;
import com.example.vis_reservation.domain.service.CompetitorService;
import com.example.vis_reservation.domain.service.RegistrationService;
import com.example.vis_reservation.domain.service.ResultService;
import com.example.vis_reservation.domain.service.RoundService;
import com.example.vis_reservation.domain.service.SolveService;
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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ResultsController {

    @FXML
    private ComboBox<Competition> competitionComboBox;
    @FXML
    private ComboBox<Round> roundComboBox;

    @FXML
    private VBox roundFormBox;
    @FXML
    private ComboBox<Category> categoryComboBox;
    @FXML
    private ComboBox<RoundType> roundTypeComboBox;
    @FXML
    private TextField roundLimitField;
    @FXML
    private TextField numAdvancingField;
    @FXML
    private Button createRoundButton;

    @FXML
    private TableView<Solve> solveTable;
    @FXML
    private TableColumn<Solve, String> solveCompetitorColumn;
    @FXML
    private TableColumn<Solve, Integer> attemptColumn;
    @FXML
    private TableColumn<Solve, String> timeColumn;
    @FXML
    private TableColumn<Solve, String> finalTimeColumn;
    @FXML
    private TableColumn<Solve, String> penaltyColumn;

    @FXML
    private TableView<Result> resultTable;
    @FXML
    private TableColumn<Result, String> rankColumn;
    @FXML
    private TableColumn<Result, String> resultCompetitorColumn;
    @FXML
    private Label resultSummaryLabel;
    @FXML
    private TableColumn<Result, String> averageColumn;
    @FXML
    private TableColumn<Result, String> bestColumn;

    @FXML
    private VBox solveFormBox;
    @FXML
    private ComboBox<Competitor> solveCompetitorComboBox;
    @FXML
    private TextField attemptField;
    @FXML
    private TextField timeField;
    @FXML
    private ComboBox<Penalty> penaltyComboBox;
    @FXML
    private Button saveSolveButton;
    @FXML
    private Button computeButton;
    @FXML
    private Label statusLabel;

    private final ObservableList<Solve> solves = FXCollections.observableArrayList();
    private final ObservableList<Result> results = FXCollections.observableArrayList();

    /**
     * Počet uložených výsledků v aktuálním kole. Používá se pro zobrazení
     * reálného pořadí typu "2. z 5" i tomu, kdo vidí jen svůj vlastní řádek.
     */
    private int resultParticipantCount;

    private CompetitionService competitionService;
    private RoundService roundService;
    private SolveService solveService;
    private ResultService resultService;
    private RegistrationService registrationService;
    private CompetitorService competitorService;
    private CategoryService categoryService;
    private AuthService authService;

    private boolean loading;

    @FXML
    private void initialize() {
        solveTable.setItems(solves);
        solveCompetitorColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getCompetitor() != null
                        ? data.getValue().getCompetitor().getFullName()
                        : "-"));
        attemptColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue().getAttemptNumber()));
        timeColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                UiFormat.seconds(data.getValue().getTimeMs())));
        finalTimeColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                UiFormat.seconds(data.getValue().getFinalTimeMs())));
        penaltyColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                penaltyText(data.getValue().getPenalty())));

        resultTable.setItems(results);
        rankColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                rankText(data.getValue().getRank())));
        resultCompetitorColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getCompetitor() != null
                        ? data.getValue().getCompetitor().getFullName()
                        : "-"));
        averageColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                UiFormat.seconds(data.getValue().getAverageTimeMs())));
        bestColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                UiFormat.seconds(data.getValue().getBestTimeMs())));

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
        roundComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Round round) {
                return round == null ? "" : roundText(round);
            }

            @Override
            public Round fromString(String string) {
                return null;
            }
        });
        solveCompetitorComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Competitor competitor) {
                return competitor == null ? "" : competitor.getFullName();
            }

            @Override
            public Competitor fromString(String string) {
                return null;
            }
        });
        categoryComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Category category) {
                return category == null ? "" : category.getName()
                        + " (" + category.getFormat() + ")";
            }

            @Override
            public Category fromString(String string) {
                return null;
            }
        });
        roundTypeComboBox.setItems(FXCollections.observableArrayList(RoundType.values()));
        roundTypeComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(RoundType roundType) {
                return roundType == null ? "" : roundTypeText(roundType);
            }

            @Override
            public RoundType fromString(String string) {
                return null;
            }
        });
        penaltyComboBox.setItems(FXCollections.observableArrayList(Penalty.values()));
        roundLimitField.setText("60");
        numAdvancingField.setText("8");
        attemptField.setText("1");

        competitionComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> onCompetitionChanged());
        roundComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> refreshRoundData());
    }

    public void setServices(CompetitionService competitionService,
                            RoundService roundService,
                            SolveService solveService,
                            ResultService resultService,
                            RegistrationService registrationService,
                            CompetitorService competitorService,
                            CategoryService categoryService,
                            AuthService authService) {
        this.competitionService = competitionService;
        this.roundService = roundService;
        this.solveService = solveService;
        this.resultService = resultService;
        this.registrationService = registrationService;
        this.competitorService = competitorService;
        this.categoryService = categoryService;
        this.authService = authService;
        refresh();
    }

    public void refresh() {
        if (competitionService == null) {
            return;
        }
        loading = true;
        try {
            Competition selectedCompetition = competitionComboBox.getValue();
            competitionComboBox.setItems(
                    FXCollections.observableArrayList(competitionService.getAllCompetitions()));
            selectCompetition(selectedCompetition);

            Category selectedCategory = categoryComboBox.getValue();
            categoryComboBox.setItems(
                    FXCollections.observableArrayList(categoryService.getAllCategories()));
            if (selectedCategory != null) {
                for (Category category : categoryComboBox.getItems()) {
                    if (category.getId() == selectedCategory.getId()) {
                        categoryComboBox.setValue(category);
                        break;
                    }
                }
            }
            if (categoryComboBox.getValue() == null
                    && !categoryComboBox.getItems().isEmpty()) {
                categoryComboBox.getSelectionModel().selectFirst();
            }

            loadRounds(competitionComboBox.getValue(), null);
        } finally {
            loading = false;
        }
        applyRoleVisibility();
        refreshRoundData();
    }

    private void onCompetitionChanged() {
        if (loading) {
            return;
        }
        loadRounds(competitionComboBox.getValue(), null);
        refreshRoundData();
    }

    private void loadRounds(Competition competition, Round preferred) {
        List<Round> rounds = competition != null
                ? roundService.getByCompetition(competition.getId())
                : List.of();
        roundComboBox.setItems(FXCollections.observableArrayList(rounds));
        if (!rounds.isEmpty()) {
            if (preferred != null) {
                for (Round round : rounds) {
                    if (round.getId() == preferred.getId()) {
                        roundComboBox.setValue(round);
                        return;
                    }
                }
            }
            roundComboBox.getSelectionModel().selectFirst();
        }
    }

    private void refreshRoundData() {
        if (loading || solveService == null) {
            return;
        }
        Round round = roundComboBox.getValue();
        if (round == null) {
            solves.clear();
            results.clear();
            resultParticipantCount = 0;
            if (resultSummaryLabel != null) {
                resultSummaryLabel.setText("");
            }
            solveCompetitorComboBox.setItems(FXCollections.observableArrayList());
            return;
        }

        User current = authService != null ? authService.getCurrentUser() : null;
        boolean competitorOnly = current != null
                && current.getRole() == Role.COMPETITOR
                && current.getCompetitor() != null;
        long ownCompetitorId = competitorOnly ? current.getCompetitor().getId() : -1;

        List<Solve> roundSolves = new ArrayList<>(solveService.getByRound(round.getId()));
        if (competitorOnly) {
            roundSolves.removeIf(solve -> solve.getCompetitor() == null
                    || solve.getCompetitor().getId() != ownCompetitorId);
        }
        roundSolves.sort(Comparator
                .comparing((Solve solve) -> solve.getCompetitor() != null
                        ? solve.getCompetitor().getFullName()
                        : "")
                .thenComparingInt(Solve::getAttemptNumber));
        solves.setAll(roundSolves);

        // Pořadí se vždy bere z výsledků celého kola. Závodník sice vidí jen
        // svůj řádek, ale pořadí musí odpovídat všem soutěžícím.
        List<Result> allRoundResults = new ArrayList<>(
                resultService.getByRound(round.getId()));
        resultParticipantCount = allRoundResults.size();

        Result ownResult = null;
        if (competitorOnly) {
            ownResult = allRoundResults.stream()
                    .filter(result -> result.getCompetitor() != null
                            && result.getCompetitor().getId() == ownCompetitorId)
                    .findFirst()
                    .orElse(null);
        }

        List<Result> roundResults = new ArrayList<>(allRoundResults);
        if (competitorOnly) {
            roundResults.removeIf(result -> result.getCompetitor() == null
                    || result.getCompetitor().getId() != ownCompetitorId);
        }
        roundResults.sort(Comparator.comparing(
                result -> result.getRank() != null ? result.getRank() : Integer.MAX_VALUE));
        results.setAll(roundResults);
        resultTable.refresh();
        updateResultSummary(competitorOnly, ownResult);

        loadSolveCompetitors(round);
    }

    private void updateResultSummary(boolean competitorOnly, Result ownResult) {
        if (resultSummaryLabel == null) {
            return;
        }
        if (competitorOnly) {
            if (ownResult != null) {
                resultSummaryLabel.setText("Vaše pořadí: "
                        + rankText(ownResult.getRank())
                        + " (průměr " + UiFormat.seconds(ownResult.getAverageTimeMs())
                        + ", nejlepší " + UiFormat.seconds(ownResult.getBestTimeMs()) + ")");
            } else if (resultParticipantCount == 0) {
                resultSummaryLabel.setText(
                        "Výsledky tohoto kola zatím nejsou vypočtené.");
            } else {
                resultSummaryLabel.setText("V tomto kole nemáte vypočtený výsledek.");
            }
            return;
        }

        if (resultParticipantCount == 0) {
            resultSummaryLabel.setText("Výsledky tohoto kola zatím nejsou vypočtené.");
        } else {
            resultSummaryLabel.setText("Výsledky: "
                    + competitorCountText(resultParticipantCount) + ".");
        }
    }

    private String rankText(Integer rank) {
        if (rank == null) {
            return "-";
        }
        if (resultParticipantCount > 0) {
            return rank + ". z " + resultParticipantCount;
        }
        return rank + ".";
    }

    private String competitorCountText(int count) {
        if (count == 1) {
            return "1 soutěžící";
        }
        if (count >= 2 && count <= 4) {
            return count + " soutěžící";
        }
        return count + " soutěžících";
    }

    private void loadSolveCompetitors(Round round) {
        if (competitorService == null || registrationService == null) {
            return;
        }
        Map<Long, Competitor> participants = new LinkedHashMap<>();
        for (Registration registration
                : registrationService.getByCompetition(round.getCompetition().getId())) {
            if (registration.getStatus() != RegistrationStatus.CANCELLED
                    && registration.getCompetitor() != null) {
                participants.put(registration.getCompetitor().getId(),
                        registration.getCompetitor());
            }
        }
        for (Solve solve : solveService.getByRound(round.getId())) {
            if (solve.getCompetitor() != null) {
                participants.putIfAbsent(solve.getCompetitor().getId(),
                        solve.getCompetitor());
            }
        }
        if (participants.isEmpty()) {
            for (Competitor competitor : competitorService.getAllCompetitors()) {
                participants.put(competitor.getId(), competitor);
            }
        }
        List<Competitor> items = new ArrayList<>(participants.values());
        items.sort(Comparator.comparing(Competitor::getFullName));

        Competitor selected = solveCompetitorComboBox.getValue();
        solveCompetitorComboBox.setItems(FXCollections.observableArrayList(items));
        if (selected != null) {
            for (Competitor competitor : items) {
                if (competitor.getId() == selected.getId()) {
                    solveCompetitorComboBox.setValue(competitor);
                    return;
                }
            }
        }
    }

    public void applyRoleVisibility() {
        boolean admin = authService != null && authService.isAdmin();
        if (roundFormBox != null) {
            roundFormBox.setVisible(admin);
            roundFormBox.setManaged(admin);
        }
        solveFormBox.setVisible(admin);
        solveFormBox.setManaged(admin);
        computeButton.setVisible(admin);
        computeButton.setManaged(admin);
    }

    @FXML
    private void onCreateRoundClick() {
        try {
            authService.requireAdmin();
            Competition competition = competitionComboBox.getValue();
            if (competition == null) {
                throw new IllegalArgumentException("Vyberte soutěž.");
            }
            Category category = categoryComboBox.getValue();
            if (category == null) {
                throw new IllegalArgumentException("Vyberte kategorii.");
            }
            RoundType roundType = roundTypeComboBox.getValue();
            if (roundType == null) {
                throw new IllegalArgumentException("Vyberte typ kola.");
            }
            int timeLimitMs = UiFormat.parseSecondsToMillis(text(roundLimitField));
            int numAdvancing = parseNonNegative(text(numAdvancingField));

            Round round = new Round(roundService.nextId(), competition, category,
                    roundType, timeLimitMs, numAdvancing);
            roundService.save(round);

            statusLabel.setText("Kolo bylo vytvořeno (" + roundText(round) + ").");
            loadRounds(competition, round);
            refreshRoundData();
        } catch (RuntimeException e) {
            statusLabel.setText("Chyba: " + e.getMessage());
        }
    }

    @FXML
    private void onSaveSolveClick() {
        try {
            authService.requireAdmin();
            Round round = roundComboBox.getValue();
            if (round == null) {
                throw new IllegalArgumentException("Vyberte kolo.");
            }
            Competitor competitor = solveCompetitorComboBox.getValue();
            if (competitor == null) {
                throw new IllegalArgumentException("Vyberte soutěžícího.");
            }
            int attemptNumber = parseAttempt(text(attemptField));
            int timeMs = UiFormat.parseSecondsToMillis(text(timeField));
            Penalty penalty = penaltyComboBox.getValue();
            if (penalty == null) {
                throw new IllegalArgumentException("Vyberte penalizaci.");
            }

            Solve existing = solveService
                    .getByRoundAndCompetitor(round.getId(), competitor.getId())
                    .stream()
                    .filter(solve -> solve.getAttemptNumber() == attemptNumber)
                    .findFirst()
                    .orElse(null);
            long id = existing != null ? existing.getId() : solveService.nextId();

            solveService.save(new Solve(id, round, competitor, attemptNumber, timeMs, penalty));
            statusLabel.setText("Pokus č. " + attemptNumber + " byl uložen ("
                    + UiFormat.seconds(timeMs) + ", " + penaltyText(penalty) + ").");
            timeField.clear();
            attemptField.setText(String.valueOf(attemptNumber + 1));
            refreshRoundData();
        } catch (RuntimeException e) {
            statusLabel.setText("Chyba: " + e.getMessage());
        }
    }

    @FXML
    private void onComputeClick() {
        try {
            authService.requireAdmin();
            Round round = roundComboBox.getValue();
            if (round == null) {
                throw new IllegalArgumentException("Vyberte kolo.");
            }
            List<Result> computed = resultService.computeForRound(round);
            statusLabel.setText("Výsledky byly přepočítány (" + computed.size()
                    + " soutěžících).");
            refreshRoundData();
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

    private String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private int parseAttempt(String value) {
        try {
            int attempt = Integer.parseInt(value);
            if (attempt <= 0) {
                throw new NumberFormatException();
            }
            return attempt;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Číslo pokusu musí být kladné celé číslo.");
        }
    }

    private int parseNonNegative(String value) {
        try {
            int number = Integer.parseInt(value);
            if (number < 0) {
                throw new NumberFormatException();
            }
            return number;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Počet postupujících musí být nezáporné celé číslo.");
        }
    }

    private String roundText(Round round) {
        String category = round.getCategory() != null
                ? round.getCategory().getName()
                : "?";
        String type = roundTypeText(round.getRoundType());
        return category + " – " + type + " (limit "
                + UiFormat.seconds(round.getTimeLimitMs()) + ")";
    }

    private String roundTypeText(RoundType roundType) {
        if (roundType == null) {
            return "-";
        }
        return switch (roundType) {
            case FIRST -> "1. kolo";
            case SEMI -> "Semifinále";
            case FINAL -> "Finále";
        };
    }

    private String penaltyText(Penalty penalty) {
        if (penalty == null) {
            return "-";
        }
        return switch (penalty) {
            case NONE -> "Bez penalizace";
            case PLUS_TWO -> "+2 s";
            case DNF -> "DNF";
        };
    }
}
