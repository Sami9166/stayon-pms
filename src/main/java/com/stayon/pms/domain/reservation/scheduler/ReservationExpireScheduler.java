package com.stayon.pms.domain.reservation.scheduler;

import com.stayon.pms.domain.reservation.repository.ReservationRepository;
import com.stayon.pms.domain.reservation.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationExpireScheduler {
    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;

    @Scheduled(fixedDelay=60000)
    public void expireHolds(){
        List<Long> expireList = reservationRepository.findExpiredHoldIds(LocalDateTime.now());
        int success = 0;

        for (Long id : expireList) {
            try {
                reservationService.expire(id);
                success++;
            } catch (Exception e){
                log.error("예약 {} 만료 처리 실패", id, e);
            }
        }
        if (success > 0) {
            log.info("Hold 만료 처리 {}개 완료", success);
        }
    }
}
