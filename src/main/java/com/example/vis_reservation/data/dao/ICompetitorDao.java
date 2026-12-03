package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.domain.Competitor;

import java.util.List;

public interface ICompetitorDao {

    void save(Competitor competitor);

    Competitor findById(long id);

    Competitor findByWcaId(String wcaId);

    List<Competitor> findAll();

    void deleteAll();
}
