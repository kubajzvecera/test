package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.domain.Result;

import java.util.List;

public interface IResultDao {

    void save(Result result);

    Result findById(long id);

    Result findByRoundAndCompetitor(long roundId, long competitorId);

    List<Result> findByRoundId(long roundId);

    List<Result> findAll();

    void deleteByRoundId(long roundId);

    void deleteAll();
}
