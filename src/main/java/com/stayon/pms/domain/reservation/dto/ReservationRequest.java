package com.stayon.pms.domain.reservation.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationRequest(
        @NotNull LocalDate date,
        @NotNull @Min(value=1) Integer guestCount,
        @Min(value=1) Integer nights,
        LocalTime startTime,
        @NotNull @Min(value=1) Integer quantity,
        @Size(max=255) String guestName,
        @Size(max=25) String guestPhone
) {
    @AssertTrue(message="시작 시간은 30분 단위여야 합니다")
    public boolean isStartTimeValid(){
        return startTime == null || (startTime.getMinute() % 30 == 0) && (startTime.getSecond() == 0);
    }
}
