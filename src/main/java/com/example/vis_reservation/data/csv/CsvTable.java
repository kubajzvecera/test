package com.example.vis_reservation.data.csv;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Jedna CSV tabulka v paměti. Řádky jsou mapy sloupec -> hodnota.
 */
public final class CsvTable {

    private final List<String> header;
    private final List<Map<String, String>> rows;

    private CsvTable(List<String> header, List<Map<String, String>> rows) {
        this.header = List.copyOf(header);
        this.rows = rows;
    }

    public static CsvTable empty(List<String> header) {
        return new CsvTable(header, new ArrayList<>());
    }

    public static CsvTable read(Path file, List<String> expectedHeader) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty() || lines.get(0).isBlank()) {
            return empty(expectedHeader);
        }

        List<String> header = CsvUtil.parseLine(lines.get(0));
        if (!header.containsAll(expectedHeader)) {
            throw new IOException("CSV soubor " + file
                    + " nemá očekávanou hlavičku " + expectedHeader
                    + ", nalezeno " + header);
        }

        List<Map<String, String>> rows = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            List<String> cells = CsvUtil.parseLine(line);
            Map<String, String> row = new LinkedHashMap<>();
            for (int column = 0; column < header.size(); column++) {
                row.put(header.get(column),
                        column < cells.size() ? cells.get(column) : "");
            }
            rows.add(row);
        }
        return new CsvTable(header, rows);
    }

    public List<String> getHeader() {
        return header;
    }

    public List<Map<String, String>> rows() {
        return rows;
    }

    public Map<String, String> findById(long id) {
        String key = String.valueOf(id);
        for (Map<String, String> row : rows) {
            if (key.equals(row.get("id"))) {
                return row;
            }
        }
        return null;
    }

    public void upsert(Map<String, String> row) {
        String id = row.get("id");
        for (int i = 0; i < rows.size(); i++) {
            if (id != null && id.equals(rows.get(i).get("id"))) {
                rows.set(i, row);
                return;
            }
        }
        rows.add(row);
    }

    public void delete(long id) {
        String key = String.valueOf(id);
        rows.removeIf(row -> key.equals(row.get("id")));
    }

    public void deleteAll() {
        rows.clear();
    }

    public void write(Path file) throws IOException {
        Files.createDirectories(file.getParent());
        List<String> lines = new ArrayList<>();
        lines.add(CsvUtil.formatLine(header));
        for (Map<String, String> row : rows) {
            List<String> values = new ArrayList<>(header.size());
            for (String column : header) {
                values.add(row.get(column));
            }
            lines.add(CsvUtil.formatLine(values));
        }

        Path temporary = Files.createTempFile(file.getParent(), file.getFileName().toString(), ".tmp");
        try {
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
