package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.domain.Category;

import java.util.List;

public interface ICategoryDao {

    void save(Category category);

    Category findById(long id);

    Category findByName(String name);

    List<Category> findAll();

    void deleteAll();
}
