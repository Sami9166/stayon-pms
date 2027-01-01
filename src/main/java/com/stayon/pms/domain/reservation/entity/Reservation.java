package com.stayon.pms.domain.reservation.entity;

import com.stayon.pms.domain.reservation.type.ReservationStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record Reservation(
        Long id,
        Long productId,
        Long roomTypeId,
        int quantity,
        int guestCount,
        ReservationStatus status,
        LocalDateTime startAt,
        LocalDateTime endAt,
        LocalDateTime occupiedUntil,
        int totalPrice,
        LocalDateTime holdExpiresAt,
        String guestName,
        String guestPhone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public boolean isHoldExpired(LocalDateTime now){
        return now.isAfter(holdExpiresAt);
    }
}
