package com.stayon.pms.domain.reservation.dto;

import com.stayon.pms.domain.reservation.entity.Reservation;
import com.stayon.pms.domain.reservation.type.ReservationStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ReservationResponse(
        Long id,
        Long productId,
        int guestCount,
        int quantity,
        ReservationStatus status,
        LocalDateTime startAt,
        LocalDateTime endAt,
        int totalPrice,
        LocalDateTime holdExpiresAt,
        String guestName,
        String guestPhone,
        LocalDateTime createdAt
) {
    public static ReservationResponse from(Reservation reservation){
        return ReservationResponse.builder()
                .id(reservation.id())
                .productId(reservation.productId())
                .guestCount(reservation.guestCount())
                .quantity(reservation.quantity())
                .status(reservation.status())
                .startAt(reservation.startAt())
                .endAt(reservation.endAt())
                .totalPrice(reservation.totalPrice())
                .holdExpiresAt(reservation.holdExpiresAt())
                .guestName(reservation.guestName())
                .guestPhone(reservation.guestPhone())
                .createdAt(reservation.createdAt())
                .build();
    }
}
