package com.stayon.pms.domain.inventory.entity;

import java.time.LocalDateTime;

public record Slot(
        Long roomTypeId,
        LocalDateTime slotStart,
        int sold
) {}
