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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Ukázková data společná pro SQL i CSV úložiště. ID jsou pevná, aby se
 * obě úložiště dala snadno porovnat a testovat.
 */
public final class SeedData {

    private static final List<Organizer> ORGANIZERS = List.of(
            new Organizer(1, "Czech Speedcubing Association",
                    "info@speedcubing.cz", "+420 777 100 200"),
            new Organizer(2, "Brno Cubing Club",
                    "klub@brnocubing.cz", "+420 605 300 400")
    );

    private static final List<Competitor> COMPETITORS = List.of(
            new Competitor(1, "2019NOVA01", "Jan", "Novák",
                    "CZ", LocalDate.of(2001, 5, 12)),
            new Competitor(2, "2018SVOB02", "Petra", "Svobodová",
                    "CZ", LocalDate.of(2003, 8, 21)),
            new Competitor(3, null, "Tomáš", "Dvořák",
                    "CZ", LocalDate.of(2010, 11, 3)),
            new Competitor(4, "2020KUCE04", "Lucie", "Kučerová",
                    "SK", LocalDate.of(2005, 2, 17))
    );

    private static final List<Category> CATEGORIES = List.of(
            new Category(1, "3x3x3", "avg5"),
            new Category(2, "2x2x2", "avg5"),
            new Category(3, "4x4x4", "avg5"),
            new Category(4, "3x3x3 One-Handed", "avg5"),
            new Category(5, "3x3x3 Blindfolded", "mo3")
    );

    private static final List<Competition> COMPETITIONS = List.of(
            new Competition(1, "Praha Open 2026", "Praha",
                    LocalDate.of(2026, 3, 14), 40, organizer(1)),
            new Competition(2, "Brno Cube Day 2026", "Brno",
                    LocalDate.of(2026, 4, 18), 30, organizer(2)),
            new Competition(3, "Ostrava Winter 2026", "Ostrava",
                    LocalDate.of(2026, 12, 5), 20, organizer(1))
    );

    private static final List<Registration> REGISTRATIONS = List.of(
            registration(1, 1, 1, 2026, 1, 10, 9, 30, RegistrationStatus.CONFIRMED, true),
            registration(2, 1, 2, 2026, 1, 11, 14, 15, RegistrationStatus.CONFIRMED, true),
            registration(3, 1, 3, 2026, 1, 12, 18, 40, RegistrationStatus.PENDING, false),
            registration(4, 2, 1, 2026, 2, 1, 10, 0, RegistrationStatus.CONFIRMED, true),
            registration(5, 2, 4, 2026, 2, 3, 16, 20, RegistrationStatus.PENDING, false),
            registration(6, 3, 2, 2026, 10, 1, 8, 45, RegistrationStatus.CONFIRMED, true)
    );

    private static final List<Round> ROUNDS = List.of(
            round(1, 1, 1, RoundType.FIRST, 600_000, 8),
            round(2, 1, 1, RoundType.FINAL, 600_000, 0),
            round(3, 1, 2, RoundType.FIRST, 120_000, 4),
            round(4, 2, 2, RoundType.FIRST, 120_000, 4),
            round(5, 3, 3, RoundType.FIRST, 300_000, 0)
    );

    private static final List<Solve> SOLVES = List.of(
            solve(1, 1, 1, 1, 12_340, Penalty.NONE),
            solve(2, 1, 1, 2, 11_890, Penalty.NONE),
            solve(3, 1, 1, 3, 13_010, Penalty.NONE),
            solve(4, 1, 1, 4, 12_550, Penalty.NONE),
            solve(5, 1, 1, 5, 12_010, Penalty.NONE),

            solve(6, 1, 2, 1, 14_500, Penalty.NONE),
            solve(7, 1, 2, 2, 15_200, Penalty.NONE),
            solve(8, 1, 2, 3, 13_900, Penalty.NONE),
            solve(9, 1, 2, 4, 14_800, Penalty.NONE),
            solve(10, 1, 2, 5, 14_100, Penalty.NONE),

            solve(11, 1, 3, 1, 17_000, Penalty.NONE),
            solve(12, 1, 3, 2, 16_500, Penalty.NONE),
            solve(13, 1, 3, 3, 17_200, Penalty.NONE),
            solve(14, 1, 3, 4, 16_900, Penalty.NONE),
            solve(15, 1, 3, 5, 0, Penalty.DNF),

            solve(16, 2, 1, 1, 11_500, Penalty.NONE),
            solve(17, 2, 1, 2, 11_900, Penalty.NONE),
            solve(18, 2, 1, 3, 11_700, Penalty.NONE),
            solve(19, 2, 1, 4, 11_600, Penalty.NONE),
            solve(20, 2, 1, 5, 12_000, Penalty.NONE),

            solve(21, 2, 2, 1, 14_000, Penalty.NONE),
            solve(22, 2, 2, 2, 13_800, Penalty.NONE),
            solve(23, 2, 2, 3, 14_500, Penalty.NONE),
            solve(24, 2, 2, 4, 13_900, Penalty.NONE),
            solve(25, 2, 2, 5, 14_200, Penalty.NONE),

            solve(26, 3, 1, 1, 4_500, Penalty.NONE),
            solve(27, 3, 1, 2, 4_300, Penalty.NONE),
            solve(28, 3, 1, 3, 4_700, Penalty.NONE),
            solve(29, 3, 1, 4, 4_400, Penalty.NONE),
            solve(30, 3, 1, 5, 4_600, Penalty.NONE),

            solve(31, 3, 2, 1, 5_200, Penalty.NONE),
            solve(32, 3, 2, 2, 5_100, Penalty.NONE),
            solve(33, 3, 2, 3, 5_400, Penalty.NONE),
            solve(34, 3, 2, 4, 5_300, Penalty.NONE),
            solve(35, 3, 2, 5, 0, Penalty.DNF),

            solve(36, 3, 3, 1, 6_100, Penalty.NONE),
            solve(37, 3, 3, 2, 6_000, Penalty.NONE),
            solve(38, 3, 3, 3, 6_200, Penalty.NONE),
            solve(39, 3, 3, 4, 6_050, Penalty.NONE),
            solve(40, 3, 3, 5, 6_150, Penalty.NONE)
    );

