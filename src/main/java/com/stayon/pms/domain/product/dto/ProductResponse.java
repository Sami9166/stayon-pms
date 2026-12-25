package com.stayon.pms.domain.product.dto;

import com.stayon.pms.domain.product.entity.Product;
import com.stayon.pms.domain.product.type.ProductType;
import lombok.Builder;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Builder
public record ProductResponse(
        Long id,
        Long roomTypeId,
        String name,
        ProductType productType,
        int priceWeekday,
        int priceWeekend,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        Integer durationMinutes,
        LocalTime openTime,
        LocalTime closeTime,
        boolean onSale,
        boolean parking,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ProductResponse from(Product product){
        return ProductResponse.builder()
                .id(product.id())
                .roomTypeId(product.roomTypeId())
                .name(product.name())
                .productType(product.productType())
                .priceWeekday(product.priceWeekday())
                .priceWeekend(product.priceWeekend())
                .checkInTime(product.checkInTime())
                .checkOutTime(product.checkOutTime())
                .durationMinutes(product.durationMinutes())
                .openTime(product.openTime())
                .closeTime(product.closeTime())
                .onSale(product.onSale())
                .parking(product.parking())
                .createdAt(product.createdAt())
                .updatedAt(product.updatedAt())
                .build();
    }
}
