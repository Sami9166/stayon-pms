package com.stayon.pms.domain.property.service;

import com.stayon.pms.domain.property.entity.Property;
import com.stayon.pms.domain.property.repository.PropertyRepository;
import com.stayon.pms.domain.roomtype.repository.RoomTypeRepository;
import com.stayon.pms.global.exception.CustomException;
import com.stayon.pms.global.exception.ErrorCode;
import com.stayon.pms.domain.property.dto.PropertyRequest;
import com.stayon.pms.domain.property.dto.PropertyResponse;
import com.stayon.pms.domain.property.dto.PropertyUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PropertyService {
    private final PropertyRepository propertyRepository;
    private final RoomTypeRepository roomTypeRepository;

    // property 생성
    @Transactional
    public PropertyResponse create(PropertyRequest request) {
        Property property = request.toProperty();

        Long id = propertyRepository.save(property);
        Property saved = propertyRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("저장 후 조회 실패 " + id));
        return PropertyResponse.from(saved);
    }

    public List<PropertyResponse> findAll(){
         List<Property> properties = propertyRepository.findAll();
         return properties.stream()
                 .map(PropertyResponse::from)
                 .toList();
    }

    public PropertyResponse findById(Long id){
        return propertyRepository.findById(id)
                .map(PropertyResponse::from)
                .orElseThrow(() -> new CustomException(ErrorCode.PROPERTY_NOT_FOUND));
    }

    @Transactional
    public void update(Long id, PropertyUpdateRequest request){
        if (request.isEmpty()){
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }
        Property existing = propertyRepository.findById(id).orElseThrow(() -> new CustomException(ErrorCode.PROPERTY_NOT_FOUND));
        Property updateProperty = request.applyTo(existing);
        int affectedRows = propertyRepository.update(id, updateProperty);
        // findById와 update 사이에 삭제됐을 때 확인
        if (affectedRows == 0){
            throw new CustomException(ErrorCode.PROPERTY_NOT_FOUND);
        }
    }

    @Transactional
    public void deleteById(Long id){
        if (roomTypeRepository.existsByPropertyId(id)){
            throw new CustomException(ErrorCode.PROPERTY_HAS_ROOM_TYPES);
        }
        int affectedRows = propertyRepository.deleteById(id);
        if (affectedRows == 0){
            throw new CustomException((ErrorCode.PROPERTY_NOT_FOUND));
        }
    }
}
