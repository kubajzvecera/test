package com.example.vis_reservation.domain;

public class User {

    private long id;
    private String username;
    private String password;
    private Role role;
    private Competitor competitor;

    public User() {
    }

    public User(long id, String username, String password, Role role, Competitor competitor) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.competitor = competitor;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Competitor getCompetitor() {
        return competitor;
    }

    public void setCompetitor(Competitor competitor) {
        this.competitor = competitor;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', role=" + role
                + ", competitor=" + competitor + "}";
    }
}
