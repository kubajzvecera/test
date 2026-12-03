package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.domain.User;

import java.util.List;

public interface IUserDao {

    void save(User user);

    User findById(long id);

    User findByUsername(String username);

    List<User> findAll();

    void deleteAll();
}
