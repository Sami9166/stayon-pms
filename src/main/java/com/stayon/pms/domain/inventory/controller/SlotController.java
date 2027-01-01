package com.stayon.pms.domain.inventory.controller;

import com.stayon.pms.domain.inventory.dto.SlotResponse;
import com.stayon.pms.domain.inventory.service.SlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class SlotController {
    private final SlotService slotService;

    @GetMapping("/room-types/{roomTypeId}/slots")
    public List<SlotResponse> getSlotsByRoomTypeId(@PathVariable("roomTypeId") Long roomTypeId, @RequestParam("from") LocalDateTime from, @RequestParam("to") LocalDateTime to){
        return slotService.findByRoomTypeId(roomTypeId, from, to);
    }

    @GetMapping("/products/{productId}/slots")
    public List<SlotResponse> getSlotsByProductId(@PathVariable("productId") Long productId, @RequestParam("from") LocalDateTime from, @RequestParam("to") LocalDateTime to){
        return slotService.findByProductId(productId, from, to);
    }
}
