package com.example.vis_reservation.domain.mapper;

import com.example.vis_reservation.data.entity.UserEntity;
import com.example.vis_reservation.domain.Role;
import com.example.vis_reservation.domain.User;

public class UserMapper {

    public static User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        Role role = Role.COMPETITOR;
        if (entity.getRole() != null) {
            try {
                role = Role.valueOf(entity.getRole().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                role = Role.COMPETITOR;
            }
        }
        return new User(
                entity.getId(),
                entity.getUsername(),
                entity.getPassword(),
                role,
                CompetitorMapper.toDomain(entity.getCompetitor())
        );
    }

    public static UserEntity toEntity(User domain) {
        if (domain == null) {
            return null;
        }
        return new UserEntity(
                domain.getId(),
                domain.getUsername(),
                domain.getPassword(),
                domain.getRole() != null ? domain.getRole().name() : Role.COMPETITOR.name(),
                CompetitorMapper.toEntity(domain.getCompetitor())
        );
    }
}
