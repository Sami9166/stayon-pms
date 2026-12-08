package com.stayon.pms.domain.property.controller;

import com.stayon.pms.domain.property.dto.PropertyRequest;
import com.stayon.pms.domain.property.dto.PropertyResponse;
import com.stayon.pms.domain.property.dto.PropertyUpdateRequest;
import com.stayon.pms.domain.property.service.PropertyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class PropertyController {
    private final PropertyService propertyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PropertyResponse createProperty(@Valid @RequestBody PropertyRequest request) {
        return propertyService.create(request);
    }

    @GetMapping
    public List<PropertyResponse> getProperties() {
        return propertyService.findAll();
    }

    @GetMapping("/{id}")
    public PropertyResponse getProperty(@PathVariable("id") Long id) {
        return propertyService.findById(id);
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)  // 성공 시 204로 반환
    public void updateProperty(@PathVariable("id") Long id, @Valid @RequestBody PropertyUpdateRequest request){
        propertyService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProperty(@PathVariable("id") Long id){
        propertyService.deleteById(id);
    }
}
