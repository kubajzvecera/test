package com.example.vis_reservation.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AppConfig {

    private static final Path CONFIG_PATH = Path.of("app.properties");
    private static final Properties PROPERTIES = load();

    private AppConfig() {
    }

    public static String getDbUrl() {
        return getRequired("db.url");
    }

    public static String getDbUser() {
        return getRequired("db.user");
    }

    public static String getDbPassword() {
        return getProperty("db.password", "");
    }

    /**
     * Typ uloziste: "sql" (H2) nebo "csv" (textove soubory).
     * Vychozi hodnota je "sql".
     */
    public static String getStorageType() {
        String value = getProperty("storage.type", "sql").trim().toLowerCase();
        if (!value.equals("sql") && !value.equals("csv")) {
            throw new IllegalStateException(
                    "Neplatna hodnota storage.type='" + value + "', ocekavam 'sql' nebo 'csv'.");
        }
        return value;
    }

    /**
     * Adresar pro CSV soubory. Vychozi hodnota je "data".
     */
    public static Path getCsvDir() {
        return Path.of(getProperty("csv.dir", "data"));
    }

    private static Properties load() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            throw new IllegalStateException(
                    "Konfigurace " + CONFIG_PATH + " nebyla nalezena v pracovnim adresari: "
                            + Path.of("").toAbsolutePath());
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG_PATH)) {
            properties.load(input);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Nepodarilo se nacist konfiguraci: " + CONFIG_PATH.toAbsolutePath(), e);
        }
    }

    private static String getRequired(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            throw new IllegalStateException("Chybi konfiguracni hodnota '" + key + "'");
        }
        return value;
    }

    private static String getProperty(String key, String defaultValue) {
        String value = PROPERTIES.getProperty(key);
        if (value != null) {
            return value;
        }
        return defaultValue;
    }
}