    private static final List<Result> RESULTS = List.of(
            new Result(1, round(1), competitor(1), 12_300, 11_890, 1),
            new Result(2, round(1), competitor(2), 14_467, 13_900, 2),
            new Result(3, round(1), competitor(3), 17_033, 16_500, 3),
            new Result(4, round(2), competitor(1), 11_733, 11_500, 1),
            new Result(5, round(2), competitor(2), 14_033, 13_800, 2),
            new Result(6, round(3), competitor(1), 4_500, 4_300, 1),
            new Result(7, round(3), competitor(2), 5_300, 5_100, 2),
            new Result(8, round(3), competitor(3), 6_100, 6_000, 3)
    );

    private static final List<User> USERS = List.of(
            new User(1, "admin", "admin", Role.ADMIN, null),
            new User(2, "jan", "jan", Role.COMPETITOR, competitor(1)),
            new User(3, "petra", "petra", Role.COMPETITOR, competitor(2)),
            new User(4, "tomas", "tomas", Role.COMPETITOR, competitor(3))
    );

    private SeedData() {
    }

    public static List<Organizer> organizers() {
        return ORGANIZERS;
    }

    public static List<Competitor> competitors() {
        return COMPETITORS;
    }

    public static List<Category> categories() {
        return CATEGORIES;
    }

    public static List<Competition> competitions() {
        return COMPETITIONS;
    }

    public static List<Registration> registrations() {
        return REGISTRATIONS;
    }

    public static List<Round> rounds() {
        return ROUNDS;
    }

    public static List<Solve> solves() {
        return SOLVES;
    }

    public static List<Result> results() {
        return RESULTS;
    }

    public static List<User> users() {
        return USERS;
    }

    private static Organizer organizer(long id) {
        return ORGANIZERS.stream()
                .filter(organizer -> organizer.getId() == id)
                .findFirst()
                .orElseThrow();
    }

    private static Competitor competitor(long id) {
        return COMPETITORS.stream()
                .filter(competitor -> competitor.getId() == id)
                .findFirst()
                .orElseThrow();
    }

    private static Competition competition(long id) {
        return COMPETITIONS.stream()
                .filter(competition -> competition.getId() == id)
                .findFirst()
                .orElseThrow();
    }

    private static Category category(long id) {
        return CATEGORIES.stream()
                .filter(category -> category.getId() == id)
                .findFirst()
                .orElseThrow();
    }

    private static Round round(long id) {
        return ROUNDS.stream()
                .filter(round -> round.getId() == id)
                .findFirst()
                .orElseThrow();
    }

    private static Registration registration(long id, long competitionId, long competitorId,
                                             int year, int month, int day, int hour, int minute,
                                             RegistrationStatus status, boolean paid) {
        return new Registration(id, competition(competitionId), competitor(competitorId),
                LocalDateTime.of(year, month, day, hour, minute), status, paid);
    }

    private static Round round(long id, long competitionId, long categoryId,
                               RoundType type, int timeLimitMs, int numAdvancing) {
        return new Round(id, competition(competitionId), category(categoryId),
                type, timeLimitMs, numAdvancing);
    }

    private static Solve solve(long id, long roundId, long competitorId,
                               int attempt, int timeMs, Penalty penalty) {
        return new Solve(id, round(roundId), competitor(competitorId),
                attempt, timeMs, penalty);
    }
}
