package com.stayon.pms.domain.roomtype.dto;

import com.stayon.pms.domain.roomtype.entity.RoomType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record RoomTypeResponse(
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
    public static RoomTypeResponse from(RoomType roomType){
        return RoomTypeResponse.builder()
                .id(roomType.id())
                .propertyId(roomType.propertyId())
                .name(roomType.name())
                .roomCount(roomType.roomCount())
                .baseOccupancy(roomType.baseOccupancy())
                .maxOccupancy(roomType.maxOccupancy())
                .overbookingRate(roomType.overbookingRate())
                .createdAt(roomType.createdAt())
                .updatedAt(roomType.updatedAt())
                .build();
    }
}
