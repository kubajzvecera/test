package com.example.vis_reservation.domain.mapper;

import com.example.vis_reservation.data.entity.CategoryEntity;
import com.example.vis_reservation.domain.Category;

public class CategoryMapper {

    public static Category toDomain(CategoryEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Category(
                entity.getId(),
                entity.getName(),
                entity.getFormat()
        );
    }

    public static CategoryEntity toEntity(Category domain) {
        if (domain == null) {
            return null;
        }
        return new CategoryEntity(
                domain.getId(),
                domain.getName(),
                domain.getFormat()
        );
    }
}
