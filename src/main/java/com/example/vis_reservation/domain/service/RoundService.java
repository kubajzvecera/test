package com.example.vis_reservation.domain.service;

import com.example.vis_reservation.data.dao.IRoundDao;
import com.example.vis_reservation.domain.Round;

import java.util.List;

public class RoundService {

    private final IRoundDao roundDao;

    public RoundService(IRoundDao roundDao) {
        this.roundDao = roundDao;
    }

    public List<Round> getAllRounds() {
        return roundDao.findAll();
    }

    public List<Round> getByCompetition(long competitionId) {
        return roundDao.findByCompetitionId(competitionId);
    }

    public Round getById(long id) {
        return roundDao.findById(id);
    }

    public void save(Round round) {
        if (round == null) {
            throw new IllegalArgumentException("Kolo nesmí být prázdné.");
        }
        if (round.getCompetition() == null) {
            throw new IllegalArgumentException("Kolo musí patřit soutěži.");
        }
        if (round.getCategory() == null) {
            throw new IllegalArgumentException("Kolo musí mít kategorii.");
        }
        if (round.getRoundType() == null) {
            throw new IllegalArgumentException("Typ kola je povinný.");
        }
        if (round.getTimeLimitMs() <= 0) {
            throw new IllegalArgumentException("Časový limit musí být kladný.");
        }
        if (round.getNumAdvancing() < 0) {
            throw new IllegalArgumentException("Počet postupujících nesmí být záporný.");
        }
        roundDao.save(round);
    }

    public long nextId() {
        return roundDao.findAll().stream()
                .mapToLong(Round::getId)
                .max()
                .orElse(0L) + 1;
    }
}
