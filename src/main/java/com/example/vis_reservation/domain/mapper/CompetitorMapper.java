package com.example.vis_reservation.domain.mapper;

import com.example.vis_reservation.data.entity.CompetitorEntity;
import com.example.vis_reservation.domain.Competitor;

public class CompetitorMapper {

    public static Competitor toDomain(CompetitorEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Competitor(
                entity.getId(),
                entity.getWcaId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getNationality(),
                entity.getBirthDate()
        );
    }

    public static CompetitorEntity toEntity(Competitor domain) {
        if (domain == null) {
            return null;
        }
        return new CompetitorEntity(
                domain.getId(),
                domain.getWcaId(),
                domain.getFirstName(),
                domain.getLastName(),
                domain.getNationality(),
                domain.getBirthDate()
        );
    }
}
