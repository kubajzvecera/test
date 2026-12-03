package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.entity.CategoryEntity;
import com.example.vis_reservation.data.entity.CompetitionEntity;
import com.example.vis_reservation.data.entity.CompetitorEntity;
import com.example.vis_reservation.data.entity.OrganizerEntity;
import com.example.vis_reservation.data.entity.RoundEntity;
import com.example.vis_reservation.data.entity.SolveEntity;
import com.example.vis_reservation.data.identitymap.IdentityMap;
import com.example.vis_reservation.domain.Category;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.Solve;
import com.example.vis_reservation.domain.mapper.SolveMapper;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SolveSqlDao implements ISolveDao {

    private static final String SELECT = """
            SELECT s.id AS solve_id, s.attempt_number, s.time_ms, s.penalty,
                   r.id AS round_id, r.round_type, r.time_limit_ms, r.num_advancing,
                   c.id AS competition_id, c.name AS competition_name, c.city,
                   c.start_date, c.max_capacity,
                   o.id AS organizer_id, o.name AS organizer_name,
                   o.email AS organizer_email, o.phone AS organizer_phone,
                   cat.id AS category_id, cat.name AS category_name, cat.category_format,
                   p.id AS competitor_id, p.wca_id, p.first_name, p.last_name,
                   p.nationality, p.birth_date
            FROM SOLVE s
            LEFT JOIN COMPETITION_ROUND r ON r.id = s.round_id
            LEFT JOIN COMPETITION c ON c.id = r.competition_id
            LEFT JOIN ORGANIZER o ON o.id = c.organizer_id
            LEFT JOIN CATEGORY cat ON cat.id = r.category_id
            LEFT JOIN COMPETITOR p ON p.id = s.competitor_id
            """;

    private final Database database;
    private final IdentityMap identityMap;

    public SolveSqlDao() {
        this(Database.getInstance());
    }

    public SolveSqlDao(Database database) {
        this(database, null);
    }

    public SolveSqlDao(Database database, IdentityMap identityMap) {
        this.database = database;
        this.identityMap = identityMap;
    }

    @Override
    public void save(Solve solve) {
        SolveEntity entity = SolveMapper.toEntity(solve);
        try {
            database.update("""
                    MERGE INTO SOLVE
                        (id, round_id, competitor_id, attempt_number, time_ms, penalty) KEY(id)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    entity.getId(),
                    entity.getRound() != null ? entity.getRound().getId() : null,
                    entity.getCompetitor() != null ? entity.getCompetitor().getId() : null,
                    entity.getAttemptNumber(),
                    entity.getTimeMs(),
                    entity.getPenalty()
            );
            if (identityMap != null) {
                identityMap.put(Solve.class, solve.getId(), solve);
            }
        } catch (SQLException e) {
            throw new RuntimeException("SolveSqlDao.save failed for " + solve, e);
        }
    }

    @Override
    public Solve findById(long id) {
        if (identityMap != null) {
            return identityMap.get(Solve.class, id, () -> loadById(id));
        }
        return loadById(id);
    }

    private Solve loadById(long id) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE s.id = ?")) {
            stmt.setLong(1, id);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("SolveSqlDao.findById failed for id=" + id, e);
        }
    }

    @Override
    public Solve findByRoundAndCompetitorAndAttempt(long roundId, long competitorId, int attemptNumber) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE s.round_id = ? AND s.competitor_id = ? AND s.attempt_number = ?")) {
            stmt.setLong(1, roundId);
            stmt.setLong(2, competitorId);
            stmt.setInt(3, attemptNumber);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("SolveSqlDao.findByRoundAndCompetitorAndAttempt failed", e);
        }
    }

    @Override
    public List<Solve> findByRoundId(long roundId) {
        return query(SELECT + " WHERE s.round_id = ? ORDER BY s.attempt_number, s.id", roundId);
    }

    @Override
    public List<Solve> findByRoundAndCompetitor(long roundId, long competitorId) {
        return query(SELECT + " WHERE s.round_id = ? AND s.competitor_id = ?"
                + " ORDER BY s.attempt_number", roundId, competitorId);
    }

    @Override
    public List<Solve> findAll() {
        return query(SELECT + " ORDER BY s.id");
    }

    @Override
    public void deleteAll() {
        try {
            database.update("DELETE FROM SOLVE");
        } catch (SQLException e) {
            throw new RuntimeException("SolveSqlDao.deleteAll failed", e);
        }
    }

    private List<Solve> query(String sql, Object... params) {
        List<Solve> solves = new ArrayList<>();
        try (PreparedStatement stmt = database.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    solves.add(canonicalize(SolveMapper.toDomain(mapRow(rs))));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("SolveSqlDao.query failed", e);
        }
        return solves;
    }

    private Solve readOne(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            return canonicalize(SolveMapper.toDomain(mapRow(rs)));
        }
    }

    private Solve canonicalize(Solve solve) {
        if (identityMap == null || solve == null) {
            return solve;
        }
        solve.setRound(canonicalizeRound(solve.getRound()));
        solve.setCompetitor(canonicalizeCompetitor(solve.getCompetitor()));
        return identityMap.get(Solve.class, solve.getId(), () -> solve);
    }

    private Round canonicalizeRound(Round round) {
        if (round == null) {
            return null;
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

    private Competitor canonicalizeCompetitor(Competitor competitor) {
        if (competitor == null) {
            return null;
        }
        return identityMap.get(Competitor.class, competitor.getId(), () -> competitor);
    }

    private SolveEntity mapRow(ResultSet rs) throws SQLException {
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

        RoundEntity round = null;
        long roundId = rs.getLong("round_id");
        if (!rs.wasNull()) {
            round = new RoundEntity(
                    roundId,
                    competition,
                    category,
                    rs.getString("round_type"),
                    rs.getInt("time_limit_ms"),
                    rs.getInt("num_advancing")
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

        return new SolveEntity(
                rs.getLong("solve_id"),
                round,
                competitor,
                rs.getInt("attempt_number"),
                rs.getInt("time_ms"),
                rs.getString("penalty")
        );
    }
}
