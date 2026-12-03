package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.entity.CompetitionEntity;
import com.example.vis_reservation.data.entity.CompetitorEntity;
import com.example.vis_reservation.data.entity.OrganizerEntity;
import com.example.vis_reservation.data.entity.RegistrationEntity;
import com.example.vis_reservation.data.identitymap.IdentityMap;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.Registration;
import com.example.vis_reservation.domain.mapper.RegistrationMapper;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class RegistrationSqlDao implements IRegistrationDao {

    private static final String SELECT = """
            SELECT r.id AS registration_id, r.registration_datetime, r.status, r.paid,
                   c.id AS competition_id, c.name AS competition_name, c.city,
                   c.start_date, c.max_capacity,
                   o.id AS organizer_id, o.name AS organizer_name,
                   o.email AS organizer_email, o.phone AS organizer_phone,
                   p.id AS competitor_id, p.wca_id, p.first_name, p.last_name,
                   p.nationality, p.birth_date
            FROM REGISTRATION r
            LEFT JOIN COMPETITION c ON c.id = r.competition_id
            LEFT JOIN ORGANIZER o ON o.id = c.organizer_id
            LEFT JOIN COMPETITOR p ON p.id = r.competitor_id
            """;

    private final Database database;
    private final IdentityMap identityMap;

    public RegistrationSqlDao() {
        this(Database.getInstance());
    }

    public RegistrationSqlDao(Database database) {
        this(database, null);
    }

    public RegistrationSqlDao(Database database, IdentityMap identityMap) {
        this.database = database;
        this.identityMap = identityMap;
    }

    @Override
    public void save(Registration registration) {
        RegistrationEntity entity = RegistrationMapper.toEntity(registration);
        try {
            database.update("""
                    MERGE INTO REGISTRATION
                        (id, competition_id, competitor_id, registration_datetime, status, paid) KEY(id)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    entity.getId(),
                    entity.getCompetition() != null ? entity.getCompetition().getId() : null,
                    entity.getCompetitor() != null ? entity.getCompetitor().getId() : null,
                    entity.getRegistrationDateTime() != null
                            ? Timestamp.valueOf(entity.getRegistrationDateTime()) : null,
                    entity.getStatus(),
                    entity.isPaid()
            );
            if (identityMap != null) {
                identityMap.put(Registration.class, registration.getId(), registration);
            }
        } catch (SQLException e) {
            throw new RuntimeException("RegistrationSqlDao.save failed for " + registration, e);
        }
    }

    @Override
    public Registration findById(long id) {
        if (identityMap != null) {
            return identityMap.get(Registration.class, id, () -> loadById(id));
        }
        return loadById(id);
    }

    private Registration loadById(long id) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE r.id = ?")) {
            stmt.setLong(1, id);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("RegistrationSqlDao.findById failed for id=" + id, e);
        }
    }

    @Override
    public Registration findByCompetitionAndCompetitor(long competitionId, long competitorId) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE r.competition_id = ? AND r.competitor_id = ?")) {
            stmt.setLong(1, competitionId);
            stmt.setLong(2, competitorId);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("RegistrationSqlDao.findByCompetitionAndCompetitor failed", e);
        }
    }

    @Override
    public List<Registration> findByCompetitionId(long competitionId) {
        return query(SELECT + " WHERE r.competition_id = ? ORDER BY r.id", competitionId);
    }

    @Override
    public List<Registration> findByCompetitorId(long competitorId) {
        return query(SELECT + " WHERE r.competitor_id = ? ORDER BY r.id", competitorId);
    }

    @Override
    public List<Registration> findAll() {
        return query(SELECT + " ORDER BY r.id");
    }

    @Override
    public void deleteAll() {
        try {
            database.update("DELETE FROM REGISTRATION");
        } catch (SQLException e) {
            throw new RuntimeException("RegistrationSqlDao.deleteAll failed", e);
        }
    }

    private List<Registration> query(String sql, Object... params) {
        List<Registration> registrations = new ArrayList<>();
        try (PreparedStatement stmt = database.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    registrations.add(canonicalize(RegistrationMapper.toDomain(mapRow(rs))));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("RegistrationSqlDao.query failed", e);
        }
        return registrations;
    }

    private Registration readOne(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            return canonicalize(RegistrationMapper.toDomain(mapRow(rs)));
        }
    }

    private Registration canonicalize(Registration registration) {
        if (identityMap == null || registration == null) {
            return registration;
        }
        Competition competition = registration.getCompetition();
        if (competition != null) {
            Organizer organizer = competition.getOrganizer();
            if (organizer != null) {
                competition.setOrganizer(
                        identityMap.get(Organizer.class, organizer.getId(), () -> organizer));
            }
            registration.setCompetition(
                    identityMap.get(Competition.class, competition.getId(), () -> competition));
        }
        Competitor competitor = registration.getCompetitor();
        if (competitor != null) {
            registration.setCompetitor(
                    identityMap.get(Competitor.class, competitor.getId(), () -> competitor));
        }
        return identityMap.get(Registration.class, registration.getId(), () -> registration);
    }

    private RegistrationEntity mapRow(ResultSet rs) throws SQLException {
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

        CompetitionEntity competition = null;
        long competitionId = rs.getLong("competition_id");
        if (!rs.wasNull()) {
            competition = new CompetitionEntity(
                    competitionId,
                    rs.getString("competition_name"),
                    rs.getString("city"),
                    startDate != null ? startDate.toLocalDate() : null,
                    rs.getInt("max_capacity"),
                    organizer
            );
        }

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

        Timestamp registrationDateTime = rs.getTimestamp("registration_datetime");
        return new RegistrationEntity(
                rs.getLong("registration_id"),
                competition,
                competitor,
                registrationDateTime != null ? registrationDateTime.toLocalDateTime() : null,
                rs.getString("status"),
                rs.getBoolean("paid")
        );
    }
}
