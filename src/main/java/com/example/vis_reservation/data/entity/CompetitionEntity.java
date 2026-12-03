package com.example.vis_reservation.data.entity;

import java.time.LocalDate;

public class CompetitionEntity {

    private long id;
    private String name;
    private String city;
    private LocalDate startDate;
    private int maxCapacity;
    private OrganizerEntity organizer;

    public CompetitionEntity() {
    }

    public CompetitionEntity(long id, String name, String city, LocalDate startDate,
                             int maxCapacity, OrganizerEntity organizer) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.startDate = startDate;
        this.maxCapacity = maxCapacity;
        this.organizer = organizer;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public OrganizerEntity getOrganizer() {
        return organizer;
    }

    public void setOrganizer(OrganizerEntity organizer) {
        this.organizer = organizer;
    }
}
