package com.example.vis_reservation.data.db;

import com.example.vis_reservation.config.AppConfig;
import org.h2.tools.Server;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Database {

    private static Database instance;
    private static Server server;

    private final boolean scoped;
    private final String jdbcUrl;
    private final String dbUser;
    private final String dbPassword;
    private Connection connection;

    private Database() {
        this(null, null, null);
    }

    private Database(String jdbcUrl, String dbUser, String dbPassword) {
        this.scoped = false;
        this.jdbcUrl = jdbcUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
    }

    private Database(Connection connection) {
        this.connection = connection;
        this.scoped = true;
        this.jdbcUrl = null;
        this.dbUser = null;
        this.dbPassword = null;
    }

    public static synchronized Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public static Database forUrl(String jdbcUrl, String dbUser, String dbPassword) {
        return new Database(jdbcUrl, dbUser, dbPassword);
    }

    public static Database fromConnection(Connection connection) {
        return new Database(connection);
    }

    public void init() throws SQLException {
        getConnection();
    }

    public Connection getConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return connection;
        }

        if (scoped) {
            throw new SQLException("Spojeni je uzavrene");
        }

        connection = createConnection();
        return connection;
    }

    public Connection createConnection() throws SQLException {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("H2 driver not found", e);
        }
        String url = jdbcUrl != null ? jdbcUrl : AppConfig.getDbUrl();
        String user = dbUser != null ? dbUser : AppConfig.getDbUser();
        String password = dbPassword != null ? dbPassword : AppConfig.getDbPassword();
        return DriverManager.getConnection(url, user, password);
    }

    public int update(String sql, Object... params) throws SQLException {
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            bindParameters(stmt, params);
            return stmt.executeUpdate();
        }
    }

    public long queryLong(String sql, Object... params) throws SQLException {
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            bindParameters(stmt, params);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
                return 0;
            }
        }
    }

    public List<Long> queryLongs(String sql, Object... params) throws SQLException {
        List<Long> result = new ArrayList<>();
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            bindParameters(stmt, params);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(rs.getLong(1));
                }
            }
        }
        return result;
    }

    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                // ignore
            }
            connection = null;
        }
    }

    private void bindParameters(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }

    public void startWebServer() {
        Path h2ServerProperties = Paths.get(System.getProperty("user.home"), ".h2.server.properties");
        String url = "0=Generic H2 (Embedded)|org.h2.Driver|"
                + AppConfig.getDbUrl().replace(":", "\\:") + "|";
        try {
            Files.writeString(h2ServerProperties, url,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
        stopWebServer();
        try {
            server = Server.createWebServer("-webPort", "8082");
            server.start();
            System.out.println("H2 web console: " + server.getURL());
            System.out.println("H2 web server started");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void stopWebServer() {
        if (server != null) {
            server.stop();
            server = null;
            System.out.println("H2 web server stopped");
        }
    }
}
