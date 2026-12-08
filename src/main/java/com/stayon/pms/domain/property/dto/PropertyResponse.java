package com.stayon.pms.domain.property.dto;

import com.stayon.pms.domain.property.entity.Property;
import com.stayon.pms.domain.property.type.PropertyType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
        return new PropertyResponse(p.id(), p.name(), p.address(), p.phone(), p.description(), p.propertyType(), p.cleaningMinutes(), p.holdMinutes(), p.penaltyRate(), p.createdAt(), p.updatedAt());
    }
}
