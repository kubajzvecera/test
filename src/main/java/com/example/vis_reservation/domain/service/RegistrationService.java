package com.example.vis_reservation.domain.service;

import com.example.vis_reservation.data.dao.IRegistrationDao;
import com.example.vis_reservation.data.unitofwork.IUnitOfWork;
import com.example.vis_reservation.data.unitofwork.IUnitOfWorkFactory;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Registration;
import com.example.vis_reservation.domain.RegistrationStatus;

import java.time.LocalDateTime;
import java.util.List;

public class RegistrationService {

    private final IRegistrationDao registrationDao;
    private final IUnitOfWorkFactory unitOfWorkFactory;

    public RegistrationService(IRegistrationDao registrationDao) {
        this(registrationDao, null);
    }

    public RegistrationService(IRegistrationDao registrationDao,
                               IUnitOfWorkFactory unitOfWorkFactory) {
        this.registrationDao = registrationDao;
        this.unitOfWorkFactory = unitOfWorkFactory;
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

        if (unitOfWorkFactory != null) {
            try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {
                Registration result = registerWithDao(
                        unitOfWork.createRegistrationDao(), competition, competitor);
                unitOfWork.commit();
                return result;
            }
        }
        return registerWithDao(registrationDao, competition, competitor);
    }

    private Registration registerWithDao(IRegistrationDao activeDao,
                                         Competition competition, Competitor competitor) {
        Registration existing = activeDao.findByCompetitionAndCompetitor(
                competition.getId(), competitor.getId());
        if (existing != null && existing.getStatus() != RegistrationStatus.CANCELLED) {
            throw new IllegalStateException("Soutěžící už je na soutěž registrován.");
        }

        long activeCount = activeDao.findByCompetitionId(competition.getId()).stream()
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
            activeDao.save(existing);
            return existing;
        }

        Registration registration = new Registration(
                nextId(activeDao),
                competition,
                competitor,
                LocalDateTime.now(),
                RegistrationStatus.PENDING,
                false
        );
        activeDao.save(registration);
        return registration;
    }

    public void confirmPayment(long registrationId) {
        if (unitOfWorkFactory != null) {
            try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {
                confirmPaymentWithDao(unitOfWork.createRegistrationDao(), registrationId);
                unitOfWork.commit();
                return;
            }
        }
        confirmPaymentWithDao(registrationDao, registrationId);
    }

    private void confirmPaymentWithDao(IRegistrationDao activeDao, long registrationId) {
        Registration registration = activeDao.findById(registrationId);
        if (registration == null) {
            throw new IllegalArgumentException("Registrace id=" + registrationId + " neexistuje.");
        }
        if (registration.getStatus() == RegistrationStatus.CANCELLED) {
            throw new IllegalStateException("Zrušenou registraci nelze potvrdit.");
        }
        registration.setPaid(true);
        registration.setStatus(RegistrationStatus.CONFIRMED);
        activeDao.save(registration);
    }

    public void cancel(long registrationId) {
        if (unitOfWorkFactory != null) {
            try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {
                cancelWithDao(unitOfWork.createRegistrationDao(), registrationId);
                unitOfWork.commit();
                return;
            }
        }
        cancelWithDao(registrationDao, registrationId);
    }

    private void cancelWithDao(IRegistrationDao activeDao, long registrationId) {
        Registration registration = activeDao.findById(registrationId);
        if (registration == null) {
            throw new IllegalArgumentException("Registrace id=" + registrationId + " neexistuje.");
        }
        registration.setStatus(RegistrationStatus.CANCELLED);
        activeDao.save(registration);
    }

    public long nextId() {
        return nextId(registrationDao);
    }

    private long nextId(IRegistrationDao activeDao) {
        return activeDao.findAll().stream()
                .mapToLong(Registration::getId)
                .max()
                .orElse(0L) + 1;
    }
}
