package com.stayon.pms.domain.product.entity;

import com.stayon.pms.domain.product.type.ProductType;
import lombok.Builder;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Builder
public record Product(
        Long id,
        Long roomTypeId,
        String name,
        ProductType productType,
        int priceWeekday,
        int priceWeekend,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        Integer durationMinutes,
        LocalTime openTime,
        LocalTime closeTime,
        boolean onSale,
        boolean parking,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
){
    public boolean hasRequiredTimes(){
        if (productType == ProductType.DAY_USE){
            return (durationMinutes != null) && (openTime != null) && (closeTime != null);
        }
        else if (productType == ProductType.STAY){
            return (checkInTime != null) && (checkOutTime != null);
        }
        return false;
    }

    public boolean fitsOpenHours(){
        if (productType == ProductType.DAY_USE){
            return openTime.toSecondOfDay() / 60 + durationMinutes <= closeTime.toSecondOfDay() / 60;
        }
        return true;
    }
}
