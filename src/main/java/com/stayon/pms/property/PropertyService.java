package com.stayon.pms.property;

import com.stayon.pms.global.exception.CustomException;
import com.stayon.pms.global.exception.ErrorCode;
import com.stayon.pms.property.dto.PropertyCreateRequest;
import com.stayon.pms.property.dto.PropertyCreateResponse;
import com.stayon.pms.property.dto.PropertyResponse;
import com.stayon.pms.property.dto.PropertyUpdateRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PropertyService {
    private final PropertyRepository propertyRepository;

    @Autowired
    public PropertyService(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    // property 생성
    @Transactional
    public PropertyCreateResponse create(PropertyCreateRequest request) {
        Property property = request.toProperty();

        Long id = propertyRepository.save(property);
        Property saved = propertyRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("저장 후 조회 실패 " + id));
        return PropertyCreateResponse.from(saved);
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

    public void update(Long id, PropertyUpdateRequest request){
        if (request.isEmpty()){
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }
        Property p = propertyRepository.findById(id).orElseThrow(() -> new CustomException(ErrorCode.PROPERTY_NOT_FOUND));
        Property updateProperty = request.applyTo(p);
        propertyRepository.update(id, updateProperty);
    }
}
