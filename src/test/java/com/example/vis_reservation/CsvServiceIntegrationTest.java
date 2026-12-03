package com.example.vis_reservation;

import com.example.vis_reservation.data.connector.GlobalConnector;
import com.example.vis_reservation.data.connector.TextConnector;
import com.example.vis_reservation.data.db.CsvStorage;
import com.example.vis_reservation.data.unitofwork.TextUnitOfWork;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.Penalty;
import com.example.vis_reservation.domain.Result;
import com.example.vis_reservation.domain.Role;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.RoundType;
import com.example.vis_reservation.domain.Solve;
import com.example.vis_reservation.domain.security.CurrentUserContext;
import com.example.vis_reservation.domain.service.AuthService;
import com.example.vis_reservation.domain.service.CategoryService;
import com.example.vis_reservation.domain.service.CompetitionService;
import com.example.vis_reservation.domain.service.CompetitorService;
import com.example.vis_reservation.domain.service.OrganizerService;
import com.example.vis_reservation.domain.service.RegistrationService;
import com.example.vis_reservation.domain.service.ResultService;
import com.example.vis_reservation.domain.service.RoundService;
import com.example.vis_reservation.domain.service.SolveService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvServiceIntegrationTest {

    @TempDir
    Path directory;

    private GlobalConnector connector;

    @BeforeEach
    void setUp() {
        TextConnector textConnector = new TextConnector(directory);
        CsvStorage storage = new CsvStorage(textConnector);
        storage.createTables();
        storage.seedData();
        connector = new GlobalConnector(textConnector);
        CurrentUserContext.clear();
    }

    @AfterEach
    void tearDown() {
        CurrentUserContext.clear();
    }

    @Test
    void csvSeedDataAreAvailableAndFilesHaveHeaders() throws Exception {
        CompetitorService competitorService = connector.createCompetitorService();
        CompetitionService competitionService = connector.createCompetitionService();
        AuthService authService = connector.createAuthService();

        assertEquals(4, competitorService.getAllCompetitors().size());
        assertEquals("Jan Novák", competitorService.getByWcaId("2019NOVA01").getFullName());
        assertEquals(3, competitionService.getAllCompetitions().size());
        assertEquals(Role.ADMIN, authService.login("admin", "admin").getRole());

        for (String table : List.of("organizer", "competitor", "category", "competition",
                "registration", "round", "solve", "result", "user")) {
            Path file = directory.resolve(table + ".csv");
            assertTrue(Files.exists(file), "Chybí CSV soubor " + table);
            assertTrue(Files.readString(file).startsWith("id,"),
                    "CSV soubor " + table + " nemá hlavičku začínající id,");
        }
    }

    @Test
    void fullFlowWorksOnCsvAndSurvivesRestart() {
        AuthService authService = connector.createAuthService();
        authService.login("admin", "admin");

        CompetitorService competitorService = connector.createCompetitorService();
        OrganizerService organizerService = connector.createOrganizerService();
        CompetitionService competitionService = connector.createCompetitionService();
        CategoryService categoryService = connector.createCategoryService();
        RoundService roundService = connector.createRoundService();
        RegistrationService registrationService = connector.createRegistrationService();
        SolveService solveService = connector.createSolveService();
        ResultService resultService = connector.createResultService();

        Competitor competitor = new Competitor(
                competitorService.nextId(), "2026CSV001", "Csv", "Test",
                "CZE", LocalDate.of(2000, 2, 2));
        competitorService.save(competitor);

        Competition competition = new Competition(
                competitionService.nextId(), "CSV pohár", "Brno",
                LocalDate.of(2026, 10, 10), 8, organizerService.getAllOrganizers().get(0));
        competitionService.save(competition);

        Round round = new Round(
                roundService.nextId(), competition,
                categoryService.getByName("3x3x3"), RoundType.FINAL, 60_000, 3);
        roundService.save(round);

        registrationService.register(competition, competitor);
        int[] times = {9_000, 10_000, 11_000, 12_000, 13_000};
        for (int attempt = 1; attempt <= times.length; attempt++) {
            solveService.save(new Solve(solveService.nextId(), round, competitor,
                    attempt, times[attempt - 1], Penalty.NONE));
        }

        List<Result> results = resultService.computeForRound(round);
        assertEquals(1, results.size());
        assertEquals(11_000, results.get(0).getAverageTimeMs());
        assertEquals(9_000, results.get(0).getBestTimeMs());

        // Nové připojení simuluje restart aplikace: data musí být v souborech.
        GlobalConnector restarted = new GlobalConnector(new TextConnector(directory));
        Competitor persisted = restarted.createCompetitorService()
                .getByWcaId("2026CSV001");
        assertNotNull(persisted);
        assertEquals("Csv Test", persisted.getFullName());

        Round persistedRound = restarted.createRoundService().getById(round.getId());
        List<Result> persistedResults = restarted.createResultService()
                .computeForRound(persistedRound);
        assertEquals(1, persistedResults.size());
        assertEquals(11_000, persistedResults.get(0).getAverageTimeMs());
    }

    @Test
    void textUnitOfWorkBuffersCommitAndTracksIdentityMap() {
        Organizer organizer = new Organizer(999, "Testovací klub",
                "test@klub.cz", "+420 111 222 333");

        TextUnitOfWork unitOfWork = new TextUnitOfWork(directory);
        try {
            unitOfWork.createOrganizerDao().save(organizer);

            // Před commitem jiné připojení změnu nevidí (buffer v paměti).
            assertNull(new TextConnector(directory).createOrganizerDao().findById(999));
            Organizer loaded = unitOfWork.createOrganizerDao().findById(999);
            assertNotNull(loaded);

            // Identity Map vrací v rámci Unit of Work stále stejnou instanci.
            assertSame(loaded, unitOfWork.createOrganizerDao().findById(999));
            assertSame(loaded, unitOfWork.getIdentityMap()
                    .get(Organizer.class, 999, () -> null));

            unitOfWork.commit();
        } finally {
            unitOfWork.close();
        }

        assertNotNull(new TextConnector(directory).createOrganizerDao().findById(999));
    }

    @Test
    void textUnitOfWorkRollbackDiscardsBufferedChanges() {
        TextUnitOfWork unitOfWork = new TextUnitOfWork(directory);
        try {
            unitOfWork.createOrganizerDao().save(new Organizer(1000, "Zahozený klub",
                    "zahodit@klub.cz", null));
            assertNotNull(unitOfWork.createOrganizerDao().findById(1000));

            unitOfWork.rollback();
        } finally {
            unitOfWork.close();
        }

        assertNull(new TextConnector(directory).createOrganizerDao().findById(1000));
    }
}
