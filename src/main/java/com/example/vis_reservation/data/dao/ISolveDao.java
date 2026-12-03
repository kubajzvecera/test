package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.domain.Solve;

import java.util.List;

public interface ISolveDao {

    void save(Solve solve);

    Solve findById(long id);

    Solve findByRoundAndCompetitorAndAttempt(long roundId, long competitorId, int attemptNumber);

    List<Solve> findByRoundId(long roundId);

    List<Solve> findByRoundAndCompetitor(long roundId, long competitorId);

    List<Solve> findAll();

    void deleteAll();
}
