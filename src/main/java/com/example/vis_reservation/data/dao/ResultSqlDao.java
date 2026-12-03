package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.entity.CategoryEntity;
import com.example.vis_reservation.data.entity.CompetitionEntity;
import com.example.vis_reservation.data.entity.CompetitorEntity;
import com.example.vis_reservation.data.entity.OrganizerEntity;
import com.example.vis_reservation.data.entity.ResultEntity;
import com.example.vis_reservation.data.entity.RoundEntity;
import com.example.vis_reservation.data.identitymap.IdentityMap;
import com.example.vis_reservation.domain.Category;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.Result;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.mapper.ResultMapper;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ResultSqlDao implements IResultDao {

    private static final String SELECT = """
            SELECT res.id AS result_id, res.average_time_ms, res.best_time_ms, res.final_rank,
                   r.id AS round_id, r.round_type, r.time_limit_ms, r.num_advancing,
                   c.id AS competition_id, c.name AS competition_name, c.city,
                   c.start_date, c.max_capacity,
                   o.id AS organizer_id, o.name AS organizer_name,
                   o.email AS organizer_email, o.phone AS organizer_phone,
                   cat.id AS category_id, cat.name AS category_name, cat.category_format,
                   p.id AS competitor_id, p.wca_id, p.first_name, p.last_name,
                   p.nationality, p.birth_date
            FROM RESULT res
            LEFT JOIN COMPETITION_ROUND r ON r.id = res.round_id
            LEFT JOIN COMPETITION c ON c.id = r.competition_id
            LEFT JOIN ORGANIZER o ON o.id = c.organizer_id
            LEFT JOIN CATEGORY cat ON cat.id = r.category_id
            LEFT JOIN COMPETITOR p ON p.id = res.competitor_id
            """;

    private final Database database;
    private final IdentityMap identityMap;

    public ResultSqlDao() {
        this(Database.getInstance());
    }

    public ResultSqlDao(Database database) {
        this(database, null);
    }

    public ResultSqlDao(Database database, IdentityMap identityMap) {
        this.database = database;
        this.identityMap = identityMap;
    }

    @Override
    public void save(Result result) {
        ResultEntity entity = ResultMapper.toEntity(result);
        try {
            database.update("""
                    MERGE INTO RESULT
                        (id, round_id, competitor_id, average_time_ms, best_time_ms, final_rank) KEY(id)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """,
                    entity.getId(),
                    entity.getRound() != null ? entity.getRound().getId() : null,
                    entity.getCompetitor() != null ? entity.getCompetitor().getId() : null,
                    entity.getAverageTimeMs(),
                    entity.getBestTimeMs(),
                    entity.getRank()
            );
            if (identityMap != null) {
                identityMap.put(Result.class, result.getId(), result);
            }
        } catch (SQLException e) {
            throw new RuntimeException("ResultSqlDao.save failed for " + result, e);
        }
    }

    @Override
    public Result findById(long id) {
        if (identityMap != null) {
            return identityMap.get(Result.class, id, () -> loadById(id));
        }
        return loadById(id);
    }

    private Result loadById(long id) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE res.id = ?")) {
            stmt.setLong(1, id);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("ResultSqlDao.findById failed for id=" + id, e);
        }
    }

    @Override
    public Result findByRoundAndCompetitor(long roundId, long competitorId) {
        try (PreparedStatement stmt = database.getConnection().prepareStatement(
                SELECT + " WHERE res.round_id = ? AND res.competitor_id = ?")) {
            stmt.setLong(1, roundId);
            stmt.setLong(2, competitorId);
            return readOne(stmt);
        } catch (SQLException e) {
            throw new RuntimeException("ResultSqlDao.findByRoundAndCompetitor failed", e);
        }
    }

    @Override
    public List<Result> findByRoundId(long roundId) {
        return query(SELECT + " WHERE res.round_id = ?"
                + " ORDER BY COALESCE(res.final_rank, 999999), res.id", roundId);
    }

    @Override
    public List<Result> findAll() {
        return query(SELECT + " ORDER BY res.id");
    }

    @Override
    public void deleteByRoundId(long roundId) {
        try {
            database.update("DELETE FROM RESULT WHERE round_id = ?", roundId);
        } catch (SQLException e) {
            throw new RuntimeException("ResultSqlDao.deleteByRoundId failed for round=" + roundId, e);
        }
    }

    @Override
    public void deleteAll() {
        try {
            database.update("DELETE FROM RESULT");
        } catch (SQLException e) {
            throw new RuntimeException("ResultSqlDao.deleteAll failed", e);
        }
    }

    private List<Result> query(String sql, Object... params) {
        List<Result> results = new ArrayList<>();
        try (PreparedStatement stmt = database.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(canonicalize(ResultMapper.toDomain(mapRow(rs))));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("ResultSqlDao.query failed", e);
        }
        return results;
    }

    private Result readOne(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            return canonicalize(ResultMapper.toDomain(mapRow(rs)));
        }
    }

    private Result canonicalize(Result result) {
        if (identityMap == null || result == null) {
            return result;
        }
        result.setRound(canonicalizeRound(result.getRound()));
        result.setCompetitor(canonicalizeCompetitor(result.getCompetitor()));
        return identityMap.get(Result.class, result.getId(), () -> result);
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

    private ResultEntity mapRow(ResultSet rs) throws SQLException {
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

        return new ResultEntity(
                rs.getLong("result_id"),
                round,
                competitor,
                nullableInt(rs, "average_time_ms"),
                nullableInt(rs, "best_time_ms"),
                nullableInt(rs, "final_rank")
        );
    }

    private Integer nullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }
}
