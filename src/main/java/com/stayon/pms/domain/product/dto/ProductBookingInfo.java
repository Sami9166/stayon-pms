package com.stayon.pms.domain.product.dto;

import com.stayon.pms.domain.product.type.ProductType;
import com.stayon.pms.global.exception.CustomException;
import com.stayon.pms.global.exception.ErrorCode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;

public record ProductBookingInfo(
        Long roomTypeId,
        ProductType productType,
        int priceWeekday,
        int priceWeekend,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        Integer durationMinutes,
        LocalTime openTime,
        LocalTime closeTime,
        boolean onSale,
        int cleaningMinutes,
        int holdMinutes,
        int roomCount,
        BigDecimal overbookingRate,
        int maxOccupancy
) {
    public int getLimit(){
        if (productType == ProductType.DAY_USE){
            return roomCount();
        }
        else if (productType == ProductType.STAY){
            return BigDecimal.valueOf(roomCount())
                    .multiply(overbookingRate().add(BigDecimal.ONE))
                    .setScale(0, RoundingMode.CEILING)
                    .intValue();
        }
        throw new CustomException(ErrorCode.INTERNAL_ERROR);
    }
}
