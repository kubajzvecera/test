package com.example.vis_reservation.data.db;

import com.example.vis_reservation.domain.Category;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.Penalty;
import com.example.vis_reservation.domain.Registration;
import com.example.vis_reservation.domain.RegistrationStatus;
import com.example.vis_reservation.domain.Result;
import com.example.vis_reservation.domain.Role;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.RoundType;
import com.example.vis_reservation.domain.Solve;
import com.example.vis_reservation.domain.User;

import java.sql.SQLException;

/**
 * Zakladni databazove schema a seed data pro SQL (H2) uloziste.
 *
 * <p>Storage zamerne neobsahuje business logiku. Jen pripravi tabulky a
 * ukazkova data, se kterymi pak pracuji DAO a sluzby.</p>
 */
public class Storage {

    private final Database database;

    public Storage(Database database) {
        this.database = database;
    }

    /**
     * Odstrani vsechny tabulky. Pouziva se hlavne v testech a pri cistem
     * spusteni aplikace.
     */
    public void dropTables() throws SQLException {
        database.update("DROP TABLE IF EXISTS RESULT CASCADE");
        database.update("DROP TABLE IF EXISTS SOLVE CASCADE");
        database.update("DROP TABLE IF EXISTS COMPETITION_ROUND CASCADE");
        database.update("DROP TABLE IF EXISTS REGISTRATION CASCADE");
        database.update("DROP TABLE IF EXISTS COMPETITION CASCADE");
        database.update("DROP TABLE IF EXISTS APP_USER CASCADE");
        database.update("DROP TABLE IF EXISTS CATEGORY CASCADE");
        database.update("DROP TABLE IF EXISTS COMPETITOR CASCADE");
        database.update("DROP TABLE IF EXISTS ORGANIZER CASCADE");

        dropLegacyTables();
    }

    /**
     * Vytvori tabulky, pokud jeste neexistuji. Zaroven odstrani tabulky
     * stare sablony (Item/Order/Customer/Address), aby se novy model
     * nepletl se starym.
     */
    public void createTables() throws SQLException {
        dropLegacyTables();

        database.update("""
                CREATE TABLE IF NOT EXISTS ORGANIZER (
                    id BIGINT PRIMARY KEY,
                    name VARCHAR(150) NOT NULL,
                    email VARCHAR(150) NOT NULL,
                    phone VARCHAR(30)
                )
                """
        );
        database.update("""
                CREATE TABLE IF NOT EXISTS COMPETITOR (
                    id BIGINT PRIMARY KEY,
                    wca_id VARCHAR(20) UNIQUE,
                    first_name VARCHAR(100) NOT NULL,
                    last_name VARCHAR(100) NOT NULL,
                    nationality VARCHAR(100) NOT NULL,
                    birth_date DATE NOT NULL
                )
                """
        );
        database.update("""
                CREATE TABLE IF NOT EXISTS CATEGORY (
                    id BIGINT PRIMARY KEY,
                    name VARCHAR(50) NOT NULL UNIQUE,
                    category_format VARCHAR(20) NOT NULL
                )
                """
        );
        database.update("""
                CREATE TABLE IF NOT EXISTS COMPETITION (
                    id BIGINT PRIMARY KEY,
                    name VARCHAR(150) NOT NULL,
                    city VARCHAR(100) NOT NULL,
                    start_date DATE NOT NULL,
                    max_capacity INT NOT NULL,
                    organizer_id BIGINT NOT NULL,
                    CONSTRAINT FK_COMPETITION_ORGANIZER
                        FOREIGN KEY (organizer_id) REFERENCES ORGANIZER(id)
                )
                """
        );
        database.update("""
                CREATE TABLE IF NOT EXISTS REGISTRATION (
                    id BIGINT PRIMARY KEY,
                    competition_id BIGINT NOT NULL,
                    competitor_id BIGINT NOT NULL,
                    registration_datetime TIMESTAMP NOT NULL,
                    status VARCHAR(20) NOT NULL,
                    paid BOOLEAN NOT NULL DEFAULT FALSE,
                    CONSTRAINT UQ_REGISTRATION UNIQUE (competition_id, competitor_id),
                    CONSTRAINT FK_REGISTRATION_COMPETITION
                        FOREIGN KEY (competition_id) REFERENCES COMPETITION(id),
                    CONSTRAINT FK_REGISTRATION_COMPETITOR
                        FOREIGN KEY (competitor_id) REFERENCES COMPETITOR(id)
                )
                """
        );
        database.update("""
                CREATE TABLE IF NOT EXISTS COMPETITION_ROUND (
                    id BIGINT PRIMARY KEY,
                    competition_id BIGINT NOT NULL,
                    category_id BIGINT NOT NULL,
                    round_type VARCHAR(20) NOT NULL,
                    time_limit_ms INT NOT NULL,
                    num_advancing INT NOT NULL,
                    CONSTRAINT FK_ROUND_COMPETITION
                        FOREIGN KEY (competition_id) REFERENCES COMPETITION(id),
                    CONSTRAINT FK_ROUND_CATEGORY
                        FOREIGN KEY (category_id) REFERENCES CATEGORY(id)
                )
                """
        );
        database.update("""
                CREATE TABLE IF NOT EXISTS SOLVE (
                    id BIGINT PRIMARY KEY,
                    round_id BIGINT NOT NULL,
                    competitor_id BIGINT NOT NULL,
                    attempt_number INT NOT NULL,
                    time_ms INT NOT NULL,
                    penalty VARCHAR(20) NOT NULL,
                    CONSTRAINT UQ_SOLVE UNIQUE (round_id, competitor_id, attempt_number),
                    CONSTRAINT FK_SOLVE_ROUND
                        FOREIGN KEY (round_id) REFERENCES COMPETITION_ROUND(id),
                    CONSTRAINT FK_SOLVE_COMPETITOR
                        FOREIGN KEY (competitor_id) REFERENCES COMPETITOR(id)
                )
                """
        );
        database.update("""
                CREATE TABLE IF NOT EXISTS RESULT (
                    id BIGINT PRIMARY KEY,
                    round_id BIGINT NOT NULL,
                    competitor_id BIGINT NOT NULL,
                    average_time_ms INT,
                    best_time_ms INT,
                    final_rank INT,
                    CONSTRAINT UQ_RESULT UNIQUE (round_id, competitor_id),
                    CONSTRAINT FK_RESULT_ROUND
                        FOREIGN KEY (round_id) REFERENCES COMPETITION_ROUND(id),
                    CONSTRAINT FK_RESULT_COMPETITOR
                        FOREIGN KEY (competitor_id) REFERENCES COMPETITOR(id)
                )
                """
        );
        database.update("""
                CREATE TABLE IF NOT EXISTS APP_USER (
                    id BIGINT PRIMARY KEY,
                    username VARCHAR(100) NOT NULL UNIQUE,
                    password VARCHAR(100) NOT NULL,
                    role VARCHAR(20) NOT NULL,
                    competitor_id BIGINT,
                    CONSTRAINT FK_USER_COMPETITOR
                        FOREIGN KEY (competitor_id) REFERENCES COMPETITOR(id)
                )
                """
        );
    }

