package com.example.vis_reservation.data.entity;

public class SolveEntity {

    private long id;
    private RoundEntity round;
    private CompetitorEntity competitor;
    private int attemptNumber;
    private int timeMs;
    private String penalty;

    public SolveEntity() {
    }

    public SolveEntity(long id, RoundEntity round, CompetitorEntity competitor,
                       int attemptNumber, int timeMs, String penalty) {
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

    public String getPenalty() {
        return penalty;
    }

    public void setPenalty(String penalty) {
        this.penalty = penalty;
    }
}
