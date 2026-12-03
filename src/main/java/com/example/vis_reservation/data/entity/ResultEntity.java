package com.example.vis_reservation.data.entity;

public class ResultEntity {

    private long id;
    private RoundEntity round;
    private CompetitorEntity competitor;
    private Integer averageTimeMs;
    private Integer bestTimeMs;
    private Integer rank;

    public ResultEntity() {
    }

    public ResultEntity(long id, RoundEntity round, CompetitorEntity competitor,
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

    public RoundEntity getRound() {
        return round;
    }

    public void setRound(RoundEntity round) {
        this.round = round;
    }

    public CompetitorEntity getCompetitor() {
        return competitor;
    }

    public void setCompetitor(CompetitorEntity competitor) {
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
}
