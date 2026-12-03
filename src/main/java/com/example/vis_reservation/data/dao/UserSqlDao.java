package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.entity.CompetitorEntity;
import com.example.vis_reservation.data.entity.UserEntity;
import com.example.vis_reservation.data.identitymap.IdentityMap;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.User;
import com.example.vis_reservation.domain.mapper.UserMapper;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserSqlDao implements IUserDao {

    private static final String SELECT = """
            SELECT u.id, u.username, u.password, u.role,
                   p.id AS competitor_id, p.wca_id, p.first_name, p.last_name,
                   p.nationality, p.birth_date
            FROM APP_USER u
            LEFT JOIN COMPETITOR p ON p.id = u.competitor_id
            """;

    private final Database database;
    private final IdentityMap identityMap;

    public UserSqlDao() {
        this(Database.getInstance());
    }

    public UserSqlDao(Database database) {
        this(database, null);
    }

    public UserSqlDao(Database database, IdentityMap identityMap) {
        this.database = database;
        this.identityMap = identityMap;
    }

    @Override
    public void save(User user) {
        UserEntity entity = UserMapper.toEntity(user);
        try {
            database.update("""
                    MERGE INTO APP_USER (id, username, password, role, competitor_id) KEY(id)
                    VALUES (?, ?, ?, ?, ?)
                    """,
                    entity.getId(),
                    entity.getUsername(),
                    entity.getPassword(),
                    entity.getRole(),
                    entity.getCompetitor() != null ? entity.getCompetitor().getId() : null
            );
        } catch (SQLException e) {
            throw new RuntimeException("UserSqlDao.save failed for " + user, e);
        }
    }

    @Override
    public User findById(long id) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE u.id = ?")) {
            stmt.setLong(1, id);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("UserSqlDao.findById failed for id=" + id, e);
        }
    }

    @Override
    public User findByUsername(String username) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE LOWER(u.username) = LOWER(?)")) {
            stmt.setString(1, username);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("UserSqlDao.findByUsername failed for " + username, e);
        }
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " ORDER BY u.id");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                users.add(canonicalize(UserMapper.toDomain(mapRow(rs))));
            }
        } catch (SQLException e) {
            throw new RuntimeException("UserSqlDao.findAll failed", e);
        }
        return users;
    }

    @Override
    public void deleteAll() {
        try {
            database.update("DELETE FROM APP_USER");
        } catch (SQLException e) {
            throw new RuntimeException("UserSqlDao.deleteAll failed", e);
        }
    }

    private User readOne(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            return canonicalize(UserMapper.toDomain(mapRow(rs)));
        }
    }

    private User canonicalize(User user) {
        if (identityMap == null || user == null || user.getCompetitor() == null) {
            return user;
        }
        Competitor competitor = user.getCompetitor();
        user.setCompetitor(identityMap.get(Competitor.class, competitor.getId(), () -> competitor));
        return user;
    }

    private UserEntity mapRow(ResultSet rs) throws SQLException {
        Date birthDate = rs.getDate("birth_date");
        long competitorId = rs.getLong("competitor_id");
        CompetitorEntity competitor = null;
        if (!rs.wasNull()) {
            competitor = new CompetitorEntity(
                    competitorId,
                    rs.getString("wca_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("nationality"),
                    birthDate != null ? birthDate.toLocalDate() : null
            );
        }

        return new UserEntity(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("role"),
                competitor
        );
    }
}
