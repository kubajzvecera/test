package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.entity.CompetitorEntity;
import com.example.vis_reservation.data.identitymap.IdentityMap;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.mapper.CompetitorMapper;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CompetitorSqlDao implements ICompetitorDao {

    private static final String SELECT = """
            SELECT id, wca_id, first_name, last_name, nationality, birth_date
            FROM COMPETITOR
            """;

    private final Database database;
    private final IdentityMap identityMap;

    public CompetitorSqlDao() {
        this(Database.getInstance());
    }

    public CompetitorSqlDao(Database database) {
        this(database, null);
    }

    public CompetitorSqlDao(Database database, IdentityMap identityMap) {
        this.database = database;
        this.identityMap = identityMap;
    }

    @Override
    public void save(Competitor competitor) {
        CompetitorEntity entity = CompetitorMapper.toEntity(competitor);
        try {
            database.update("""
                    MERGE INTO COMPETITOR (id, wca_id, first_name, last_name, nationality, birth_date) KEY(id)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    entity.getId(), entity.getWcaId(), entity.getFirstName(),
                    entity.getLastName(), entity.getNationality(),
                    entity.getBirthDate() != null ? Date.valueOf(entity.getBirthDate()) : null
            );
            if (identityMap != null) {
                identityMap.put(Competitor.class, competitor.getId(), competitor);
            }
        } catch (SQLException e) {
            throw new RuntimeException("CompetitorSqlDao.save failed for " + competitor, e);
        }
    }

    @Override
    public Competitor findById(long id) {
        if (identityMap != null) {
            return identityMap.get(Competitor.class, id, () -> loadById(id));
        }
        return loadById(id);
    }

    private Competitor loadById(long id) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE id = ?")) {
            stmt.setLong(1, id);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("CompetitorSqlDao.findById failed for id=" + id, e);
        }
    }

    @Override
    public Competitor findByWcaId(String wcaId) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE wca_id = ?")) {
            stmt.setString(1, wcaId);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("CompetitorSqlDao.findByWcaId failed for " + wcaId, e);
        }
    }

    @Override
    public List<Competitor> findAll() {
        List<Competitor> competitors = new ArrayList<>();
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " ORDER BY id");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Competitor loaded = CompetitorMapper.toDomain(mapRow(rs));
                Competitor competitor = identityMap != null
                        ? identityMap.get(Competitor.class, loaded.getId(), () -> loaded)
                        : loaded;
                competitors.add(competitor);
            }
        } catch (SQLException e) {
            throw new RuntimeException("CompetitorSqlDao.findAll failed", e);
        }
        return competitors;
    }

    @Override
    public void deleteAll() {
        try {
            database.update("DELETE FROM COMPETITOR");
        } catch (SQLException e) {
            throw new RuntimeException("CompetitorSqlDao.deleteAll failed", e);
        }
    }

    private Competitor readOne(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            Competitor competitor = CompetitorMapper.toDomain(mapRow(rs));
            if (identityMap != null) {
                identityMap.put(Competitor.class, competitor.getId(), competitor);
            }
            return competitor;
        }
    }

    private CompetitorEntity mapRow(ResultSet rs) throws SQLException {
        Date birthDate = rs.getDate("birth_date");
        return new CompetitorEntity(
                rs.getLong("id"),
                rs.getString("wca_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("nationality"),
                birthDate != null ? birthDate.toLocalDate() : null
        );
    }
}
