package com.example.vis_reservation.domain.mapper;

import com.example.vis_reservation.data.entity.CompetitionEntity;
import com.example.vis_reservation.domain.Competition;

public class CompetitionMapper {

    public static Competition toDomain(CompetitionEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Competition(
                entity.getId(),
                entity.getName(),
                entity.getCity(),
                entity.getStartDate(),
                entity.getMaxCapacity(),
                OrganizerMapper.toDomain(entity.getOrganizer())
        );
    }

    public static CompetitionEntity toEntity(Competition domain) {
        if (domain == null) {
            return null;
        }
        return new CompetitionEntity(
                domain.getId(),
                domain.getName(),
                domain.getCity(),
                domain.getStartDate(),
                domain.getMaxCapacity(),
                OrganizerMapper.toEntity(domain.getOrganizer())
        );
    }
}
