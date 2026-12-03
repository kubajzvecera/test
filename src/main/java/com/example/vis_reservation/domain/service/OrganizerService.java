package com.example.vis_reservation.domain.service;

import com.example.vis_reservation.data.dao.IOrganizerDao;
import com.example.vis_reservation.domain.Organizer;

import java.util.List;

public class OrganizerService {

    private final IOrganizerDao organizerDao;

    public OrganizerService(IOrganizerDao organizerDao) {
        this.organizerDao = organizerDao;
    }

    public List<Organizer> getAllOrganizers() {
        return organizerDao.findAll();
    }

    public Organizer getById(long id) {
        return organizerDao.findById(id);
    }

    public void save(Organizer organizer) {
        if (organizer == null) {
            throw new IllegalArgumentException("Organizátor nesmí být prázdný.");
        }
        if (isBlank(organizer.getName())) {
            throw new IllegalArgumentException("Název organizátora je povinný.");
        }
        if (isBlank(organizer.getEmail())) {
            throw new IllegalArgumentException("E-mail organizátora je povinný.");
        }
        organizerDao.save(organizer);
    }

    public long nextId() {
        return organizerDao.findAll().stream()
                .mapToLong(Organizer::getId)
                .max()
                .orElse(0L) + 1;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
