package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.domain.Organizer;

import java.util.List;

public interface IOrganizerDao {

    void save(Organizer organizer);

    Organizer findById(long id);

    List<Organizer> findAll();

    void deleteAll();
}
