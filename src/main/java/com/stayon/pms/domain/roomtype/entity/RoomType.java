package com.stayon.pms.domain.roomtype.entity;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record RoomType(
        Long id,
        Long propertyId,
        String name,
        int roomCount,
        int baseOccupancy,
        int maxOccupancy,
        BigDecimal overbookingRate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public boolean isOccupancyValid(){
        return baseOccupancy <= maxOccupancy;
    }
}
