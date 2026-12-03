module com.example.vis_reservation {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.h2database;

    opens com.example.vis_reservation.presentation to javafx.fxml;
    exports com.example.vis_reservation.presentation;

    exports com.example.vis_reservation.config;
    exports com.example.vis_reservation.data.connector;
    exports com.example.vis_reservation.data.csv;
    exports com.example.vis_reservation.data.dao;
    exports com.example.vis_reservation.data.db;
    exports com.example.vis_reservation.data.entity;
    exports com.example.vis_reservation.data.identitymap;
    exports com.example.vis_reservation.data.unitofwork;

    exports com.example.vis_reservation.domain;
    exports com.example.vis_reservation.domain.mapper;
    exports com.example.vis_reservation.domain.security;
    exports com.example.vis_reservation.domain.service;
}
