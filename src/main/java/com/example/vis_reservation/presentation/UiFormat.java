package com.example.vis_reservation.presentation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

public final class UiFormat {

    private UiFormat() {
    }

    public static String date(LocalDate date) {
        return date == null ? "-" : date.toString();
    }

    public static String dateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "-";
        }
        return dateTime.toLocalDate() + " " + dateTime.toLocalTime().withNano(0);
    }

    public static String seconds(Integer milliseconds) {
        if (milliseconds == null) {
            return "DNF";
        }
        return String.format(Locale.ROOT, "%.2f s", milliseconds / 1000.0);
    }

    public static int parseSecondsToMillis(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Čas je povinný.");
        }
        try {
            double seconds = Double.parseDouble(text.trim().replace(',', '.'));
            if (seconds <= 0) {
                throw new IllegalArgumentException("Čas musí být kladný.");
            }
            return (int) Math.round(seconds * 1000);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Čas musí být číslo v sekundách, např. 12.34.");
        }
    }
}
