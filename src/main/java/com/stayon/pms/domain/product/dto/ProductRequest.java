package com.stayon.pms.domain.product.dto;

import com.stayon.pms.domain.product.entity.Product;
import com.stayon.pms.domain.product.type.ProductType;
import jakarta.validation.constraints.*;

import java.time.LocalTime;

public record ProductRequest(
        @NotBlank @Size(max=255) String name,
        @NotNull ProductType productType,
        @NotNull @Min(value=0) Integer priceWeekday,
        @NotNull @Min(value=0) Integer priceWeekend,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        @Min(value=30) Integer durationMinutes,
        LocalTime openTime,
        LocalTime closeTime,
        @NotNull Boolean onSale,
        @NotNull Boolean parking
) {
    public ProductRequest{
        if (onSale == null) {
            onSale = true;
        }
        if (parking == null) {
            parking = false;
        }
    }

    @AssertTrue(message= "체크인 시간은 30분 단위여야 합니다.")
    public boolean isCheckInTimeValid(){
        return checkInTime == null || (checkInTime.getMinute() % 30 == 0) && (checkInTime.getSecond() == 0);
    }

    @AssertTrue(message= "체크아웃 시간은 30분 단위여야 합니다.")
    public boolean isCheckOutTimeValid() {
        return checkOutTime == null || (checkOutTime.getMinute() % 30 == 0) && (checkOutTime.getSecond() == 0);
    }

    @AssertTrue(message="시작 시간은 30분 단위여야 합니다.")
    public boolean isOpenTimeValid(){
        return openTime == null || (openTime.getMinute() % 30 == 0) && (openTime.getSecond() == 0);
    }

    @AssertTrue(message="마감 시간은 30분 단위여야 합니다.")
    public boolean isCloseTimeValid(){
        return closeTime == null || (closeTime.getMinute() % 30 == 0) && (closeTime.getSecond() == 0);
    }

    @AssertTrue(message="이용 시간은 30분 단위여야 합니다")
    public boolean isDurationValid(){
        return durationMinutes == null || durationMinutes % 30 == 0;
    }

    public Product toProduct(Long roomTypeId){
        return Product.builder()
                .roomTypeId(roomTypeId)
                .name(name)
                .productType(productType)
                .priceWeekday(priceWeekday)
                .priceWeekend(priceWeekend)
                .checkInTime(checkInTime)
                .checkOutTime(checkOutTime)
                .durationMinutes(durationMinutes)
                .openTime(openTime)
                .closeTime(closeTime)
                .onSale(onSale)
                .parking(parking)
                .build();
    }
}
