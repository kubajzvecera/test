package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.csv.CsvDataContext;
import com.example.vis_reservation.data.csv.CsvSchema;
import com.example.vis_reservation.data.csv.CsvTable;
import com.example.vis_reservation.data.csv.CsvValues;
import com.example.vis_reservation.data.entity.OrganizerEntity;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.mapper.OrganizerMapper;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrganizerCsvDao implements IOrganizerDao {

    private final CsvDataContext context;

    public OrganizerCsvDao(CsvDataContext context) {
        this.context = context;
    }

    @Override
    public void save(Organizer organizer) {
        OrganizerEntity entity = OrganizerMapper.toEntity(organizer);
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", String.valueOf(entity.getId()));
        row.put("name", entity.getName());
        row.put("email", entity.getEmail());
        row.put("phone", entity.getPhone());

        CsvTable table = table();
        table.upsert(row);
        context.getStore().save(CsvSchema.ORGANIZER);
    }

    @Override
    public Organizer findById(long id) {
        Map<String, String> row = table().findById(id);
        return row == null ? null : map(row);
    }

    @Override
    public List<Organizer> findAll() {
        return table().rows().stream()
                .map(this::map)
                .sorted(Comparator.comparingLong(Organizer::getId))
                .toList();
    }

    @Override
    public void deleteAll() {
        table().deleteAll();
        context.getStore().save(CsvSchema.ORGANIZER);
    }

    private CsvTable table() {
        return context.getStore().table(CsvSchema.ORGANIZER);
    }

    private Organizer map(Map<String, String> row) {
        OrganizerEntity entity = new OrganizerEntity(
                CsvValues.longValue(row, "id"),
                CsvValues.text(row, "name"),
                CsvValues.text(row, "email"),
                CsvValues.text(row, "phone")
        );
        Organizer organizer = OrganizerMapper.toDomain(entity);
        return context.canonical(Organizer.class, organizer.getId(), organizer);
    }
}
