package com.example.vis_reservation.domain.service;

import com.example.vis_reservation.data.dao.ISolveDao;
import com.example.vis_reservation.domain.Solve;

import java.util.List;

public class SolveService {

    private final ISolveDao solveDao;

    public SolveService(ISolveDao solveDao) {
        this.solveDao = solveDao;
    }

    public List<Solve> getAllSolves() {
        return solveDao.findAll();
    }

    public List<Solve> getByRound(long roundId) {
        return solveDao.findByRoundId(roundId);
    }

    public List<Solve> getByRoundAndCompetitor(long roundId, long competitorId) {
        return solveDao.findByRoundAndCompetitor(roundId, competitorId);
    }

    public void save(Solve solve) {
        validate(solve);

        Solve existing = solveDao.findByRoundAndCompetitorAndAttempt(
                solve.getRound().getId(),
                solve.getCompetitor().getId(),
                solve.getAttemptNumber());
        if (existing != null && existing.getId() != solve.getId()) {
            throw new IllegalStateException("Pokus č. " + solve.getAttemptNumber()
                    + " už pro tohoto soutěžícího v kole existuje.");
        }

        solveDao.save(solve);
    }

    public long nextId() {
        return solveDao.findAll().stream()
                .mapToLong(Solve::getId)
                .max()
                .orElse(0L) + 1;
    }

    private void validate(Solve solve) {
        if (solve == null) {
            throw new IllegalArgumentException("Pokus nesmí být prázdný.");
        }
        if (solve.getRound() == null) {
            throw new IllegalArgumentException("Pokus musí patřit kolu.");
        }
        if (solve.getCompetitor() == null) {
            throw new IllegalArgumentException("Pokus musí mít soutěžícího.");
        }
        if (solve.getAttemptNumber() <= 0) {
            throw new IllegalArgumentException("Číslo pokusu musí být kladné.");
        }
        if (solve.getTimeMs() <= 0) {
            throw new IllegalArgumentException("Čas pokusu musí být kladný.");
        }
        int limit = solve.getRound().getTimeLimitMs();
        if (limit > 0 && solve.getTimeMs() > limit) {
            throw new IllegalArgumentException("Čas pokusu překračuje limit kola ("
                    + limit + " ms).");
        }
        if (solve.getPenalty() == null) {
            throw new IllegalArgumentException("Penalizace musí být vyplněná.");
        }
    }
}
