package com.stayon.pms.domain.roomtype.dto;

import com.stayon.pms.domain.roomtype.entity.RoomType;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.math.BigDecimal;

public record RoomTypeRequest(
        @NotBlank @Size(max=255) String name,
        @NotNull @Min(value=1) Integer roomCount,
        @NotNull @Min(value=1) Integer baseOccupancy,
        @NotNull @Min(value=1) Integer maxOccupancy,
        @Digits(integer=1, fraction=2) @DecimalMin("0.00") @DecimalMax("1.00") BigDecimal overbookingRate
){
    public RoomTypeRequest{
        if (overbookingRate == null) overbookingRate = new BigDecimal("0.10");
    }

    public RoomType toRoomType(Long propertyId){
        return RoomType.builder()
                .propertyId(propertyId)
                .name(name)
                .roomCount(roomCount)
                .baseOccupancy(baseOccupancy)
                .maxOccupancy(maxOccupancy)
                .overbookingRate(overbookingRate)
                .build();
    }
}