    /**
     * Vlozi ukazkova data, jen pokud je dana tabulka prazdna.
     */
    public void seedData() throws SQLException {
        seedOrganizers();
        seedCompetitors();
        seedCategories();
        seedCompetitions();
        seedRegistrations();
        seedRounds();
        seedSolves();
        seedResults();
        seedUsers();
    }

    private void seedOrganizers() throws SQLException {
        if (!isEmpty("ORGANIZER")) {
            return;
        }
        for (Organizer organizer : SeedData.organizers()) {
            database.update("""
                    INSERT INTO ORGANIZER (id, name, email, phone)
                    VALUES (?, ?, ?, ?)
                    """,
                    organizer.getId(), organizer.getName(),
                    organizer.getEmail(), organizer.getPhone()
            );
        }
    }

    private void seedCompetitors() throws SQLException {
        if (!isEmpty("COMPETITOR")) {
            return;
        }
        for (Competitor competitor : SeedData.competitors()) {
            database.update("""
                    INSERT INTO COMPETITOR
                        (id, wca_id, first_name, last_name, nationality, birth_date)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    competitor.getId(), competitor.getWcaId(),
                    competitor.getFirstName(), competitor.getLastName(),
                    competitor.getNationality(),
                    competitor.getBirthDate() != null
                            ? java.sql.Date.valueOf(competitor.getBirthDate())
                            : null
            );
        }
    }

    private void seedCategories() throws SQLException {
        if (!isEmpty("CATEGORY")) {
            return;
        }
        for (Category category : SeedData.categories()) {
            database.update("""
                    INSERT INTO CATEGORY (id, name, category_format)
                    VALUES (?, ?, ?)
                    """,
                    category.getId(), category.getName(), category.getFormat()
            );
        }
    }

    private void seedCompetitions() throws SQLException {
        if (!isEmpty("COMPETITION")) {
            return;
        }
        for (Competition competition : SeedData.competitions()) {
            database.update("""
                    INSERT INTO COMPETITION
                        (id, name, city, start_date, max_capacity, organizer_id)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    competition.getId(), competition.getName(),
                    competition.getCity(),
                    competition.getStartDate() != null
                            ? java.sql.Date.valueOf(competition.getStartDate())
                            : null,
                    competition.getMaxCapacity(),
                    competition.getOrganizer() != null
                            ? competition.getOrganizer().getId()
                            : null
            );
        }
    }

