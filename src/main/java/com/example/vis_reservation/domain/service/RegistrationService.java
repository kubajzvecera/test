package com.example.vis_reservation.domain.service;

import com.example.vis_reservation.data.dao.IRegistrationDao;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Registration;
import com.example.vis_reservation.domain.RegistrationStatus;

import java.time.LocalDateTime;
import java.util.List;

public class RegistrationService {

    private final IRegistrationDao registrationDao;

    public RegistrationService(IRegistrationDao registrationDao) {
        this.registrationDao = registrationDao;
    }

    public List<Registration> getAllRegistrations() {
        return registrationDao.findAll();
    }

    public List<Registration> getByCompetition(long competitionId) {
        return registrationDao.findByCompetitionId(competitionId);
    }

    public List<Registration> getByCompetitor(long competitorId) {
        return registrationDao.findByCompetitorId(competitorId);
    }

    public Registration getById(long id) {
        return registrationDao.findById(id);
    }

    public Registration register(Competition competition, Competitor competitor) {
        if (competition == null || competitor == null) {
            throw new IllegalArgumentException("Soutěž i soutěžící musí být vyplněni.");
        }

        Registration existing = registrationDao.findByCompetitionAndCompetitor(
                competition.getId(), competitor.getId());
        if (existing != null && existing.getStatus() != RegistrationStatus.CANCELLED) {
            throw new IllegalStateException("Soutěžící už je na soutěž registrován.");
        }

        long activeCount = registrationDao.findByCompetitionId(competition.getId()).stream()
                .filter(r -> r.getStatus() != RegistrationStatus.CANCELLED)
                .count();
        if (activeCount >= competition.getMaxCapacity()) {
            throw new IllegalStateException("Soutěž je plná (kapacita "
                    + competition.getMaxCapacity() + ").");
        }

        if (existing != null) {
            // Zrušenou registraci znovu aktivujeme, aby zůstala unikátní
            // dvojice (soutěž, soutěžící).
            existing.setRegistrationDateTime(LocalDateTime.now());
            existing.setStatus(RegistrationStatus.PENDING);
            existing.setPaid(false);
            registrationDao.save(existing);
            return existing;
        }

        Registration registration = new Registration(
                nextId(),
                competition,
                competitor,
                LocalDateTime.now(),
                RegistrationStatus.PENDING,
                false
        );
        registrationDao.save(registration);
        return registration;
    }

    public void confirmPayment(long registrationId) {
        Registration registration = registrationDao.findById(registrationId);
        if (registration == null) {
            throw new IllegalArgumentException("Registrace id=" + registrationId + " neexistuje.");
        }
        if (registration.getStatus() == RegistrationStatus.CANCELLED) {
            throw new IllegalStateException("Zrušenou registraci nelze potvrdit.");
        }
        registration.setPaid(true);
        registration.setStatus(RegistrationStatus.CONFIRMED);
        registrationDao.save(registration);
    }

    public void cancel(long registrationId) {
        Registration registration = registrationDao.findById(registrationId);
        if (registration == null) {
            throw new IllegalArgumentException("Registrace id=" + registrationId + " neexistuje.");
        }
        registration.setStatus(RegistrationStatus.CANCELLED);
        registrationDao.save(registration);
    }

    public long nextId() {
        return registrationDao.findAll().stream()
                .mapToLong(Registration::getId)
                .max()
                .orElse(0L) + 1;
    }
}
