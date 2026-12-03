package com.example.vis_reservation.domain.mapper;

import com.example.vis_reservation.data.entity.RoundEntity;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.RoundType;

public class RoundMapper {

    public static Round toDomain(RoundEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Round(
                entity.getId(),
                CompetitionMapper.toDomain(entity.getCompetition()),
                CategoryMapper.toDomain(entity.getCategory()),
                parseRoundType(entity.getRoundType()),
                entity.getTimeLimitMs(),
                entity.getNumAdvancing()
        );
    }

    public static RoundEntity toEntity(Round domain) {
        if (domain == null) {
            return null;
        }
        return new RoundEntity(
                domain.getId(),
                CompetitionMapper.toEntity(domain.getCompetition()),
                CategoryMapper.toEntity(domain.getCategory()),
                domain.getRoundType() != null ? domain.getRoundType().name() : RoundType.FIRST.name(),
                domain.getTimeLimitMs(),
                domain.getNumAdvancing()
        );
    }

    private static RoundType parseRoundType(String value) {
        if (value == null) {
            return RoundType.FIRST;
        }
        try {
            return RoundType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return RoundType.FIRST;
        }
    }
}
