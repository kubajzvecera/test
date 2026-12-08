package com.example.vis_reservation.data.csv;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Přístup k sadě CSV souborů v jednom adresáři.
 *
 * <p>V přímém režimu se každá změna zapíše hned. V bufferovaném režimu
 * (Unit of Work) se změny drží v paměti a zapíší se až při {@link #commit()};
 * {@link #rollback()} buffer zahodí.</p>
 */
public final class CsvStore {

    private final Path directory;
    private final boolean buffered;
    private final Map<String, CsvTable> tables = new HashMap<>();
    private final Set<String> dirty = new LinkedHashSet<>();

    public CsvStore(Path directory, boolean buffered) {
        this.directory = directory.toAbsolutePath().normalize();
        this.buffered = buffered;
        try {
            Files.createDirectories(this.directory);
        } catch (IOException e) {
            throw new RuntimeException("Nepodařilo se vytvořit adresář CSV úložiště: "
                    + this.directory, e);
        }
    }

    public Path getDirectory() {
        return directory;
    }

    public boolean isBuffered() {
        return buffered;
    }

    public synchronized CsvTable table(String name) {
        CsvTable table = tables.get(name);
        if (table == null) {
            table = load(name);
            tables.put(name, table);
        }
        return table;
    }

    /**
     * Vytvoří soubor s hlavičkou, pokud ještě neexistuje.
     */
    public synchronized void ensureTable(String name) {
        Path file = file(name);
        if (Files.exists(file)) {
            table(name);
            return;
        }
        CsvTable table = table(name);
        try {
            table.write(file);
        } catch (IOException e) {
            throw new RuntimeException("Nepodařilo se vytvořit CSV soubor " + file, e);
        }
    }

    /**
     * Označí tabulku jako změněnou. V přímém režimu ji hned zapíše.
     */
    public synchronized void save(String name) {
        if (buffered) {
            dirty.add(name);
        } else {
            flush(name);
        }
    }

    public synchronized void commit() {
        for (String name : dirty) {
            flush(name);
        }
        dirty.clear();
    }

    /**
     * Zahodí rozpracované změny. Již zapsané soubory se nemění.
     */
    public synchronized void rollback() {
        tables.clear();
        dirty.clear();
    }

    public synchronized void clearCache() {
        tables.clear();
    }

    public synchronized void close() {
        if (buffered) {
            rollback();
        }
    }

    public synchronized void flushAll() {
        for (String name : tables.keySet()) {
            flush(name);
        }
        dirty.clear();
    }

    private CsvTable load(String name) {
        Path file = file(name);
        if (!Files.exists(file)) {
            return CsvTable.empty(CsvSchema.headerFor(name));
        }
        try {
            return CsvTable.read(file, CsvSchema.headerFor(name));
        } catch (IOException e) {
            throw new RuntimeException("Nepodařilo se načíst CSV soubor " + file, e);
        }
    }

    private void flush(String name) {
        CsvTable table = tables.get(name);
        if (table == null) {
            return;
        }
        Path file = file(name);
        try {
            table.write(file);
        } catch (IOException e) {
            throw new RuntimeException("Nepodařilo se zapsat CSV soubor " + file, e);
        }
    }

    private Path file(String name) {
        return directory.resolve(name + ".csv");
    }
}
