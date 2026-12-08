package com.stayon.pms.domain.property.dto;

import com.stayon.pms.domain.property.entity.Property;
import com.stayon.pms.domain.property.type.PropertyType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PropertyRequest(
        @NotBlank @Size(max=255) String name,
        @NotBlank @Size(max=255)  String address,
        @Size(max=255) String phone,
        String description,
        @NotNull PropertyType propertyType,
        @NotNull @Min(0) Integer cleaningMinutes,
        @NotNull @Min(1) Integer holdMinutes,
        @NotNull @Digits(integer=1, fraction=2) @DecimalMin("0.00") @DecimalMax("1.00") BigDecimal penaltyRate
) {
    public Property toProperty() {
        return Property.builder()
                .name(name)
                .address(address)
                .phone(phone)
                .description(description)
                .propertyType(propertyType)
                .cleaningMinutes(cleaningMinutes)
                .holdMinutes(holdMinutes)
                .penaltyRate(penaltyRate)
                .build();
    }

    @AssertTrue(message= "청소 시간은 30분 단위여야 합니다.")
    public boolean isCleaningMinutesValid() {
        return cleaningMinutes == null || cleaningMinutes % 30 == 0;
    }
}
