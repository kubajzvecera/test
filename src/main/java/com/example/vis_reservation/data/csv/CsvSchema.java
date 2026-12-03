package com.example.vis_reservation.data.csv;

import java.util.List;

/**
 * Názvy CSV souborů a jejich hlavičky. Drží se na jednom místě, aby se
 * DAO a inicializace úložiště nerozešly.
 */
public final class CsvSchema {

    public static final String ORGANIZER = "organizer";
    public static final String COMPETITOR = "competitor";
    public static final String CATEGORY = "category";
    public static final String COMPETITION = "competition";
    public static final String REGISTRATION = "registration";
    public static final String ROUND = "round";
    public static final String SOLVE = "solve";
    public static final String RESULT = "result";
    public static final String USER = "user";

    public static final List<String> ORGANIZER_HEADER = List.of(
            "id", "name", "email", "phone");
    public static final List<String> COMPETITOR_HEADER = List.of(
            "id", "wca_id", "first_name", "last_name", "nationality", "birth_date");
    public static final List<String> CATEGORY_HEADER = List.of(
            "id", "name", "format");
    public static final List<String> COMPETITION_HEADER = List.of(
            "id", "name", "city", "start_date", "max_capacity", "organizer_id");
    public static final List<String> REGISTRATION_HEADER = List.of(
            "id", "competition_id", "competitor_id", "registration_datetime", "status", "paid");
    public static final List<String> ROUND_HEADER = List.of(
            "id", "competition_id", "category_id", "round_type", "time_limit_ms", "num_advancing");
    public static final List<String> SOLVE_HEADER = List.of(
            "id", "round_id", "competitor_id", "attempt_number", "time_ms", "penalty");
    public static final List<String> RESULT_HEADER = List.of(
            "id", "round_id", "competitor_id", "average_time_ms", "best_time_ms", "rank");
    public static final List<String> USER_HEADER = List.of(
            "id", "username", "password", "role", "competitor_id");

    private CsvSchema() {
    }

    public static List<String> headerFor(String tableName) {
        return switch (tableName) {
            case ORGANIZER -> ORGANIZER_HEADER;
            case COMPETITOR -> COMPETITOR_HEADER;
            case CATEGORY -> CATEGORY_HEADER;
            case COMPETITION -> COMPETITION_HEADER;
            case REGISTRATION -> REGISTRATION_HEADER;
            case ROUND -> ROUND_HEADER;
            case SOLVE -> SOLVE_HEADER;
            case RESULT -> RESULT_HEADER;
            case USER -> USER_HEADER;
            default -> throw new IllegalArgumentException("Neznámá CSV tabulka: " + tableName);
        };
    }
}
