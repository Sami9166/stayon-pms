package com.stayon.pms.domain.property.dto;

import com.stayon.pms.domain.property.entity.Property;
import com.stayon.pms.domain.property.type.PropertyType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import org.openapitools.jackson.nullable.JsonNullable;

import java.math.BigDecimal;
import java.util.stream.Stream;

public class PropertyUpdateRequest{
    @NotBlank @Size(max=255) private JsonNullable<String> name = JsonNullable.undefined();
    @NotBlank @Size(max=255) private JsonNullable<String> address = JsonNullable.undefined();
    @Size(max=255) private JsonNullable<String> phone = JsonNullable.undefined();
    private JsonNullable<String> description = JsonNullable.undefined();
    @NotNull private JsonNullable<PropertyType> propertyType = JsonNullable.undefined();
    @NotNull @Min(0) private JsonNullable<Integer> cleaningMinutes = JsonNullable.undefined();
    @NotNull @Min(1) private JsonNullable<Integer> holdMinutes = JsonNullable.undefined();
    @NotNull @Digits(integer=1, fraction=2) @DecimalMin("0.00") @DecimalMax("1.00") private JsonNullable<BigDecimal> penaltyRate = JsonNullable.undefined();

    public boolean isEmpty(){
        return Stream.of(name, address, phone, description, propertyType, cleaningMinutes, holdMinutes, penaltyRate)
                .allMatch(JsonNullable::isUndefined);
    }

    @AssertTrue(message="cleaningMinutes는 30분 단위여야 합니다.")
    public boolean isCleaningMinutesValid(){
        return !cleaningMinutes.isNonNull() || cleaningMinutes.get() % 30 == 0;
    }

    public void setName(String name){
        this.name = JsonNullable.of(name);
    }

    public void setAddress(String address){
        this.address = JsonNullable.of(address);
    }

    public void setPhone(String phone){
        this.phone = JsonNullable.of(phone);
    }

    public void setDescription(String description){
        this.description = JsonNullable.of(description);
    }

    public void setPropertyType(PropertyType propertyType){
        this.propertyType = JsonNullable.of(propertyType);
    }

    public void setCleaningMinutes(Integer cleaningMinutes){
        this.cleaningMinutes = JsonNullable.of(cleaningMinutes);
    }

    public void setHoldMinutes(Integer holdMinutes){
        this.holdMinutes = JsonNullable.of(holdMinutes);
    }

    public void setPenaltyRate(BigDecimal penaltyRate){
        this.penaltyRate = JsonNullable.of(penaltyRate);
    }

    public Property applyTo(Property existing){
        return Property.builder()
                .id(existing.id())
                .name(name.isPresent() ? name.get() : existing.name())
                .address(address.isPresent() ? address.get() : existing.address())
                .phone(phone.isPresent() ? phone.get() : existing.phone())
                .description(description.isPresent() ? description.get() : existing.description())
                .propertyType(propertyType.isPresent() ? propertyType.get() : existing.propertyType())
                .cleaningMinutes(cleaningMinutes.isPresent() ? cleaningMinutes.get() : existing.cleaningMinutes())
                .holdMinutes((holdMinutes.isPresent() ? holdMinutes.get() : existing.holdMinutes()))
                .penaltyRate(penaltyRate.isPresent() ? penaltyRate.get() : existing.penaltyRate())
                .build();
    }
}
