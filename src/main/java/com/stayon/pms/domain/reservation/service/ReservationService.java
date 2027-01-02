package com.stayon.pms.domain.reservation.service;

import com.stayon.pms.domain.inventory.service.SlotService;
import com.stayon.pms.domain.product.dto.ProductBookingInfo;
import com.stayon.pms.domain.product.repository.ProductRepository;
import com.stayon.pms.domain.product.type.ProductType;
import com.stayon.pms.domain.reservation.dto.ReservationRequest;
import com.stayon.pms.domain.reservation.dto.ReservationResponse;
import com.stayon.pms.domain.reservation.entity.Reservation;
import com.stayon.pms.domain.reservation.repository.ReservationRepository;
import com.stayon.pms.domain.reservation.type.ReservationStatus;
import com.stayon.pms.global.exception.CustomException;
import com.stayon.pms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final ProductRepository productRepository;
    private final SlotService slotService;

    private int calculateStayPrice(LocalDate start, LocalDate end, int weekday, int weekend){
        /*
           가격 계산 시 주말을 포함한 가격을 알려주는 함수
         */
        int totalPrice = 0;

        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)){
            if (date.plusDays(1).getDayOfWeek() == DayOfWeek.SATURDAY || date.plusDays(1).getDayOfWeek() == DayOfWeek.SUNDAY){
                totalPrice += weekend;
            }
            else {
                totalPrice += weekday;
            }
        }
        return totalPrice;
    }

    private int calculateDayUsePrice(LocalDate date, int weekday, int weekend){
        if (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY){
            return weekend;
        }
        return weekday;
    }

    @Transactional
    public ReservationResponse create(Long productId, ReservationRequest request){
        LocalDateTime startAt;
        LocalDateTime endAt;
        LocalDateTime now = LocalDateTime.now();
        int totalPrice;

        ProductBookingInfo productInfo = productRepository.findBookingInfo(productId)
                .orElseThrow(() -> new CustomException(ErrorCode.PRODUCT_NOT_FOUND));

        if (!productInfo.onSale()) {
            throw new CustomException(ErrorCode.PRODUCT_NOT_ON_SALE);
        }

        if (request.guestCount() > productInfo.maxOccupancy() * request.quantity()){
            // guestCount를 전체 인원수로 봄
            throw new CustomException(ErrorCode.OCCUPANCY_EXCEEDED);
        }

        if (productInfo.productType() == ProductType.DAY_USE){
            if (request.startTime() == null){
                throw new CustomException(ErrorCode.RESERVATION_TIME_REQUIRED);
            }
            LocalDateTime openAt = LocalDateTime.of(request.date(), productInfo.openTime());
            LocalDateTime closeAt = LocalDateTime.of(request.date(), productInfo.closeTime());

            startAt = LocalDateTime.of(request.date(), request.startTime());
            endAt = startAt.plusMinutes(productInfo.durationMinutes());

            if (now.isAfter(startAt)){
                throw new CustomException(ErrorCode.PAST_RESERVATION_TIME);
            }

            if (startAt.isBefore(openAt) || endAt.isAfter(closeAt)){
                throw new CustomException(ErrorCode.INVALID_OPERATING_HOURS);
            }

            totalPrice = request.quantity() * calculateDayUsePrice(request.date(), productInfo.priceWeekday(), productInfo.priceWeekend());

        }
        else if (productInfo.productType() == ProductType.STAY){
            if (request.nights() == null){
                throw new CustomException(ErrorCode.RESERVATION_TIME_REQUIRED);
            }
            startAt = LocalDateTime.of(request.date(), productInfo.checkInTime());
            endAt = LocalDateTime.of(request.date().plusDays(request.nights()), productInfo.checkOutTime());

            if (now.toLocalDate().isAfter(startAt.toLocalDate())){
                throw new CustomException(ErrorCode.PAST_RESERVATION_TIME);
            }

            totalPrice = request.quantity() * calculateStayPrice(startAt.toLocalDate(), endAt.toLocalDate(), productInfo.priceWeekday(), productInfo.priceWeekend());
        }
        else {
            throw new CustomException(ErrorCode.INTERNAL_ERROR);
        }
        LocalDateTime occupiedUntil = endAt.plusMinutes(productInfo.cleaningMinutes());
        LocalDateTime holdExpiresAt = now.plusMinutes(productInfo.holdMinutes());
        int limit = productInfo.getLimit();

        slotService.increase(productInfo.roomTypeId(), startAt, occupiedUntil, request.quantity(), limit);

        Reservation reservation = Reservation.builder()
                .productId(productId)
                .roomTypeId(productInfo.roomTypeId())
                .quantity(request.quantity())
                .guestCount(request.guestCount())
                .status(ReservationStatus.HOLD)
                .startAt(startAt)
                .endAt(endAt)
                .occupiedUntil(occupiedUntil)
                .totalPrice(totalPrice)
                .holdExpiresAt(holdExpiresAt)
                .guestName(request.guestName())
                .guestPhone(request.guestPhone())
                .build();

        Long id = reservationRepository.save(reservation);
        return ReservationResponse.from(reservationRepository.findById(id).orElseThrow(() -> new CustomException(ErrorCode.RESERVATION_NOT_FOUND)));
    }

    public ReservationResponse findById(Long id){
        return reservationRepository.findById(id)
                .map(ReservationResponse::from)
                .orElseThrow(() -> new CustomException(ErrorCode.RESERVATION_NOT_FOUND));
    }

    private void changeStatus(Long id, Reservation reservation, ReservationStatus status){
        int affectedRow = reservationRepository.updateStatus(id, reservation.status(), status);
        if (affectedRow == 0){
            throw new CustomException(ErrorCode.INVALID_RESERVATION_STATUS);
        }
    }

    @Transactional
    public void cancel(Long id){
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.RESERVATION_NOT_FOUND));

        if (reservation.status() == ReservationStatus.HOLD || reservation.status() == ReservationStatus.CONFIRMED){
            changeStatus(id, reservation, ReservationStatus.CANCELLED);
            slotService.decrease(reservation.roomTypeId(), reservation.startAt(), reservation.occupiedUntil(), reservation.quantity());
        }
        else {
            throw new CustomException(ErrorCode.INVALID_RESERVATION_STATUS);
        }
    }

    @Transactional
    public void expire(Long id){
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.RESERVATION_NOT_FOUND));

        if (reservation.status() == ReservationStatus.HOLD && reservation.isHoldExpired(LocalDateTime.now())){
            changeStatus(id, reservation, ReservationStatus.EXPIRED);
            slotService.decrease(reservation.roomTypeId(), reservation.startAt(), reservation.occupiedUntil(), reservation.quantity());
        }
        else {
            throw new CustomException(ErrorCode.INVALID_RESERVATION_STATUS);
        }

    }

    @Transactional
    public void confirm(Long id){
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.RESERVATION_NOT_FOUND));

        if (reservation.status() == ReservationStatus.HOLD && !reservation.isHoldExpired(LocalDateTime.now())){
            changeStatus(id, reservation, ReservationStatus.CONFIRMED);
        }
        else {
            throw new CustomException(ErrorCode.INVALID_RESERVATION_STATUS);
        }
    }
}
