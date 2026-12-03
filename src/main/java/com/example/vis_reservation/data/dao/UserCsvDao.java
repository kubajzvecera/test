package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.csv.CsvDataContext;
import com.example.vis_reservation.data.csv.CsvSchema;
import com.example.vis_reservation.data.csv.CsvTable;
import com.example.vis_reservation.data.csv.CsvValues;
import com.example.vis_reservation.data.entity.CompetitorEntity;
import com.example.vis_reservation.data.entity.UserEntity;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.User;
import com.example.vis_reservation.domain.mapper.CompetitorMapper;
import com.example.vis_reservation.domain.mapper.UserMapper;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserCsvDao implements IUserDao {

    private final CsvDataContext context;

    public UserCsvDao(CsvDataContext context) {
        this.context = context;
    }

    @Override
    public void save(User user) {
        UserEntity entity = UserMapper.toEntity(user);
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", String.valueOf(entity.getId()));
        row.put("username", entity.getUsername());
        row.put("password", entity.getPassword());
        row.put("role", entity.getRole());
        row.put("competitor_id", entity.getCompetitor() != null
                ? String.valueOf(entity.getCompetitor().getId())
                : null);

        CsvTable table = table();
        table.upsert(row);
        context.getStore().save(CsvSchema.USER);
    }

    @Override
    public User findById(long id) {
        Map<String, String> row = table().findById(id);
        return row == null ? null : map(row);
    }

    @Override
    public User findByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (Map<String, String> row : table().rows()) {
            String value = CsvValues.text(row, "username");
            if (value != null && value.equalsIgnoreCase(username)) {
                return map(row);
            }
        }
        return null;
    }

    @Override
    public List<User> findAll() {
        return table().rows().stream()
                .map(this::map)
                .sorted(Comparator.comparingLong(User::getId))
                .toList();
    }

    @Override
    public void deleteAll() {
        table().deleteAll();
        context.getStore().save(CsvSchema.USER);
    }

    private CsvTable table() {
        return context.getStore().table(CsvSchema.USER);
    }

    private User map(Map<String, String> row) {
        Long competitorId = CsvValues.longOrNull(row, "competitor_id");
        Competitor competitor = competitorId != null
                ? context.competitorDao().findById(competitorId)
                : null;

        UserEntity entity = new UserEntity(
                CsvValues.longValue(row, "id"),
                CsvValues.text(row, "username"),
                CsvValues.text(row, "password"),
                CsvValues.text(row, "role"),
                CompetitorMapper.toEntity(competitor)
        );
        User user = UserMapper.toDomain(entity);
        return context.canonical(User.class, user.getId(), user);
    }
}
