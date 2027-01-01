package com.stayon.pms.domain.roomtype.service;

import com.stayon.pms.domain.inventory.service.SlotService;
import com.stayon.pms.domain.product.repository.ProductRepository;
import com.stayon.pms.domain.property.repository.PropertyRepository;
import com.stayon.pms.domain.roomtype.dto.RoomTypeRequest;
import com.stayon.pms.domain.roomtype.dto.RoomTypeResponse;
import com.stayon.pms.domain.roomtype.dto.RoomTypeUpdateRequest;
import com.stayon.pms.domain.roomtype.entity.RoomType;
import com.stayon.pms.domain.roomtype.repository.RoomTypeRepository;
import com.stayon.pms.global.exception.CustomException;
import com.stayon.pms.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomTypeService {
    private final RoomTypeRepository roomTypeRepository;
    private final PropertyRepository propertyRepository;
    private final ProductRepository productRepository;
    private final SlotService slotService;

    @Transactional
    public RoomTypeResponse create(Long propertyId, RoomTypeRequest request){
        if (!propertyRepository.existsById(propertyId)){
            throw new CustomException(ErrorCode.PROPERTY_NOT_FOUND);
        }
        RoomType roomType = request.toRoomType(propertyId);
        if (!roomType.isOccupancyValid()) {
            throw new CustomException(ErrorCode.INVALID_OCCUPANCY);
        }
        Long id = roomTypeRepository.save(roomType);

        LocalDateTime from = LocalDate.now().atStartOfDay();
        slotService.create(id, from);
        return RoomTypeResponse.from(roomTypeRepository.findById(id).orElseThrow(() -> new CustomException(ErrorCode.ROOM_TYPE_NOT_FOUND)));
    }

    public List<RoomTypeResponse> findByPropertyId(Long propertyId){
        if (!propertyRepository.existsById(propertyId)){
            throw new CustomException(ErrorCode.PROPERTY_NOT_FOUND);
        }
        List<RoomType> roomTypes = roomTypeRepository.findByPropertyId(propertyId);
        return roomTypes.stream()
                .map(RoomTypeResponse::from)
                .toList();
    }

    public RoomTypeResponse findById(Long id){
        return roomTypeRepository.findById(id)
                .map(RoomTypeResponse::from)
                .orElseThrow(() -> new CustomException(ErrorCode.ROOM_TYPE_NOT_FOUND));
    }

    @Transactional
    public void update(Long id, RoomTypeUpdateRequest request){
        if (request.isEmpty()){
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }
        RoomType existing = roomTypeRepository.findById(id).orElseThrow(() -> new CustomException(ErrorCode.ROOM_TYPE_NOT_FOUND));
        RoomType updatedRoomType = request.applyTo(existing);
        if (!updatedRoomType.isOccupancyValid()){
            throw new CustomException(ErrorCode.INVALID_OCCUPANCY);
        }
        int affectedRows = roomTypeRepository.update(id, updatedRoomType);
        if (affectedRows == 0){
            throw new CustomException(ErrorCode.ROOM_TYPE_NOT_FOUND);
        }
    }

    @Transactional
    public void deleteById(Long id){
        if (productRepository.existsByRoomTypeId(id)){
            throw new CustomException(ErrorCode.ROOM_TYPE_HAS_PRODUCT);
        }
        int affectedRow = roomTypeRepository.deleteById(id);
        if (affectedRow == 0){
            throw new CustomException(ErrorCode.ROOM_TYPE_NOT_FOUND);
        }
    }
}
