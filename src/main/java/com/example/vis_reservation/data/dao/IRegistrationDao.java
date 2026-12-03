package com.example.vis_reservation.data.dao;

import com.example.vis_reservation.domain.Registration;

import java.util.List;

public interface IRegistrationDao {

    void save(Registration registration);

    Registration findById(long id);

    Registration findByCompetitionAndCompetitor(long competitionId, long competitorId);

    List<Registration> findByCompetitionId(long competitionId);

    List<Registration> findByCompetitorId(long competitorId);

    List<Registration> findAll();

    void deleteAll();
}
