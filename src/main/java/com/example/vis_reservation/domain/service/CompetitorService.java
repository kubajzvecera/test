package com.example.vis_reservation.domain.service;

import com.example.vis_reservation.data.dao.ICompetitorDao;
import com.example.vis_reservation.domain.Competitor;

import java.util.List;

public class CompetitorService {

    private final ICompetitorDao competitorDao;

    public CompetitorService(ICompetitorDao competitorDao) {
        this.competitorDao = competitorDao;
    }

    public List<Competitor> getAllCompetitors() {
        return competitorDao.findAll();
    }

    public Competitor getById(long id) {
        return competitorDao.findById(id);
    }

    public Competitor getByWcaId(String wcaId) {
        return competitorDao.findByWcaId(wcaId);
    }

    public void save(Competitor competitor) {
        validate(competitor);
        if (competitor.getWcaId() != null && !competitor.getWcaId().isBlank()) {
            Competitor existing = competitorDao.findByWcaId(competitor.getWcaId().trim());
            if (existing != null && existing.getId() != competitor.getId()) {
                throw new IllegalArgumentException(
                        "Soutěžící s WCA ID " + competitor.getWcaId() + " už existuje.");
            }
        }
        competitorDao.save(competitor);
    }

    public long nextId() {
        return competitorDao.findAll().stream()
                .mapToLong(Competitor::getId)
                .max()
                .orElse(0L) + 1;
    }

    private void validate(Competitor competitor) {
        if (competitor == null) {
            throw new IllegalArgumentException("Soutěžící nesmí být prázdný.");
        }
        if (isBlank(competitor.getFirstName()) || isBlank(competitor.getLastName())) {
            throw new IllegalArgumentException("Jméno a příjmení jsou povinné.");
        }
        if (isBlank(competitor.getNationality())) {
            throw new IllegalArgumentException("Národnost je povinná.");
        }
        if (competitor.getBirthDate() == null) {
            throw new IllegalArgumentException("Datum narození je povinné.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
