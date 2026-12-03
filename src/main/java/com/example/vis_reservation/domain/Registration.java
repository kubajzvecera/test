package com.example.vis_reservation.domain;

import java.time.LocalDateTime;

public class Registration {

    private long id;
    private Competition competition;
    private Competitor competitor;
    private LocalDateTime registrationDateTime;
    private RegistrationStatus status;
    private boolean paid;

    public Registration() {
    }

    public Registration(long id, Competition competition, Competitor competitor,
                        LocalDateTime registrationDateTime, RegistrationStatus status,
                        boolean paid) {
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

    public Competition getCompetition() {
        return competition;
    }

    public void setCompetition(Competition competition) {
        this.competition = competition;
    }

    public Competitor getCompetitor() {
        return competitor;
    }

    public void setCompetitor(Competitor competitor) {
        this.competitor = competitor;
    }

    public LocalDateTime getRegistrationDateTime() {
        return registrationDateTime;
    }

    public void setRegistrationDateTime(LocalDateTime registrationDateTime) {
        this.registrationDateTime = registrationDateTime;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public void setStatus(RegistrationStatus status) {
        this.status = status;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    @Override
    public String toString() {
        return "Registration{id=" + id + ", competition=" + competition
                + ", competitor=" + competitor + ", registrationDateTime="
                + registrationDateTime + ", status=" + status + ", paid=" + paid + "}";
    }
}
