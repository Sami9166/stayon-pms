package com.stayon.pms.domain.inventory.dto;

import com.stayon.pms.domain.inventory.entity.Slot;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record SlotResponse(
        LocalDateTime slotStart,
        int remaining
) {
    public static SlotResponse from(Slot slot, int limit){
        int remaining = limit - slot.sold();
        return SlotResponse.builder()
                .slotStart(slot.slotStart())
                .remaining(remaining)
                .build();
    }
}
