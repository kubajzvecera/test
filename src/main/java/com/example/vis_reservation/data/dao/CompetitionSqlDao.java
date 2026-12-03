package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.entity.CompetitionEntity;
import com.example.vis_reservation.data.entity.OrganizerEntity;
import com.example.vis_reservation.data.identitymap.IdentityMap;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.mapper.CompetitionMapper;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CompetitionSqlDao implements ICompetitionDao {

    private static final String SELECT = """
            SELECT c.id AS competition_id, c.name AS competition_name, c.city,
                   c.start_date, c.max_capacity,
                   o.id AS organizer_id, o.name AS organizer_name,
                   o.email AS organizer_email, o.phone AS organizer_phone
            FROM COMPETITION c
            LEFT JOIN ORGANIZER o ON o.id = c.organizer_id
            """;

    private final Database database;
    private final IdentityMap identityMap;

    public CompetitionSqlDao() {
        this(Database.getInstance());
    }

    public CompetitionSqlDao(Database database) {
        this(database, null);
    }

    public CompetitionSqlDao(Database database, IdentityMap identityMap) {
        this.database = database;
        this.identityMap = identityMap;
    }

    @Override
    public void save(Competition competition) {
        CompetitionEntity entity = CompetitionMapper.toEntity(competition);
        try {
            database.update("""
                    MERGE INTO COMPETITION (id, name, city, start_date, max_capacity, organizer_id) KEY(id)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    entity.getId(), entity.getName(), entity.getCity(),
                    entity.getStartDate() != null ? Date.valueOf(entity.getStartDate()) : null,
                    entity.getMaxCapacity(),
                    entity.getOrganizer() != null ? entity.getOrganizer().getId() : null
            );
            if (identityMap != null) {
                identityMap.put(Competition.class, competition.getId(), competition);
            }
        } catch (SQLException e) {
            throw new RuntimeException("CompetitionSqlDao.save failed for " + competition, e);
        }
    }

    @Override
    public Competition findById(long id) {
        if (identityMap != null) {
            return identityMap.get(Competition.class, id, () -> loadById(id));
        }
        return loadById(id);
    }

    private Competition loadById(long id) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE c.id = ?")) {
            stmt.setLong(1, id);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("CompetitionSqlDao.findById failed for id=" + id, e);
        }
    }

    @Override
    public List<Competition> findAll() {
        List<Competition> competitions = new ArrayList<>();
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " ORDER BY c.id");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                competitions.add(canonicalize(CompetitionMapper.toDomain(mapRow(rs))));
            }
        } catch (SQLException e) {
            throw new RuntimeException("CompetitionSqlDao.findAll failed", e);
        }
        return competitions;
    }

    @Override
    public void deleteAll() {
        try {
            database.update("DELETE FROM COMPETITION");
        } catch (SQLException e) {
            throw new RuntimeException("CompetitionSqlDao.deleteAll failed", e);
        }
    }

    private Competition readOne(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            return canonicalize(CompetitionMapper.toDomain(mapRow(rs)));
        }
    }

    private Competition canonicalize(Competition competition) {
        if (identityMap == null || competition == null) {
            return competition;
        }
        Organizer organizer = competition.getOrganizer();
        if (organizer != null) {
            competition.setOrganizer(
                    identityMap.get(Organizer.class, organizer.getId(), () -> organizer));
        }
        return identityMap.get(Competition.class, competition.getId(), () -> competition);
    }

    private CompetitionEntity mapRow(ResultSet rs) throws SQLException {
        Date startDate = rs.getDate("start_date");

        long organizerId = rs.getLong("organizer_id");
        OrganizerEntity organizer = null;
        if (!rs.wasNull()) {
            organizer = new OrganizerEntity(
                    organizerId,
                    rs.getString("organizer_name"),
                    rs.getString("organizer_email"),
                    rs.getString("organizer_phone")
            );
        }

        return new CompetitionEntity(
                rs.getLong("competition_id"),
                rs.getString("competition_name"),
                rs.getString("city"),
                startDate != null ? startDate.toLocalDate() : null,
                rs.getInt("max_capacity"),
                organizer
        );
    }
}
