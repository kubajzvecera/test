package com.example.vis_reservation.domain.mapper;

import com.example.vis_reservation.data.entity.SolveEntity;
import com.example.vis_reservation.domain.Penalty;
import com.example.vis_reservation.domain.Solve;

public class SolveMapper {

    public static Solve toDomain(SolveEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Solve(
                entity.getId(),
                RoundMapper.toDomain(entity.getRound()),
                CompetitorMapper.toDomain(entity.getCompetitor()),
                entity.getAttemptNumber(),
                entity.getTimeMs(),
                parsePenalty(entity.getPenalty())
        );
    }

    public static SolveEntity toEntity(Solve domain) {
        if (domain == null) {
            return null;
        }
        return new SolveEntity(
                domain.getId(),
                RoundMapper.toEntity(domain.getRound()),
                CompetitorMapper.toEntity(domain.getCompetitor()),
                domain.getAttemptNumber(),
                domain.getTimeMs(),
                domain.getPenalty() != null ? domain.getPenalty().name() : Penalty.NONE.name()
        );
    }

    private static Penalty parsePenalty(String value) {
        if (value == null) {
            return Penalty.NONE;
        }
        try {
            return Penalty.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return Penalty.NONE;
        }
    }
}
