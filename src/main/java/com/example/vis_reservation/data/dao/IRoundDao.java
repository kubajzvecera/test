package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.domain.Round;

import java.util.List;

public interface IRoundDao {

    void save(Round round);

    Round findById(long id);

    List<Round> findByCompetitionId(long competitionId);

    List<Round> findAll();

    void deleteAll();
}
