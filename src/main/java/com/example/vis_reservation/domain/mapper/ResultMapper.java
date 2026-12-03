package com.example.vis_reservation.domain.mapper;

import com.example.vis_reservation.data.entity.ResultEntity;
import com.example.vis_reservation.domain.Result;

public class ResultMapper {

    public static Result toDomain(ResultEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Result(
                entity.getId(),
                RoundMapper.toDomain(entity.getRound()),
                CompetitorMapper.toDomain(entity.getCompetitor()),
                entity.getAverageTimeMs(),
                entity.getBestTimeMs(),
                entity.getRank()
        );
    }

    public static ResultEntity toEntity(Result domain) {
        if (domain == null) {
            return null;
        }
        return new ResultEntity(
                domain.getId(),
                RoundMapper.toEntity(domain.getRound()),
                CompetitorMapper.toEntity(domain.getCompetitor()),
                domain.getAverageTimeMs(),
                domain.getBestTimeMs(),
                domain.getRank()
        );
    }
}