    private void seedRegistrations() throws SQLException {
        if (!isEmpty("REGISTRATION")) {
            return;
        }
        for (Registration registration : SeedData.registrations()) {
            database.update("""
                    INSERT INTO REGISTRATION
                        (id, competition_id, competitor_id, registration_datetime, status, paid)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    registration.getId(),
                    registration.getCompetition() != null
                            ? registration.getCompetition().getId()
                            : null,
                    registration.getCompetitor() != null
                            ? registration.getCompetitor().getId()
                            : null,
                    registration.getRegistrationDateTime() != null
                            ? java.sql.Timestamp.valueOf(registration.getRegistrationDateTime())
                            : null,
                    registration.getStatus() != null
                            ? registration.getStatus().name()
                            : RegistrationStatus.PENDING.name(),
                    registration.isPaid()
            );
        }
    }

    private void seedRounds() throws SQLException {
        if (!isEmpty("COMPETITION_ROUND")) {
            return;
        }
        for (Round round : SeedData.rounds()) {
            database.update("""
                    INSERT INTO COMPETITION_ROUND
                        (id, competition_id, category_id, round_type, time_limit_ms, num_advancing)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    round.getId(),
                    round.getCompetition() != null
                            ? round.getCompetition().getId()
                            : null,
                    round.getCategory() != null
                            ? round.getCategory().getId()
                            : null,
                    round.getRoundType() != null
                            ? round.getRoundType().name()
                            : RoundType.FIRST.name(),
                    round.getTimeLimitMs(),
                    round.getNumAdvancing()
            );
        }
    }

    private void seedSolves() throws SQLException {
        if (!isEmpty("SOLVE")) {
            return;
        }
        for (Solve solve : SeedData.solves()) {
            database.update("""
                    INSERT INTO SOLVE
                        (id, round_id, competitor_id, attempt_number, time_ms, penalty)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    solve.getId(),
                    solve.getRound() != null ? solve.getRound().getId() : null,
                    solve.getCompetitor() != null ? solve.getCompetitor().getId() : null,
                    solve.getAttemptNumber(),
                    solve.getTimeMs(),
                    solve.getPenalty() != null ? solve.getPenalty().name() : null
            );
        }
    }

    private void seedResults() throws SQLException {
        if (!isEmpty("RESULT")) {
            return;
        }
        for (Result result : SeedData.results()) {
            database.update("""
                    INSERT INTO RESULT
                        (id, round_id, competitor_id, average_time_ms, best_time_ms, final_rank)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    result.getId(),
                    result.getRound() != null ? result.getRound().getId() : null,
                    result.getCompetitor() != null ? result.getCompetitor().getId() : null,
                    result.getAverageTimeMs(),
                    result.getBestTimeMs(),
                    result.getRank()
            );
        }
    }

    private void seedUsers() throws SQLException {
        if (!isEmpty("APP_USER")) {
            return;
        }
        for (User user : SeedData.users()) {
            database.update("""
                    INSERT INTO APP_USER
                        (id, username, password, role, competitor_id)
                    VALUES (?, ?, ?, ?, ?)
                    """,
                    user.getId(), user.getUsername(), user.getPassword(),
                    user.getRole() != null ? user.getRole().name() : null,
                    user.getCompetitor() != null ? user.getCompetitor().getId() : null
            );
        }
    }

    private boolean isEmpty(String table) throws SQLException {
        return database.queryLong("SELECT COUNT(*) FROM " + table) == 0;
    }

    private void dropLegacyTables() throws SQLException {
        database.update("DROP TABLE IF EXISTS SHOPPING_CART CASCADE");
        database.update("DROP TABLE IF EXISTS ORDERS CASCADE");

        // Stara sablona mela APP_USER s customer_id misto competitor_id.
        if (!hasColumn("APP_USER", "COMPETITOR_ID")) {
            database.update("DROP TABLE IF EXISTS APP_USER CASCADE");
        }

        database.update("DROP TABLE IF EXISTS CUSTOMER CASCADE");
        database.update("DROP TABLE IF EXISTS ITEM CASCADE");
        database.update("DROP TABLE IF EXISTS ADDRESS CASCADE");
    }

    private boolean hasColumn(String table, String column) throws SQLException {
        return database.queryLong("""
                SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_NAME = ? AND COLUMN_NAME = ?
                """, table, column) > 0;
    }
}
