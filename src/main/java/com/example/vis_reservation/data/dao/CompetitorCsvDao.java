package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.csv.CsvDataContext;
import com.example.vis_reservation.data.csv.CsvSchema;
import com.example.vis_reservation.data.csv.CsvTable;
import com.example.vis_reservation.data.csv.CsvValues;
import com.example.vis_reservation.data.entity.CompetitorEntity;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.mapper.CompetitorMapper;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CompetitorCsvDao implements ICompetitorDao {

    private final CsvDataContext context;

    public CompetitorCsvDao(CsvDataContext context) {
        this.context = context;
    }

    @Override
    public void save(Competitor competitor) {
        CompetitorEntity entity = CompetitorMapper.toEntity(competitor);
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", String.valueOf(entity.getId()));
        row.put("wca_id", entity.getWcaId());
        row.put("first_name", entity.getFirstName());
        row.put("last_name", entity.getLastName());
        row.put("nationality", entity.getNationality());
        row.put("birth_date", entity.getBirthDate() != null
                ? entity.getBirthDate().toString()
                : null);

        CsvTable table = table();
        table.upsert(row);
        context.getStore().save(CsvSchema.COMPETITOR);
    }

    @Override
    public Competitor findById(long id) {
        Map<String, String> row = table().findById(id);
        return row == null ? null : map(row);
    }

    @Override
    public Competitor findByWcaId(String wcaId) {
        if (wcaId == null) {
            return null;
        }
        for (Map<String, String> row : table().rows()) {
            String value = CsvValues.text(row, "wca_id");
            if (value != null && value.equalsIgnoreCase(wcaId)) {
                return map(row);
            }
        }
        return null;
    }

    @Override
    public List<Competitor> findAll() {
        return table().rows().stream()
                .map(this::map)
                .sorted(Comparator.comparingLong(Competitor::getId))
                .toList();
    }

    @Override
    public void deleteAll() {
        table().deleteAll();
        context.getStore().save(CsvSchema.COMPETITOR);
    }

    private CsvTable table() {
        return context.getStore().table(CsvSchema.COMPETITOR);
    }

    private Competitor map(Map<String, String> row) {
        CompetitorEntity entity = new CompetitorEntity(
                CsvValues.longValue(row, "id"),
                CsvValues.text(row, "wca_id"),
                CsvValues.text(row, "first_name"),
                CsvValues.text(row, "last_name"),
                CsvValues.text(row, "nationality"),
                CsvValues.dateOrNull(row, "birth_date")
        );
        Competitor competitor = CompetitorMapper.toDomain(entity);
        return context.canonical(Competitor.class, competitor.getId(), competitor);
    }
}
