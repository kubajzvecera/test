package com.example.vis_reservation.data.entity;

import java.time.LocalDateTime;

public class RegistrationEntity {

    private long id;
    private CompetitionEntity competition;
    private CompetitorEntity competitor;
    private LocalDateTime registrationDateTime;
    private String status;
    private boolean paid;

    public RegistrationEntity() {
    }

    public RegistrationEntity(long id, CompetitionEntity competition, CompetitorEntity competitor,
                              LocalDateTime registrationDateTime, String status, boolean paid) {
        this.id = id;
        this.competition = competition;
        this.competitor = competitor;
        this.registrationDateTime = registrationDateTime;
        this.status = status;
        this.paid = paid;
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

    public CompetitorEntity getCompetitor() {
        return competitor;
    }

    public void setCompetitor(CompetitorEntity competitor) {
        this.competitor = competitor;
    }

    public LocalDateTime getRegistrationDateTime() {
        return registrationDateTime;
    }

    public void setRegistrationDateTime(LocalDateTime registrationDateTime) {
        this.registrationDateTime = registrationDateTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }
}
