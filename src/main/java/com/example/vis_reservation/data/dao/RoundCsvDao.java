package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.csv.CsvDataContext;
import com.example.vis_reservation.data.csv.CsvSchema;
import com.example.vis_reservation.data.csv.CsvTable;
import com.example.vis_reservation.data.csv.CsvValues;
import com.example.vis_reservation.data.entity.CategoryEntity;
import com.example.vis_reservation.data.entity.CompetitionEntity;
import com.example.vis_reservation.data.entity.RoundEntity;
import com.example.vis_reservation.domain.Category;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.mapper.CategoryMapper;
import com.example.vis_reservation.domain.mapper.CompetitionMapper;
import com.example.vis_reservation.domain.mapper.RoundMapper;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RoundCsvDao implements IRoundDao {

    private final CsvDataContext context;

    public RoundCsvDao(CsvDataContext context) {
        this.context = context;
    }

    @Override
    public void save(Round round) {
        RoundEntity entity = RoundMapper.toEntity(round);
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", String.valueOf(entity.getId()));
        row.put("competition_id", entity.getCompetition() != null
                ? String.valueOf(entity.getCompetition().getId())
                : null);
        row.put("category_id", entity.getCategory() != null
                ? String.valueOf(entity.getCategory().getId())
                : null);
        row.put("round_type", entity.getRoundType());
        row.put("time_limit_ms", String.valueOf(entity.getTimeLimitMs()));
        row.put("num_advancing", String.valueOf(entity.getNumAdvancing()));

        CsvTable table = table();
        table.upsert(row);
        context.getStore().save(CsvSchema.ROUND);
    }

    @Override
    public Round findById(long id) {
        Map<String, String> row = table().findById(id);
        return row == null ? null : map(row);
    }

    @Override
    public List<Round> findByCompetitionId(long competitionId) {
        return table().rows().stream()
                .filter(row -> {
                    Long value = CsvValues.longOrNull(row, "competition_id");
                    return value != null && value == competitionId;
                })
                .map(this::map)
                .sorted(Comparator.comparingLong(Round::getId))
                .toList();
    }

    @Override
    public List<Round> findAll() {
        return table().rows().stream()
                .map(this::map)
                .sorted(Comparator.comparingLong(Round::getId))
                .toList();
    }

    @Override
    public void deleteAll() {
        table().deleteAll();
        context.getStore().save(CsvSchema.ROUND);
    }

    private CsvTable table() {
        return context.getStore().table(CsvSchema.ROUND);
    }

    private Round map(Map<String, String> row) {
        Long competitionId = CsvValues.longOrNull(row, "competition_id");
        Competition competition = competitionId != null
                ? context.competitionDao().findById(competitionId)
                : null;
        Long categoryId = CsvValues.longOrNull(row, "category_id");
        Category category = categoryId != null
                ? context.categoryDao().findById(categoryId)
                : null;

        RoundEntity entity = new RoundEntity(
                CsvValues.longValue(row, "id"),
                CompetitionMapper.toEntity(competition),
                CategoryMapper.toEntity(category),
                CsvValues.text(row, "round_type"),
                CsvValues.intValue(row, "time_limit_ms"),
                CsvValues.intValue(row, "num_advancing")
        );
        Round round = RoundMapper.toDomain(entity);
        return context.canonical(Round.class, round.getId(), round);
    }
}
