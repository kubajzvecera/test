package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.entity.CategoryEntity;
import com.example.vis_reservation.data.entity.CompetitionEntity;
import com.example.vis_reservation.data.entity.OrganizerEntity;
import com.example.vis_reservation.data.entity.RoundEntity;
import com.example.vis_reservation.data.identitymap.IdentityMap;
import com.example.vis_reservation.domain.Category;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.mapper.RoundMapper;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoundSqlDao implements IRoundDao {

    private static final String SELECT = """
            SELECT r.id AS round_id, r.round_type, r.time_limit_ms, r.num_advancing,
                   c.id AS competition_id, c.name AS competition_name, c.city,
                   c.start_date, c.max_capacity,
                   o.id AS organizer_id, o.name AS organizer_name,
                   o.email AS organizer_email, o.phone AS organizer_phone,
                   cat.id AS category_id, cat.name AS category_name, cat.category_format
            FROM COMPETITION_ROUND r
            LEFT JOIN COMPETITION c ON c.id = r.competition_id
            LEFT JOIN ORGANIZER o ON o.id = c.organizer_id
            LEFT JOIN CATEGORY cat ON cat.id = r.category_id
            """;

    private final Database database;
    private final IdentityMap identityMap;

    public RoundSqlDao() {
        this(Database.getInstance());
    }

    public RoundSqlDao(Database database) {
        this(database, null);
    }

    public RoundSqlDao(Database database, IdentityMap identityMap) {
        this.database = database;
        this.identityMap = identityMap;
    }

    @Override
    public void save(Round round) {
        RoundEntity entity = RoundMapper.toEntity(round);
        try {
            database.update("""
                    MERGE INTO COMPETITION_ROUND
                        (id, competition_id, category_id, round_type, time_limit_ms, num_advancing) KEY(id)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    entity.getId(),
                    entity.getCompetition() != null ? entity.getCompetition().getId() : null,
                    entity.getCategory() != null ? entity.getCategory().getId() : null,
                    entity.getRoundType(),
                    entity.getTimeLimitMs(),
                    entity.getNumAdvancing()
            );
            if (identityMap != null) {
                identityMap.put(Round.class, round.getId(), round);
            }
        } catch (SQLException e) {
            throw new RuntimeException("RoundSqlDao.save failed for " + round, e);
        }
    }

    @Override
    public Round findById(long id) {
        if (identityMap != null) {
            return identityMap.get(Round.class, id, () -> loadById(id));
        }
        return loadById(id);
    }

    private Round loadById(long id) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE r.id = ?")) {
            stmt.setLong(1, id);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("RoundSqlDao.findById failed for id=" + id, e);
        }
    }

    @Override
    public List<Round> findByCompetitionId(long competitionId) {
        return query(SELECT + " WHERE r.competition_id = ? ORDER BY r.id", competitionId);
    }

    @Override
    public List<Round> findAll() {
        return query(SELECT + " ORDER BY r.id");
    }

    @Override
    public void deleteAll() {
        try {
            database.update("DELETE FROM COMPETITION_ROUND");
        } catch (SQLException e) {
            throw new RuntimeException("RoundSqlDao.deleteAll failed", e);
        }
    }

    private List<Round> query(String sql, Object... params) {
        List<Round> rounds = new ArrayList<>();
        try (PreparedStatement stmt = database.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rounds.add(canonicalize(RoundMapper.toDomain(mapRow(rs))));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("RoundSqlDao.query failed", e);
        }
        return rounds;
    }

    private Round readOne(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            return canonicalize(RoundMapper.toDomain(mapRow(rs)));
        }
    }

    private Round canonicalize(Round round) {
        if (identityMap == null || round == null) {
            return round;
        }
        Competition competition = round.getCompetition();
        if (competition != null) {
            Organizer organizer = competition.getOrganizer();
            if (organizer != null) {
                competition.setOrganizer(
                        identityMap.get(Organizer.class, organizer.getId(), () -> organizer));
            }
            round.setCompetition(
                    identityMap.get(Competition.class, competition.getId(), () -> competition));
        }
        Category category = round.getCategory();
        if (category != null) {
            round.setCategory(
                    identityMap.get(Category.class, category.getId(), () -> category));
        }
        return identityMap.get(Round.class, round.getId(), () -> round);
    }

    private RoundEntity mapRow(ResultSet rs) throws SQLException {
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

        CategoryEntity category = null;
        long categoryId = rs.getLong("category_id");
        if (!rs.wasNull()) {
            category = new CategoryEntity(
                    categoryId,
                    rs.getString("category_name"),
                    rs.getString("category_format")
            );
        }

        return new RoundEntity(
                rs.getLong("round_id"),
                competition,
                category,
                rs.getString("round_type"),
                rs.getInt("time_limit_ms"),
                rs.getInt("num_advancing")
        );
    }
}
