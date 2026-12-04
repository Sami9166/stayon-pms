package com.stayon.pms.property.dto;

import com.stayon.pms.property.Property;

import java.time.LocalDateTime;

public record PropertyCreateResponse(
        Long id,
        String name,
        String address,
        LocalDateTime createdAt
) {
    public static PropertyCreateResponse from(Property property) {
        return new PropertyCreateResponse(property.id(), property.name(), property.address(), property.createdAt());
    }
}
