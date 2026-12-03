package com.example.vis_reservation.domain;

public class Organizer {

    private long id;
    private String name;
    private String email;
    private String phone;

    public Organizer() {
    }

    public Organizer(long id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String toString() {
        return "Organizer{id=" + id + ", name='" + name + "', email='" + email
                + "', phone='" + phone + "'}";
    }
}
