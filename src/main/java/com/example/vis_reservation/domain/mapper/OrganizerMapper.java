package com.example.vis_reservation.domain.mapper;

import com.example.vis_reservation.data.entity.OrganizerEntity;
import com.example.vis_reservation.domain.Organizer;

public class OrganizerMapper {

    public static Organizer toDomain(OrganizerEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Organizer(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getPhone()
        );
    }

    public static OrganizerEntity toEntity(Organizer domain) {
        if (domain == null) {
            return null;
        }
        return new OrganizerEntity(
                domain.getId(),
                domain.getName(),
                domain.getEmail(),
                domain.getPhone()
        );
    }
}
