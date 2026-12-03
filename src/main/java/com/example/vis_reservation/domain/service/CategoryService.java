package com.example.vis_reservation.domain.service;

import com.example.vis_reservation.data.dao.ICategoryDao;
import com.example.vis_reservation.domain.Category;

import java.util.List;

public class CategoryService {

    private final ICategoryDao categoryDao;

    public CategoryService(ICategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    public List<Category> getAllCategories() {
        return categoryDao.findAll();
    }

    public Category getById(long id) {
        return categoryDao.findById(id);
    }

    public Category getByName(String name) {
        return categoryDao.findByName(name);
    }

    public void save(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Kategorie nesmí být prázdná.");
        }
        if (isBlank(category.getName())) {
            throw new IllegalArgumentException("Název kategorie je povinný.");
        }
        if (isBlank(category.getFormat())) {
            throw new IllegalArgumentException("Formát kategorie je povinný.");
        }
        categoryDao.save(category);
    }

    public long nextId() {
        return categoryDao.findAll().stream()
                .mapToLong(Category::getId)
                .max()
                .orElse(0L) + 1;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
