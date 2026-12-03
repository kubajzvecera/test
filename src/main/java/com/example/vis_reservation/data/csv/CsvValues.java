package com.example.vis_reservation.data.csv;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Převody hodnot z CSV řádku. Prázdný řetězec znamená NULL.
 */
public final class CsvValues {

    private CsvValues() {
    }

    public static String text(Map<String, String> row, String column) {
        String value = row.get(column);
        return value == null || value.isEmpty() ? null : value;
    }

    public static long longValue(Map<String, String> row, String column) {
        return Long.parseLong(row.get(column));
    }

    public static int intValue(Map<String, String> row, String column) {
        return Integer.parseInt(row.get(column));
    }

    public static Integer integerOrNull(Map<String, String> row, String column) {
        String value = text(row, column);
        return value == null ? null : Integer.valueOf(value);
    }

    public static boolean booleanValue(Map<String, String> row, String column) {
        String value = text(row, column);
        return value != null && Boolean.parseBoolean(value);
    }

    public static LocalDate dateOrNull(Map<String, String> row, String column) {
        String value = text(row, column);
        return value == null ? null : LocalDate.parse(value);
    }

    public static LocalDateTime dateTimeOrNull(Map<String, String> row, String column) {
        String value = text(row, column);
        return value == null ? null : LocalDateTime.parse(value);
    }

    public static Long longOrNull(Map<String, String> row, String column) {
        String value = text(row, column);
        return value == null ? null : Long.valueOf(value);
    }
}
