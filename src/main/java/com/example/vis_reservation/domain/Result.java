package com.example.vis_reservation.domain;

public class Result {

    private long id;
    private Round round;
    private Competitor competitor;
    private Integer averageTimeMs;
    private Integer bestTimeMs;
    private Integer rank;

    public Result() {
    }

    public Result(long id, Round round, Competitor competitor,
                  Integer averageTimeMs, Integer bestTimeMs, Integer rank) {
        this.id = id;
        this.round = round;
        this.competitor = competitor;
        this.averageTimeMs = averageTimeMs;
        this.bestTimeMs = bestTimeMs;
        this.rank = rank;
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

    public Integer getAverageTimeMs() {
        return averageTimeMs;
    }

    public void setAverageTimeMs(Integer averageTimeMs) {
        this.averageTimeMs = averageTimeMs;
    }

    public Integer getBestTimeMs() {
        return bestTimeMs;
    }

    public void setBestTimeMs(Integer bestTimeMs) {
        this.bestTimeMs = bestTimeMs;
    }

    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }

    @Override
    public String toString() {
        return "Result{id=" + id + ", round=" + round + ", competitor=" + competitor
                + ", averageTimeMs=" + averageTimeMs + ", bestTimeMs=" + bestTimeMs
                + ", rank=" + rank + "}";
    }
}
