package com.stayon.pms.domain.roomtype.dto;

import com.stayon.pms.domain.roomtype.entity.RoomType;
import jakarta.validation.constraints.*;
import org.openapitools.jackson.nullable.JsonNullable;

import java.math.BigDecimal;
import java.util.stream.Stream;

public class RoomTypeUpdateRequest {
    @NotBlank @Size(max=255) private JsonNullable<String> name = JsonNullable.undefined();
    @NotNull @Min(value=1) private JsonNullable<Integer> roomCount = JsonNullable.undefined();
    @NotNull @Min(1) private JsonNullable<Integer> baseOccupancy = JsonNullable.undefined();
    @NotNull @Min(1) private JsonNullable<Integer> maxOccupancy = JsonNullable.undefined();
    @NotNull @Digits(integer=1, fraction=2) @DecimalMin("0.00") @DecimalMax("1.00") private JsonNullable<BigDecimal> overbookingRate = JsonNullable.undefined();

    public boolean isEmpty(){
        return Stream.of(name, roomCount, baseOccupancy, maxOccupancy, overbookingRate)
                .allMatch(JsonNullable::isUndefined);
    }

    public void setName(String name){ this.name = JsonNullable.of(name); }

    public void setRoomCount(Integer roomCount){ this.roomCount = JsonNullable.of(roomCount); }

    public void setBaseOccupancy(Integer baseOccupancy){ this.baseOccupancy = JsonNullable.of(baseOccupancy); }

    public void setMaxOccupancy(Integer maxOccupancy){ this.maxOccupancy = JsonNullable.of(maxOccupancy); }

    public void setOverbookingRate(BigDecimal overbookingRate){ this.overbookingRate = JsonNullable.of(overbookingRate); }

    public RoomType applyTo(RoomType existing){
        return RoomType.builder()
                .id(existing.id())
                .propertyId(existing.propertyId())
                .name(name.isPresent() ? name.get() : existing.name())
                .roomCount(roomCount.isPresent() ? roomCount.get() : existing.roomCount())
                .baseOccupancy((baseOccupancy.isPresent() ? baseOccupancy.get() : existing.baseOccupancy()))
                .maxOccupancy(maxOccupancy.isPresent() ? maxOccupancy.get() : existing.maxOccupancy())
                .overbookingRate(overbookingRate.isPresent() ? overbookingRate.get() : existing.overbookingRate())
                .build();
    }
}
