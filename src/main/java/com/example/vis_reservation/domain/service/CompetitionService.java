package com.example.vis_reservation.domain.service;

import com.example.vis_reservation.data.dao.ICompetitionDao;
import com.example.vis_reservation.domain.Competition;

import java.util.List;

public class CompetitionService {

    private final ICompetitionDao competitionDao;

    public CompetitionService(ICompetitionDao competitionDao) {
        this.competitionDao = competitionDao;
    }

    public List<Competition> getAllCompetitions() {
        return competitionDao.findAll();
    }

    public Competition getById(long id) {
        return competitionDao.findById(id);
    }

    public void save(Competition competition) {
        validate(competition);
        competitionDao.save(competition);
    }

    public long nextId() {
        return competitionDao.findAll().stream()
                .mapToLong(Competition::getId)
                .max()
                .orElse(0L) + 1;
    }

    private void validate(Competition competition) {
        if (competition == null) {
            throw new IllegalArgumentException("Soutěž nesmí být prázdná.");
        }
        if (isBlank(competition.getName())) {
            throw new IllegalArgumentException("Název soutěže je povinný.");
        }
        if (isBlank(competition.getCity())) {
            throw new IllegalArgumentException("Město je povinné.");
        }
        if (competition.getStartDate() == null) {
            throw new IllegalArgumentException("Datum soutěže je povinné.");
        }
        if (competition.getMaxCapacity() <= 0) {
            throw new IllegalArgumentException("Kapacita musí být kladné číslo.");
        }
        if (competition.getOrganizer() == null) {
            throw new IllegalArgumentException("Soutěž musí mít organizátora.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
