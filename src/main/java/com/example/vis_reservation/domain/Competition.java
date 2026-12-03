package com.example.vis_reservation.domain;

import java.time.LocalDate;

public class Competition {

    private long id;
    private String name;
    private String city;
    private LocalDate startDate;
    private int maxCapacity;
    private Organizer organizer;

    public Competition() {
    }

    public Competition(long id, String name, String city, LocalDate startDate,
                       int maxCapacity, Organizer organizer) {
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

    public Organizer getOrganizer() {
        return organizer;
    }

    public void setOrganizer(Organizer organizer) {
        this.organizer = organizer;
    }

    @Override
    public String toString() {
        return "Competition{id=" + id + ", name='" + name + "', city='" + city
                + "', startDate=" + startDate + ", maxCapacity=" + maxCapacity
                + ", organizer=" + organizer + "}";
    }
}
