package com.stayon.pms.domain.product.dto;

import com.stayon.pms.domain.product.entity.Product;
import com.stayon.pms.domain.product.type.ProductType;
import jakarta.validation.constraints.*;
import org.openapitools.jackson.nullable.JsonNullable;

import java.time.LocalTime;
import java.util.stream.Stream;

public class ProductUpdateRequest{
    @NotBlank @Size(max=255) private JsonNullable<String> name = JsonNullable.undefined();
    @NotNull private JsonNullable<ProductType> productType = JsonNullable.undefined();
    @NotNull @Min(value=0) private JsonNullable<Integer> priceWeekday = JsonNullable.undefined();
    @NotNull @Min(value=0) private JsonNullable<Integer> priceWeekend = JsonNullable.undefined();
    private JsonNullable<LocalTime> checkInTime = JsonNullable.undefined();
    private JsonNullable<LocalTime> checkOutTime = JsonNullable.undefined();
    @Min(value=30) private JsonNullable<Integer> durationMinutes = JsonNullable.undefined();
    private JsonNullable<LocalTime> openTime = JsonNullable.undefined();
    private JsonNullable<LocalTime> closeTime = JsonNullable.undefined();
    @NotNull private JsonNullable<Boolean> onSale = JsonNullable.undefined();
    @NotNull private JsonNullable<Boolean> parking = JsonNullable.undefined();

    public boolean isEmpty(){
        return Stream.of(name, productType, priceWeekday, priceWeekend, checkInTime, checkOutTime, durationMinutes, openTime, closeTime, onSale, parking)
                .allMatch(JsonNullable::isUndefined);
    }

    @AssertTrue(message="체크인 시간은 30분 단위여야 합니다.")
    public boolean isCheckInTimeValid(){
        return !checkInTime.isNonNull() || (checkInTime.get().getMinute() % 30 == 0) && (checkInTime.get().getSecond() == 0);
    }

    @AssertTrue(message="체크아웃 시간은 30분 단위여야 합니다.")
    public boolean isCheckOutTimeValid(){
        return !checkOutTime.isNonNull() || (checkOutTime.get().getMinute() % 30 == 0) && (checkOutTime.get().getSecond() == 0);
    }

    @AssertTrue(message="시작 시간은 30분 단위여야 합니다.")
    public boolean isOpenTimeValid(){
        return !openTime.isNonNull() || (openTime.get().getMinute() % 30 == 0) && (openTime.get().getSecond() == 0);
    }

    @AssertTrue(message="마감 시간은 30분 단위여야 합니다.")
    public boolean isCloseTimeValid(){
        return !closeTime.isNonNull() || (closeTime.get().getMinute() % 30 == 0) && (closeTime.get().getSecond() == 0);
    }

    @AssertTrue(message="이용 시간은 30분 단위여야 합니다.")
    public boolean isDurationValid(){
        return !durationMinutes.isNonNull() || (durationMinutes.get() % 30 == 0);
    }

    public void setName(String name){
        this.name = JsonNullable.of(name);
    }

    public void setProductType(ProductType productType){
        this.productType = JsonNullable.of(productType);
    }

    public void setPriceWeekday(Integer priceWeekday){
        this.priceWeekday = JsonNullable.of(priceWeekday);
    }

    public void setPriceWeekend(Integer priceWeekend){
        this.priceWeekend = JsonNullable.of(priceWeekend);
    }

    public void setCheckInTime(LocalTime checkInTime){
        this.checkInTime = JsonNullable.of(checkInTime);
    }

    public void setCheckOutTime(LocalTime checkOutTime){
        this.checkOutTime = JsonNullable.of(checkOutTime);
    }

    public void setDurationMinutes(Integer durationMinutes){
        this.durationMinutes = JsonNullable.of(durationMinutes);
    }

    public void setOpenTime(LocalTime openTime){
        this.openTime = JsonNullable.of(openTime);
    }

    public void setCloseTime(LocalTime closeTime){
        this.closeTime = JsonNullable.of(closeTime);
    }

    public void setOnSale(Boolean onSale){
        this.onSale = JsonNullable.of(onSale);
    }

    public void setParking(Boolean parking){
        this.parking = JsonNullable.of(parking);
    }

    public Product applyTo(Product existing){
        return Product.builder()
                .id(existing.id())
                .roomTypeId(existing.roomTypeId())
                .name(name.isPresent() ? name.get() : existing.name())
                .productType(productType.isPresent() ? productType.get() : existing.productType())
                .priceWeekday(priceWeekday.isPresent() ? priceWeekday.get() : existing.priceWeekday())
                .priceWeekend(priceWeekend.isPresent() ? priceWeekend.get() : existing.priceWeekend())
                .checkInTime(checkInTime.isPresent() ? checkInTime.get() : existing.checkInTime())
                .checkOutTime(checkOutTime.isPresent() ? checkOutTime.get() : existing.checkOutTime())
                .durationMinutes(durationMinutes.isPresent() ? durationMinutes.get() : existing.durationMinutes())
                .openTime(openTime.isPresent() ? openTime.get() : existing.openTime())
                .closeTime(closeTime.isPresent() ? closeTime.get() : existing.closeTime())
                .onSale(onSale.isPresent() ? onSale.get() : existing.onSale())
                .parking(parking.isPresent() ? parking.get() : existing.parking())
                .build();
    }
}
