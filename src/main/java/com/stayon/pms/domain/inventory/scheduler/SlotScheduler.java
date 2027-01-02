package com.stayon.pms.domain.inventory.scheduler;

import com.stayon.pms.domain.inventory.service.SlotService;
import com.stayon.pms.domain.roomtype.repository.RoomTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class SlotScheduler {
    private final SlotService slotService;
    private final RoomTypeRepository roomTypeRepository;

    @Scheduled(cron="0 0 3 * * *")
    public void extendSlots(){
        LocalDate today = LocalDate.now();
        List<Long> roomTypeIds = roomTypeRepository.findAllIds();
        int success = 0;

        for (Long id : roomTypeIds){
            try {
                slotService.extend(id, today);
                success++;
            }
            catch (Exception e) {
                log.error("{} roomType 슬롯 갱신 실패", id, e);
            }
        }

        if (success > 0){
            log.info("슬롯 갱신 {}개 성공", success);
        }
    }

    @Scheduled(cron="0 30 3 * * *")
    public void deleteSlots(){
        LocalDate today = LocalDate.now();
        List<Long> roomTypeIds = roomTypeRepository.findAllIds();
        int deleted = 0;

        for (Long id : roomTypeIds){
            try{
                deleted += slotService.deleteOld(id, today);
            }
            catch (Exception e) {
                log.error("{} roomType slot 삭제 실패", id, e);
            }
        }

        if (deleted > 0){
            log.info("슬롯 삭제 {}개 성공", deleted);
        }
    }
}
