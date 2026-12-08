package com.example.vis_reservation.domain.service;

import com.example.vis_reservation.data.dao.IResultDao;
import com.example.vis_reservation.data.dao.ISolveDao;
import com.example.vis_reservation.data.unitofwork.IUnitOfWork;
import com.example.vis_reservation.data.unitofwork.IUnitOfWorkFactory;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Result;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.Solve;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ResultService {

    private final IResultDao resultDao;
    private final ISolveDao solveDao;
    private final IUnitOfWorkFactory unitOfWorkFactory;

    public ResultService(IResultDao resultDao, ISolveDao solveDao) {
        this(resultDao, solveDao, null);
    }

    public ResultService(IResultDao resultDao, ISolveDao solveDao,
                         IUnitOfWorkFactory unitOfWorkFactory) {
        this.resultDao = resultDao;
        this.solveDao = solveDao;
        this.unitOfWorkFactory = unitOfWorkFactory;
    }

    public List<Result> getByRound(long roundId) {
        return resultDao.findByRoundId(roundId);
    }

    public List<Result> getAllResults() {
        return resultDao.findAll();
    }

    /**
     * Spočítá výsledky a pořadí pro zadané kolo a uloží je v rámci jedné
     * transakce (Unit of Work), aby smazání starých a zápis nových výsledků
     * proběhly atomicky.
     */
    public List<Result> computeForRound(Round round) {
        if (round == null) {
            throw new IllegalArgumentException("Kolo nesmí být prázdné.");
        }

        if (unitOfWorkFactory != null) {
            try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {
                List<Result> results = computeAndSave(
                        round,
                        unitOfWork.createSolveDao(),
                        unitOfWork.createResultDao());
                unitOfWork.commit();
                return results;
            }
        }
        return computeAndSave(round, solveDao, resultDao);
    }

    private List<Result> computeAndSave(Round round, ISolveDao activeSolveDao,
                                        IResultDao activeResultDao) {
        List<Solve> solves = activeSolveDao.findByRoundId(round.getId());
        Map<Long, Competitor> competitors = new LinkedHashMap<>();
        Map<Long, List<Solve>> byCompetitor = new LinkedHashMap<>();

        for (Solve solve : solves) {
            if (solve.getCompetitor() == null) {
                continue;
            }
            long competitorId = solve.getCompetitor().getId();
            competitors.putIfAbsent(competitorId, solve.getCompetitor());
            byCompetitor.computeIfAbsent(competitorId, key -> new ArrayList<>()).add(solve);
        }

        List<Result> results = new ArrayList<>();
        for (Map.Entry<Long, List<Solve>> entry : byCompetitor.entrySet()) {
            Competitor competitor = competitors.get(entry.getKey());
            List<Solve> competitorSolves = entry.getValue();
            List<Integer> validTimes = competitorSolves.stream()
                    .map(Solve::getFinalTimeMs)
                    .filter(time -> time != null)
                    .sorted()
                    .toList();

            Integer best = validTimes.isEmpty() ? null : validTimes.get(0);
            Integer average = average(round, competitorSolves.size(), validTimes);
            results.add(new Result(0, round, competitor, average, best, null));
        }

        results.sort((a, b) -> {
            Integer averageA = a.getAverageTimeMs();
            Integer averageB = b.getAverageTimeMs();
            if (averageA == null && averageB == null) {
                return compareNullable(a.getBestTimeMs(), b.getBestTimeMs());
            }
            if (averageA == null) {
                return 1;
            }
            if (averageB == null) {
                return -1;
            }
            int cmp = averageA.compareTo(averageB);
            if (cmp != 0) {
                return cmp;
            }
            return compareNullable(a.getBestTimeMs(), b.getBestTimeMs());
        });

        activeResultDao.deleteByRoundId(round.getId());

        long nextId = nextResultId(activeResultDao);
        for (int i = 0; i < results.size(); i++) {
            Result result = results.get(i);
            result.setId(nextId++);
            result.setRank(i + 1);
            activeResultDao.save(result);
        }
        return results;
    }

    private Integer average(Round round, int attemptCount, List<Integer> validTimes) {
        String format = round.getCategory() != null ? round.getCategory().getFormat() : "";
        boolean mo3 = "mo3".equalsIgnoreCase(format);

        if (mo3) {
            // Mo3 se pocita jen tehdy, kdyz jsou vsechny tri pokusy platne.
            return validTimes.size() == 3 ? mean(validTimes) : null;
        }

        // Avg5: pri jednom DNF se odebira nejlepsi cas a DNF, prumer je ze tri.
        if (attemptCount != 5) {
            return null;
        }
        if (validTimes.size() == 5) {
            return mean(validTimes.subList(1, 4));
        }
        if (validTimes.size() == 4) {
            return mean(validTimes.subList(1, 4));
        }
        return null;
    }

    private Integer mean(List<Integer> times) {
        double sum = 0;
        for (Integer time : times) {
            sum += time;
        }
        return (int) Math.round(sum / times.size());
    }

    private int compareNullable(Integer a, Integer b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return 1;
        }
        if (b == null) {
            return -1;
        }
        return a.compareTo(b);
    }

    private long nextResultId(IResultDao activeResultDao) {
        return activeResultDao.findAll().stream()
                .mapToLong(Result::getId)
                .max()
                .orElse(0L) + 1;
    }
}
