package com.stayon.pms.property;

import com.stayon.pms.property.dto.PropertyCreateRequest;
import com.stayon.pms.property.dto.PropertyCreateResponse;
import com.stayon.pms.property.dto.PropertyResponse;
import com.stayon.pms.property.dto.PropertyUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {
    private final PropertyService propertyService;

    @Autowired
    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @PostMapping
    public PropertyCreateResponse createProperty(@Valid @RequestBody PropertyCreateRequest property) {
        return propertyService.create(property);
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

}
