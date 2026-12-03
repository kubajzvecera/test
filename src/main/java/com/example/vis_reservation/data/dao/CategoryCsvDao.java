package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.data.csv.CsvDataContext;
import com.example.vis_reservation.data.csv.CsvSchema;
import com.example.vis_reservation.data.csv.CsvTable;
import com.example.vis_reservation.data.csv.CsvValues;
import com.example.vis_reservation.data.entity.CategoryEntity;
import com.example.vis_reservation.domain.Category;
import com.example.vis_reservation.domain.mapper.CategoryMapper;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CategoryCsvDao implements ICategoryDao {

    private final CsvDataContext context;

    public CategoryCsvDao(CsvDataContext context) {
        this.context = context;
    }

    @Override
    public void save(Category category) {
        CategoryEntity entity = CategoryMapper.toEntity(category);
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", String.valueOf(entity.getId()));
        row.put("name", entity.getName());
        row.put("format", entity.getFormat());

        CsvTable table = table();
        table.upsert(row);
        context.getStore().save(CsvSchema.CATEGORY);
    }

    @Override
    public Category findById(long id) {
        Map<String, String> row = table().findById(id);
        return row == null ? null : map(row);
    }

    @Override
    public Category findByName(String name) {
        if (name == null) {
            return null;
        }
        for (Map<String, String> row : table().rows()) {
            String value = CsvValues.text(row, "name");
            if (value != null && value.equalsIgnoreCase(name)) {
                return map(row);
            }
        }
        return null;
    }

    @Override
    public List<Category> findAll() {
        return table().rows().stream()
                .map(this::map)
                .sorted(Comparator.comparingLong(Category::getId))
                .toList();
    }

    @Override
    public void deleteAll() {
        table().deleteAll();
        context.getStore().save(CsvSchema.CATEGORY);
    }

    private CsvTable table() {
        return context.getStore().table(CsvSchema.CATEGORY);
    }

    private Category map(Map<String, String> row) {
        CategoryEntity entity = new CategoryEntity(
                CsvValues.longValue(row, "id"),
                CsvValues.text(row, "name"),
                CsvValues.text(row, "format")
        );
        Category category = CategoryMapper.toDomain(entity);
        return context.canonical(Category.class, category.getId(), category);
    }
}
