package com.stayon.pms.domain.property.dto;

import com.stayon.pms.domain.property.entity.Property;
import com.stayon.pms.domain.property.type.PropertyType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record PropertyResponse(
        Long id,
        String name,
        String address,
        String phone,
        String description,
        PropertyType propertyType,
        int cleaningMinutes,
        int holdMinutes,
        BigDecimal penaltyRate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
){
    public static PropertyResponse from(Property p){
        return PropertyResponse.builder()
                .id(p.id())
                .name(p.name())
                .address(p.address())
                .phone(p.phone())
                .description(p.description())
                .propertyType(p.propertyType())
                .cleaningMinutes(p.cleaningMinutes())
                .holdMinutes(p.holdMinutes())
                .penaltyRate(p.penaltyRate())
                .createdAt(p.createdAt())
                .updatedAt(p.updatedAt())
                .build();
    }
}
