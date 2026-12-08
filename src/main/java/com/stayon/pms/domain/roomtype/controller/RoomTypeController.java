package com.stayon.pms.domain.roomtype.controller;

import com.stayon.pms.domain.roomtype.dto.RoomTypeRequest;
import com.stayon.pms.domain.roomtype.dto.RoomTypeResponse;
import com.stayon.pms.domain.roomtype.dto.RoomTypeUpdateRequest;
import com.stayon.pms.domain.roomtype.service.RoomTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class RoomTypeController {
    private final RoomTypeService roomTypeService;

    @PostMapping("/properties/{propertyId}/room-types")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomTypeResponse createRoomType(@PathVariable("propertyId") Long propertyId, @Valid @RequestBody RoomTypeRequest request){
        return roomTypeService.create(propertyId, request);
    }

    @GetMapping("/properties/{propertyId}/room-types")
    public List<RoomTypeResponse> getRoomTypeByProperty(@PathVariable("propertyId") Long propertyId){
        return roomTypeService.findByPropertyId(propertyId);
    }

    @GetMapping("/room-types/{id}")
    public RoomTypeResponse findById(@PathVariable("id") Long id){
        return roomTypeService.findById(id);
    }

    @PatchMapping("/room-types/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable("id") Long id, @Valid @RequestBody RoomTypeUpdateRequest request){
        roomTypeService.update(id, request);
    }
}
