package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.csv.CsvDataContext;
import com.example.vis_reservation.data.csv.CsvSchema;
import com.example.vis_reservation.data.csv.CsvTable;
import com.example.vis_reservation.data.csv.CsvValues;
import com.example.vis_reservation.data.entity.CompetitionEntity;
import com.example.vis_reservation.data.entity.CompetitorEntity;
import com.example.vis_reservation.data.entity.RegistrationEntity;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Registration;
import com.example.vis_reservation.domain.mapper.CompetitionMapper;
import com.example.vis_reservation.domain.mapper.CompetitorMapper;
import com.example.vis_reservation.domain.mapper.RegistrationMapper;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RegistrationCsvDao implements IRegistrationDao {

    private final CsvDataContext context;

    public RegistrationCsvDao(CsvDataContext context) {
        this.context = context;
    }

    @Override
    public void save(Registration registration) {
        RegistrationEntity entity = RegistrationMapper.toEntity(registration);
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", String.valueOf(entity.getId()));
        row.put("competition_id", entity.getCompetition() != null
                ? String.valueOf(entity.getCompetition().getId())
                : null);
        row.put("competitor_id", entity.getCompetitor() != null
                ? String.valueOf(entity.getCompetitor().getId())
                : null);
        row.put("registration_datetime", entity.getRegistrationDateTime() != null
                ? entity.getRegistrationDateTime().toString()
                : null);
        row.put("status", entity.getStatus());
        row.put("paid", String.valueOf(entity.isPaid()));

        CsvTable table = table();
        table.upsert(row);
        context.getStore().save(CsvSchema.REGISTRATION);
    }

    @Override
    public Registration findById(long id) {
        Map<String, String> row = table().findById(id);
        return row == null ? null : map(row);
    }

    @Override
    public Registration findByCompetitionAndCompetitor(long competitionId, long competitorId) {
        for (Map<String, String> row : table().rows()) {
            if (matches(row, "competition_id", competitionId)
                    && matches(row, "competitor_id", competitorId)) {
                return map(row);
            }
        }
        return null;
    }

    @Override
    public List<Registration> findByCompetitionId(long competitionId) {
        return table().rows().stream()
                .filter(row -> matches(row, "competition_id", competitionId))
                .map(this::map)
                .sorted(Comparator.comparingLong(Registration::getId))
                .toList();
    }

    @Override
    public List<Registration> findByCompetitorId(long competitorId) {
        return table().rows().stream()
                .filter(row -> matches(row, "competitor_id", competitorId))
                .map(this::map)
                .sorted(Comparator.comparingLong(Registration::getId))
                .toList();
    }

    @Override
    public List<Registration> findAll() {
        return table().rows().stream()
                .map(this::map)
                .sorted(Comparator.comparingLong(Registration::getId))
                .toList();
    }

    @Override
    public void deleteAll() {
        table().deleteAll();
        context.getStore().save(CsvSchema.REGISTRATION);
    }

    private CsvTable table() {
        return context.getStore().table(CsvSchema.REGISTRATION);
    }

    private boolean matches(Map<String, String> row, String column, long id) {
        Long value = CsvValues.longOrNull(row, column);
        return value != null && value == id;
    }

    private Registration map(Map<String, String> row) {
        Long competitionId = CsvValues.longOrNull(row, "competition_id");
        Competition competition = competitionId != null
                ? context.competitionDao().findById(competitionId)
                : null;
        Long competitorId = CsvValues.longOrNull(row, "competitor_id");
        Competitor competitor = competitorId != null
                ? context.competitorDao().findById(competitorId)
                : null;

        RegistrationEntity entity = new RegistrationEntity(
                CsvValues.longValue(row, "id"),
                CompetitionMapper.toEntity(competition),
                CompetitorMapper.toEntity(competitor),
                CsvValues.dateTimeOrNull(row, "registration_datetime"),
                CsvValues.text(row, "status"),
                CsvValues.booleanValue(row, "paid")
        );
        Registration registration = RegistrationMapper.toDomain(entity);
        return context.canonical(Registration.class, registration.getId(), registration);
    }
}
