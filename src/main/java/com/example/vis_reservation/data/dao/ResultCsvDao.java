package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.csv.CsvDataContext;
import com.example.vis_reservation.data.csv.CsvSchema;
import com.example.vis_reservation.data.csv.CsvTable;
import com.example.vis_reservation.data.csv.CsvValues;
import com.example.vis_reservation.data.entity.CompetitorEntity;
import com.example.vis_reservation.data.entity.ResultEntity;
import com.example.vis_reservation.data.entity.RoundEntity;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Result;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.mapper.CompetitorMapper;
import com.example.vis_reservation.domain.mapper.ResultMapper;
import com.example.vis_reservation.domain.mapper.RoundMapper;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ResultCsvDao implements IResultDao {

    private final CsvDataContext context;

    public ResultCsvDao(CsvDataContext context) {
        this.context = context;
    }

    @Override
    public void save(Result result) {
        ResultEntity entity = ResultMapper.toEntity(result);
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", String.valueOf(entity.getId()));
        row.put("round_id", entity.getRound() != null
                ? String.valueOf(entity.getRound().getId())
                : null);
        row.put("competitor_id", entity.getCompetitor() != null
                ? String.valueOf(entity.getCompetitor().getId())
                : null);
        row.put("average_time_ms", entity.getAverageTimeMs() != null
                ? String.valueOf(entity.getAverageTimeMs())
                : null);
        row.put("best_time_ms", entity.getBestTimeMs() != null
                ? String.valueOf(entity.getBestTimeMs())
                : null);
        row.put("rank", entity.getRank() != null
                ? String.valueOf(entity.getRank())
                : null);

        CsvTable table = table();
        table.upsert(row);
        context.getStore().save(CsvSchema.RESULT);
    }

    @Override
    public Result findById(long id) {
        Map<String, String> row = table().findById(id);
        return row == null ? null : map(row);
    }

    @Override
    public Result findByRoundAndCompetitor(long roundId, long competitorId) {
        for (Map<String, String> row : table().rows()) {
            if (matches(row, "round_id", roundId)
                    && matches(row, "competitor_id", competitorId)) {
                return map(row);
            }
        }
        return null;
    }

    @Override
    public List<Result> findByRoundId(long roundId) {
        return table().rows().stream()
                .filter(row -> matches(row, "round_id", roundId))
                .map(this::map)
                .sorted(Comparator.comparingLong(Result::getId))
                .toList();
    }

    @Override
    public List<Result> findAll() {
        return table().rows().stream()
                .map(this::map)
                .sorted(Comparator.comparingLong(Result::getId))
                .toList();
    }

    @Override
    public void deleteByRoundId(long roundId) {
        table().rows().removeIf(row -> matches(row, "round_id", roundId));
        context.getStore().save(CsvSchema.RESULT);
    }

    @Override
    public void deleteAll() {
        table().deleteAll();
        context.getStore().save(CsvSchema.RESULT);
    }

    private CsvTable table() {
        return context.getStore().table(CsvSchema.RESULT);
    }

    private boolean matches(Map<String, String> row, String column, long id) {
        Long value = CsvValues.longOrNull(row, column);
        return value != null && value == id;
    }

    private Result map(Map<String, String> row) {
        Long roundId = CsvValues.longOrNull(row, "round_id");
        Round round = roundId != null ? context.roundDao().findById(roundId) : null;
        Long competitorId = CsvValues.longOrNull(row, "competitor_id");
        Competitor competitor = competitorId != null
                ? context.competitorDao().findById(competitorId)
                : null;

        ResultEntity entity = new ResultEntity(
                CsvValues.longValue(row, "id"),
                RoundMapper.toEntity(round),
                CompetitorMapper.toEntity(competitor),
                CsvValues.integerOrNull(row, "average_time_ms"),
                CsvValues.integerOrNull(row, "best_time_ms"),
                CsvValues.integerOrNull(row, "rank")
        );
        Result result = ResultMapper.toDomain(entity);
        return context.canonical(Result.class, result.getId(), result);
    }
}
