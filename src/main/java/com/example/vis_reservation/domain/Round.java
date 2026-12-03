package com.example.vis_reservation.domain;

public class Round {

    private long id;
    private Competition competition;
    private Category category;
    private RoundType roundType;
    private int timeLimitMs;
    private int numAdvancing;

    public Round() {
    }

    public Round(long id, Competition competition, Category category,
                 RoundType roundType, int timeLimitMs, int numAdvancing) {
        this.id = id;
        this.competition = competition;
        this.category = category;
        this.roundType = roundType;
        this.timeLimitMs = timeLimitMs;
        this.numAdvancing = numAdvancing;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Competition getCompetition() {
        return competition;
    }

    public void setCompetition(Competition competition) {
        this.competition = competition;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public RoundType getRoundType() {
        return roundType;
    }

    public void setRoundType(RoundType roundType) {
        this.roundType = roundType;
    }

    public int getTimeLimitMs() {
        return timeLimitMs;
    }

    public void setTimeLimitMs(int timeLimitMs) {
        this.timeLimitMs = timeLimitMs;
    }

    public int getNumAdvancing() {
        return numAdvancing;
    }

    public void setNumAdvancing(int numAdvancing) {
        this.numAdvancing = numAdvancing;
    }

    @Override
    public String toString() {
        return "Round{id=" + id + ", competition=" + competition + ", category="
                + category + ", roundType=" + roundType + ", timeLimitMs="
                + timeLimitMs + ", numAdvancing=" + numAdvancing + "}";
    }
}
