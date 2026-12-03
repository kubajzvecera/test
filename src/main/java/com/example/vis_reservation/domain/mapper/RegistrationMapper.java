package com.example.vis_reservation.domain.mapper;

import com.example.vis_reservation.data.entity.RegistrationEntity;
import com.example.vis_reservation.domain.Registration;
import com.example.vis_reservation.domain.RegistrationStatus;

public class RegistrationMapper {

    public static Registration toDomain(RegistrationEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Registration(
                entity.getId(),
                CompetitionMapper.toDomain(entity.getCompetition()),
                CompetitorMapper.toDomain(entity.getCompetitor()),
                entity.getRegistrationDateTime(),
                parseStatus(entity.getStatus()),
                entity.isPaid()
        );
    }

    public static RegistrationEntity toEntity(Registration domain) {
        if (domain == null) {
            return null;
        }
        return new RegistrationEntity(
                domain.getId(),
                CompetitionMapper.toEntity(domain.getCompetition()),
                CompetitorMapper.toEntity(domain.getCompetitor()),
                domain.getRegistrationDateTime(),
                domain.getStatus() != null ? domain.getStatus().name() : RegistrationStatus.PENDING.name(),
                domain.isPaid()
        );
    }

    private static RegistrationStatus parseStatus(String value) {
        if (value == null) {
            return RegistrationStatus.PENDING;
        }
        try {
            return RegistrationStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return RegistrationStatus.PENDING;
        }
    }
}
