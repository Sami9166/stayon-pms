package com.stayon.pms.domain.inventory.service;

import com.stayon.pms.domain.inventory.dto.SlotResponse;
import com.stayon.pms.domain.inventory.repository.SlotRepository;
import com.stayon.pms.domain.product.dto.ProductBookingInfo;
import com.stayon.pms.domain.product.repository.ProductRepository;
import com.stayon.pms.domain.roomtype.repository.RoomTypeRepository;
import com.stayon.pms.global.exception.CustomException;
import com.stayon.pms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SlotService {
    private static final int SLOT_DAYS = 90;
    private static final int RETENTION_DAYS = 90;

    private final SlotRepository slotRepository;
    private final ProductRepository productRepository;
    private final RoomTypeRepository roomTypeRepository;

    private boolean isValidRange(LocalDateTime from, LocalDateTime to){
        return from.isBefore(to);
    }

    @Transactional
    public void create(Long roomTypeId, LocalDateTime from){
        slotRepository.createSlots(roomTypeId, from, from.plusDays(SLOT_DAYS));
    }

    public List<SlotResponse> findByRoomTypeId(Long roomTypeId, LocalDateTime from, LocalDateTime to){
        /*
        관리자용. 시간대별로 방이 몇 개 남았는지 알려줍니다.
         */
        if (!isValidRange(from, to)){
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }

        int roomCount = roomTypeRepository.findById(roomTypeId)
                .orElseThrow(() -> new CustomException(ErrorCode.ROOM_TYPE_NOT_FOUND))
                .roomCount();

        return slotRepository.findSlots(roomTypeId, from, to).stream()
                .map((slot) -> SlotResponse.from(slot, roomCount))
                .toList();
    }

    public List<SlotResponse> findByProductId(Long productId, LocalDateTime from, LocalDateTime to){
        /*
        OTA 사용자용. 상품 당 예약 가능한 방이 몇 개 남았는지 알려줍니다.
         */
        if (!isValidRange(from, to)){
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }

        ProductBookingInfo productInfo = productRepository.findBookingInfo(productId)
                .orElseThrow(() -> new CustomException(ErrorCode.PRODUCT_NOT_FOUND));

        return slotRepository.findSlots(productInfo.roomTypeId(), from, to).stream()
                .map((slot) -> SlotResponse.from(slot, productInfo.getLimit()))
                .toList();
    }

    @Transactional
    public void extend(Long roomTypeId, LocalDate today){
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime end = todayStart.plusDays(SLOT_DAYS);

        LocalDateTime start = slotRepository.findLastSlotStart(roomTypeId)
                .map((slotStart) -> slotStart.plusMinutes(SlotRepository.SLOT_MINUTES))
                .orElse(todayStart);

        if (start.isBefore(end)){
            slotRepository.createSlots(roomTypeId, start, end);
        }
    }

    @Transactional
    public int deleteOld(Long roomTypeId, LocalDate today){
        LocalDateTime before = today.atStartOfDay().minusDays(RETENTION_DAYS);

        return slotRepository.deleteBefore(roomTypeId, before);
    }

    @Transactional
    public void increase(Long roomTypeId, LocalDateTime from, LocalDateTime to, int quantity, int limit){
        int affectedRow = slotRepository.increase(roomTypeId, from, to, quantity, limit);
        if (affectedRow != ChronoUnit.MINUTES.between(from, to) / SlotRepository.SLOT_MINUTES){
            throw new CustomException(ErrorCode.ROOM_NOT_AVAILABLE);
        }
    }

    @Transactional
    public void decrease(Long roomTypeId, LocalDateTime from, LocalDateTime to, int quantity){
        int affectedRow = slotRepository.decrease(roomTypeId, from, to, quantity);
        if (affectedRow != ChronoUnit.MINUTES.between(from, to) / SlotRepository.SLOT_MINUTES){
            throw new CustomException(ErrorCode.INTERNAL_ERROR);
        }
    }

}
