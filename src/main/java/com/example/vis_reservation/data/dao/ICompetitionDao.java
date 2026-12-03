package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.domain.Competition;

import java.util.List;

public interface ICompetitionDao {

    void save(Competition competition);

    Competition findById(long id);

    List<Competition> findAll();

    void deleteAll();
}
