package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.csv.CsvDataContext;
import com.example.vis_reservation.data.csv.CsvSchema;
import com.example.vis_reservation.data.csv.CsvTable;
import com.example.vis_reservation.data.csv.CsvValues;
import com.example.vis_reservation.data.entity.CompetitorEntity;
import com.example.vis_reservation.data.entity.RoundEntity;
import com.example.vis_reservation.data.entity.SolveEntity;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.Solve;
import com.example.vis_reservation.domain.mapper.CompetitorMapper;
import com.example.vis_reservation.domain.mapper.RoundMapper;
import com.example.vis_reservation.domain.mapper.SolveMapper;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SolveCsvDao implements ISolveDao {

    private final CsvDataContext context;

    public SolveCsvDao(CsvDataContext context) {
        this.context = context;
    }

    @Override
    public void save(Solve solve) {
        SolveEntity entity = SolveMapper.toEntity(solve);
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", String.valueOf(entity.getId()));
        row.put("round_id", entity.getRound() != null
                ? String.valueOf(entity.getRound().getId())
                : null);
        row.put("competitor_id", entity.getCompetitor() != null
                ? String.valueOf(entity.getCompetitor().getId())
                : null);
        row.put("attempt_number", String.valueOf(entity.getAttemptNumber()));
        row.put("time_ms", String.valueOf(entity.getTimeMs()));
        row.put("penalty", entity.getPenalty());

        CsvTable table = table();
        table.upsert(row);
        context.getStore().save(CsvSchema.SOLVE);
    }

    @Override
    public Solve findById(long id) {
        Map<String, String> row = table().findById(id);
        return row == null ? null : map(row);
    }

    @Override
    public Solve findByRoundAndCompetitorAndAttempt(long roundId, long competitorId,
                                                    int attemptNumber) {
        for (Map<String, String> row : table().rows()) {
            if (matches(row, "round_id", roundId)
                    && matches(row, "competitor_id", competitorId)
                    && CsvValues.intValue(row, "attempt_number") == attemptNumber) {
                return map(row);
            }
        }
        return null;
    }

    @Override
    public List<Solve> findByRoundId(long roundId) {
        return table().rows().stream()
                .filter(row -> matches(row, "round_id", roundId))
                .map(this::map)
                .sorted(Comparator.comparingLong(Solve::getId))
                .toList();
    }

    @Override
    public List<Solve> findByRoundAndCompetitor(long roundId, long competitorId) {
        return table().rows().stream()
                .filter(row -> matches(row, "round_id", roundId)
                        && matches(row, "competitor_id", competitorId))
                .map(this::map)
                .sorted(Comparator.comparingLong(Solve::getId))
                .toList();
    }

    @Override
    public List<Solve> findAll() {
        return table().rows().stream()
                .map(this::map)
                .sorted(Comparator.comparingLong(Solve::getId))
                .toList();
    }

    @Override
    public void deleteAll() {
        table().deleteAll();
        context.getStore().save(CsvSchema.SOLVE);
    }

    private CsvTable table() {
        return context.getStore().table(CsvSchema.SOLVE);
    }

    private boolean matches(Map<String, String> row, String column, long id) {
        Long value = CsvValues.longOrNull(row, column);
        return value != null && value == id;
    }

    private Solve map(Map<String, String> row) {
        Long roundId = CsvValues.longOrNull(row, "round_id");
        Round round = roundId != null ? context.roundDao().findById(roundId) : null;
        Long competitorId = CsvValues.longOrNull(row, "competitor_id");
        Competitor competitor = competitorId != null
                ? context.competitorDao().findById(competitorId)
                : null;

        SolveEntity entity = new SolveEntity(
                CsvValues.longValue(row, "id"),
                RoundMapper.toEntity(round),
                CompetitorMapper.toEntity(competitor),
                CsvValues.intValue(row, "attempt_number"),
                CsvValues.intValue(row, "time_ms"),
                CsvValues.text(row, "penalty")
        );
        Solve solve = SolveMapper.toDomain(entity);
        return context.canonical(Solve.class, solve.getId(), solve);
    }
}
