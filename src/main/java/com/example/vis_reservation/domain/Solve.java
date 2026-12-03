package com.example.vis_reservation.domain;

public class Solve {

    private long id;
    private Round round;
    private Competitor competitor;
    private int attemptNumber;
    private int timeMs;
    private Penalty penalty;

    public Solve() {
    }

    public Solve(long id, Round round, Competitor competitor, int attemptNumber,
                 int timeMs, Penalty penalty) {
        this.id = id;
        this.round = round;
        this.competitor = competitor;
        this.attemptNumber = attemptNumber;
        this.timeMs = timeMs;
        this.penalty = penalty;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Round getRound() {
        return round;
    }

    public void setRound(Round round) {
        this.round = round;
    }

    public Competitor getCompetitor() {
        return competitor;
    }

    public void setCompetitor(Competitor competitor) {
        this.competitor = competitor;
    }

    public int getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(int attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public int getTimeMs() {
        return timeMs;
    }

    public void setTimeMs(int timeMs) {
        this.timeMs = timeMs;
    }

    public Penalty getPenalty() {
        return penalty;
    }

    public void setPenalty(Penalty penalty) {
        this.penalty = penalty;
    }

    /**
     * Vrátí čas po započtení penalizace, nebo null pro DNF.
     */
    public Integer getFinalTimeMs() {
        if (penalty == Penalty.DNF) {
            return null;
        }
        int finalTime = timeMs;
        if (penalty == Penalty.PLUS_TWO) {
            finalTime += 2000;
        }
        return finalTime;
    }

    @Override
    public String toString() {
        return "Solve{id=" + id + ", round=" + round + ", competitor=" + competitor
                + ", attemptNumber=" + attemptNumber + ", timeMs=" + timeMs
                + ", penalty=" + penalty + "}";
    }
}
