package com.stayon.pms.property;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record Property (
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
){}
