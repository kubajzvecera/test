package com.example.vis_reservation.data.entity;

public class CategoryEntity {

    private long id;
    private String name;
    private String format;

    public CategoryEntity() {
    }

    public CategoryEntity(long id, String name, String format) {
        this.id = id;
        this.name = name;
        this.format = format;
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

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }
}
