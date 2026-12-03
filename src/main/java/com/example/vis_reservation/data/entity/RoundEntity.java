package com.example.vis_reservation.data.entity;

public class RoundEntity {

    private long id;
    private CompetitionEntity competition;
    private CategoryEntity category;
    private String roundType;
    private int timeLimitMs;
    private int numAdvancing;

    public RoundEntity() {
    }

    public RoundEntity(long id, CompetitionEntity competition, CategoryEntity category,
                       String roundType, int timeLimitMs, int numAdvancing) {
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

    public CompetitionEntity getCompetition() {
        return competition;
    }

    public void setCompetition(CompetitionEntity competition) {
        this.competition = competition;
    }

    public CategoryEntity getCategory() {
        return category;
    }

    public void setCategory(CategoryEntity category) {
        this.category = category;
    }

    public String getRoundType() {
        return roundType;
    }

    public void setRoundType(String roundType) {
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
}
