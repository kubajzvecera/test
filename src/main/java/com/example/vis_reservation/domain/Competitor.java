package com.example.vis_reservation.domain;

import java.time.LocalDate;

public class Competitor {

    private long id;
    private String wcaId;
    private String firstName;
    private String lastName;
    private String nationality;
    private LocalDate birthDate;

    public Competitor() {
    }

    public Competitor(long id, String wcaId, String firstName, String lastName,
                      String nationality, LocalDate birthDate) {
        this.id = id;
        this.wcaId = wcaId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationality = nationality;
        this.birthDate = birthDate;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getWcaId() {
        return wcaId;
    }

    public void setWcaId(String wcaId) {
        this.wcaId = wcaId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return "Competitor{id=" + id + ", wcaId='" + wcaId + "', name='" + getFullName()
                + "', nationality='" + nationality + "', birthDate=" + birthDate + "}";
    }
}
