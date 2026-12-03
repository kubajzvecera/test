package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.csv.CsvDataContext;
import com.example.vis_reservation.data.csv.CsvSchema;
import com.example.vis_reservation.data.csv.CsvTable;
import com.example.vis_reservation.data.csv.CsvValues;
import com.example.vis_reservation.data.entity.CompetitionEntity;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.mapper.CompetitionMapper;
import com.example.vis_reservation.domain.mapper.OrganizerMapper;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CompetitionCsvDao implements ICompetitionDao {

    private final CsvDataContext context;

    public CompetitionCsvDao(CsvDataContext context) {
        this.context = context;
    }

    @Override
    public void save(Competition competition) {
        CompetitionEntity entity = CompetitionMapper.toEntity(competition);
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", String.valueOf(entity.getId()));
        row.put("name", entity.getName());
        row.put("city", entity.getCity());
        row.put("start_date", entity.getStartDate() != null
                ? entity.getStartDate().toString()
                : null);
        row.put("max_capacity", String.valueOf(entity.getMaxCapacity()));
        row.put("organizer_id", entity.getOrganizer() != null
                ? String.valueOf(entity.getOrganizer().getId())
                : null);

        CsvTable table = table();
        table.upsert(row);
        context.getStore().save(CsvSchema.COMPETITION);
    }

    @Override
    public Competition findById(long id) {
        Map<String, String> row = table().findById(id);
        return row == null ? null : map(row);
    }

    @Override
    public List<Competition> findAll() {
        return table().rows().stream()
                .map(this::map)
                .sorted(Comparator.comparingLong(Competition::getId))
                .toList();
    }

    @Override
    public void deleteAll() {
        table().deleteAll();
        context.getStore().save(CsvSchema.COMPETITION);
    }

    private CsvTable table() {
        return context.getStore().table(CsvSchema.COMPETITION);
    }

    private Competition map(Map<String, String> row) {
        Long organizerId = CsvValues.longOrNull(row, "organizer_id");
        Organizer organizer = organizerId != null
                ? context.organizerDao().findById(organizerId)
                : null;

        CompetitionEntity entity = new CompetitionEntity(
                CsvValues.longValue(row, "id"),
                CsvValues.text(row, "name"),
                CsvValues.text(row, "city"),
                CsvValues.dateOrNull(row, "start_date"),
                CsvValues.intValue(row, "max_capacity"),
                OrganizerMapper.toEntity(organizer)
        );
        Competition competition = CompetitionMapper.toDomain(entity);
        return context.canonical(Competition.class, competition.getId(), competition);
    }
}
