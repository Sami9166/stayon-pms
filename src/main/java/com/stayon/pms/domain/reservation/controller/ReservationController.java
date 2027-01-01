package com.stayon.pms.domain.reservation.controller;

import com.stayon.pms.domain.reservation.dto.ReservationRequest;
import com.stayon.pms.domain.reservation.dto.ReservationResponse;
import com.stayon.pms.domain.reservation.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ReservationController {
    private final ReservationService reservationService;

    @PostMapping("/products/{productId}/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createReservation(@PathVariable("productId") Long productId, @Valid @RequestBody ReservationRequest request){
        return reservationService.create(productId, request);
    }

    @GetMapping("/reservations/{id}")
    public ReservationResponse getReservation(@PathVariable("id") Long id){
        return reservationService.findById(id);
    }

    @PostMapping("/reservations/{id}/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmReservation(@PathVariable("id") Long id){
        reservationService.confirm(id);
    }

    @PostMapping("/reservations/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelReservation(@PathVariable("id") Long id){
        reservationService.cancel(id);
    }
}
