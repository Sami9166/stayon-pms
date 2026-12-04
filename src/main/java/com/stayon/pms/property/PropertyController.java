package com.stayon.pms.property;

import com.stayon.pms.property.dto.PropertyCreateRequest;
import com.stayon.pms.property.dto.PropertyCreateResponse;
import com.stayon.pms.property.dto.PropertyResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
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
}
