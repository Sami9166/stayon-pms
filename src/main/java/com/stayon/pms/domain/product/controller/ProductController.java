package com.stayon.pms.domain.product.controller;

import com.stayon.pms.domain.product.dto.ProductRequest;
import com.stayon.pms.domain.product.dto.ProductResponse;
import com.stayon.pms.domain.product.dto.ProductUpdateRequest;
import com.stayon.pms.domain.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ProductController {
    private final ProductService productService;

    @PostMapping("/room-types/{roomTypeId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@PathVariable("roomTypeId") Long roomTypeId, @Valid @RequestBody ProductRequest request){
        return productService.create(roomTypeId, request);
    }

    @GetMapping("/room-types/{roomTypeId}/products")
    public List<ProductResponse> getProducts(@PathVariable("roomTypeId") Long roomTypeId){
        return productService.findByRoomTypeId(roomTypeId);
    }

    @GetMapping("/products/{id}")
    public ProductResponse getProduct(@PathVariable("id") Long id){
        return productService.findById(id);
    }

    @PatchMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProduct(@PathVariable("id") Long id, @Valid @RequestBody ProductUpdateRequest request){
        productService.update(id, request);
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable("id") Long id){
        productService.delete(id);
    }
}

