package com.example.vis_reservation;

import com.example.vis_reservation.data.connector.GlobalConnector;
import com.example.vis_reservation.data.connector.SQLConnector;
import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.db.Storage;
import com.example.vis_reservation.data.unitofwork.IUnitOfWork;
import com.example.vis_reservation.data.unitofwork.IUnitOfWorkFactory;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.Penalty;
import com.example.vis_reservation.domain.RegistrationStatus;
import com.example.vis_reservation.domain.Result;
import com.example.vis_reservation.domain.Role;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.RoundType;
import com.example.vis_reservation.domain.Solve;
import com.example.vis_reservation.domain.User;
import com.example.vis_reservation.domain.security.AuthorizationException;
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

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceIntegrationTest {

    private Database database;
    private GlobalConnector connector;

    @BeforeEach
    void setUp() throws SQLException {
        String url = "jdbc:h2:mem:vis_test_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1";
        database = Database.forUrl(url, "sa", "");
        database.init();
        Storage storage = new Storage(database);
        storage.dropTables();
        storage.createTables();
        storage.seedData();
        connector = new GlobalConnector(new SQLConnector(database));
        CurrentUserContext.clear();
    }

    @AfterEach
    void tearDown() {
        database.close();
        CurrentUserContext.clear();
    }

    @Test
    void seedDataAreAvailableThroughDaos() {
        CompetitorService competitorService = connector.createCompetitorService();
        CompetitionService competitionService = connector.createCompetitionService();

        assertEquals(4, competitorService.getAllCompetitors().size());
        assertEquals("Jan Novák", competitorService.getByWcaId("2019NOVA01").getFullName());

        List<Competition> competitions = competitionService.getAllCompetitions();
        assertEquals(3, competitions.size());
        assertNotNull(competitions.get(0).getOrganizer());
        assertEquals("Czech Speedcubing Association",
                competitions.get(0).getOrganizer().getName());
    }

    @Test
    void loginDistinguishesAdminAndCompetitor() {
        AuthService authService = connector.createAuthService();

        User admin = authService.login("admin", "admin");
        assertEquals(Role.ADMIN, admin.getRole());
        assertTrue(authService.isAdmin());

        authService.logout();
        User competitor = authService.login("jan", "jan");
        assertEquals(Role.COMPETITOR, competitor.getRole());
        assertFalse(authService.isAdmin());
        assertEquals("Jan Novák", competitor.getCompetitor().getFullName());
        assertThrows(AuthorizationException.class, authService::requireAdmin);
    }

    @Test
    void registrationChecksDuplicityAndCapacity() {
        RegistrationService registrationService = connector.createRegistrationService();
        CompetitionService competitionService = connector.createCompetitionService();
        CompetitorService competitorService = connector.createCompetitorService();

        Competition competition = competitionService.getById(1);
        Competitor competitor = competitorService.getById(4);

        var registration = registrationService.register(competition, competitor);
        assertEquals(RegistrationStatus.PENDING, registration.getStatus());
        assertFalse(registration.isPaid());

        assertThrows(IllegalStateException.class,
                () -> registrationService.register(competition, competitorService.getById(1)));

        registrationService.confirmPayment(registration.getId());
        assertEquals(RegistrationStatus.CONFIRMED,
                registrationService.getById(registration.getId()).getStatus());
        assertTrue(registrationService.getById(registration.getId()).isPaid());

        registrationService.cancel(registration.getId());
        var reactivated = registrationService.register(competition, competitor);
        assertEquals(registration.getId(), reactivated.getId());
        assertEquals(RegistrationStatus.PENDING, reactivated.getStatus());
        assertFalse(reactivated.isPaid());
    }

    @Test
    void solveValidationRejectsDuplicateAttemptAndTimeOverLimit() {
        RoundService roundService = connector.createRoundService();
        CompetitorService competitorService = connector.createCompetitorService();
        SolveService solveService = connector.createSolveService();

        Round round = roundService.getById(1);
        Competitor competitor = competitorService.getById(1);

        Solve duplicate = new Solve(0, round, competitor, 1, 10_000, Penalty.NONE);
        assertThrows(IllegalStateException.class, () -> solveService.save(duplicate));

        Solve tooSlow = new Solve(0, round, competitor, 6, 700_000, Penalty.NONE);
        assertThrows(IllegalArgumentException.class, () -> solveService.save(tooSlow));

        Solve valid = new Solve(0, round, competitor, 6, 12_000, Penalty.PLUS_TWO);
        solveService.save(valid);
        assertEquals(14_000, solveService.getByRoundAndCompetitor(1, 1).get(5).getFinalTimeMs());
    }

    @Test
    void resultsAreComputedWithTrimmedAverageAndRanking() {
        RoundService roundService = connector.createRoundService();
        ResultService resultService = connector.createResultService();

        List<Result> results = resultService.computeForRound(roundService.getById(1));

        assertEquals(3, results.size());
        assertEquals(1, results.get(0).getRank());
        assertEquals(12_300, results.get(0).getAverageTimeMs());
        assertEquals(11_890, results.get(0).getBestTimeMs());

        assertEquals(2, results.get(1).getRank());
        assertEquals(14_467, results.get(1).getAverageTimeMs());

        assertEquals(3, results.get(2).getRank());
        assertEquals(17_033, results.get(2).getAverageTimeMs());
    }

    @Test
    void avg5HandlesOneDnfByRemovingBestAndDnf() {
        RoundService roundService = connector.createRoundService();
        ResultService resultService = connector.createResultService();

        List<Result> results = resultService.computeForRound(roundService.getById(3));
        Result second = results.stream()
                .filter(r -> r.getCompetitor().getId() == 2)
                .findFirst()
                .orElseThrow();

        assertEquals(5_300, second.getAverageTimeMs());
        assertEquals(5_100, second.getBestTimeMs());
        assertEquals(2, second.getRank());
    }

    @Test
    void fullFlowCreatesCompetitorCompetitionRegistrationSolvesAndResults() {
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
                competitorService.nextId(), "2026TEST01", "Test", "Soutěžící",
                "CZE", LocalDate.of(2000, 1, 1));
        competitorService.save(competitor);
        assertEquals("Test Soutěžící", competitorService.getByWcaId("2026TEST01").getFullName());

        Competition competition = new Competition(
                competitionService.nextId(), "Testovací pohár", "Praha",
                LocalDate.of(2026, 9, 12), 10, organizerService.getAllOrganizers().get(0));
        competitionService.save(competition);
        assertNotNull(competitionService.getById(competition.getId()));

        Round round = new Round(
                roundService.nextId(), competition,
                categoryService.getByName("3x3x3"), RoundType.FINAL, 60_000, 3);
        roundService.save(round);

        var registration = registrationService.register(competition, competitor);
        assertEquals(RegistrationStatus.PENDING, registration.getStatus());
        registrationService.confirmPayment(registration.getId());
        assertEquals(RegistrationStatus.CONFIRMED,
                registrationService.getById(registration.getId()).getStatus());

        int[] times = {10_000, 11_000, 12_000, 13_000, 14_000};
        for (int attempt = 1; attempt <= times.length; attempt++) {
            solveService.save(new Solve(solveService.nextId(), round, competitor,
                    attempt, times[attempt - 1], Penalty.NONE));
        }

        List<Result> results = resultService.computeForRound(round);
        assertEquals(1, results.size());
        assertEquals(12_000, results.get(0).getAverageTimeMs());
        assertEquals(10_000, results.get(0).getBestTimeMs());
        assertEquals(1, results.get(0).getRank());
    }

    @Test
    void createTablesMigratesLegacyTemplateSchema() throws SQLException {
        Connection legacyConnection = DriverManager.getConnection(
                "jdbc:h2:mem:vis_legacy_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1", "sa", "");
        Database legacyDatabase = Database.fromConnection(legacyConnection);
        try {
            legacyDatabase.update("""
                    CREATE TABLE CUSTOMER (
                        id BIGINT PRIMARY KEY,
                        fname VARCHAR(100)
                    )
                    """);
            legacyDatabase.update("""
                    CREATE TABLE APP_USER (
                        id BIGINT PRIMARY KEY,
                        username VARCHAR(100) NOT NULL UNIQUE,
                        password VARCHAR(100) NOT NULL,
                        role VARCHAR(50) NOT NULL,
                        customer_id BIGINT,
                        FOREIGN KEY (customer_id) REFERENCES CUSTOMER(id)
                    )
                    """);

            Storage storage = new Storage(legacyDatabase);
            storage.createTables();
            storage.seedData();

            AuthService authService = new GlobalConnector(new SQLConnector(legacyDatabase))
                    .createAuthService();
            assertEquals(Role.ADMIN, authService.login("admin", "admin").getRole());
        } finally {
            legacyDatabase.close();
        }
    }

    @Test
    void sqlUnitOfWorkCommitsRollsBackAndTracksIdentityMap() {
        IUnitOfWorkFactory factory = connector.getUnitOfWorkFactory();
        assertNotNull(factory);

        // Rollback zahodí nepotvrzené změny.
        try (IUnitOfWork uow = factory.createUnitOfWork()) {
            uow.createOrganizerDao().save(new Organizer(900, "Zahozený klub",
                    "rollback@klub.cz", null));
            assertNotNull(uow.createOrganizerDao().findById(900));
            uow.rollback();
        }
        assertNull(connector.createOrganizerDao().findById(900));

        // Commit uloží změny a Identity Map vrací v rámci UoW tutéž instanci.
        try (IUnitOfWork uow = factory.createUnitOfWork()) {
            uow.createOrganizerDao().save(new Organizer(901, "Potvrzený klub",
                    "commit@klub.cz", "+420 777 888 999"));
            Organizer first = uow.createOrganizerDao().findById(901);
            Organizer second = uow.createOrganizerDao().findById(901);
            assertNotNull(first);
            assertSame(first, second);
            assertSame(first, uow.getIdentityMap().get(Organizer.class, 901, () -> null));
            uow.commit();
        }
        assertNotNull(connector.createOrganizerDao().findById(901));
    }
}
