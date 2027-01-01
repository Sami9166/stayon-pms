package com.stayon.pms.domain.product.repository;


import com.stayon.pms.domain.product.dto.ProductBookingInfo;
import com.stayon.pms.domain.product.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductRepository {
    private final JdbcClient jdbcClient;

    public Long save(Product product){
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql("INSERT INTO product(room_type_id, name, product_type, price_weekday, price_weekend, check_in_time, check_out_time, duration_minutes, open_time, close_time, on_sale, parking) VALUES (:roomTypeId, :name, :productType, :priceWeekday, :priceWeekend, :checkInTime, :checkOutTime, :durationMinutes, :openTime, :closeTime, :onSale, :parking)")
                .param("roomTypeId", product.roomTypeId())
                .param("name", product.name())
                .param("productType", product.productType().name())
                .param("priceWeekday", product.priceWeekday())
                .param("priceWeekend", product.priceWeekend())
                .param("checkInTime", product.checkInTime())
                .param("checkOutTime", product.checkOutTime())
                .param("durationMinutes", product.durationMinutes())
                .param("openTime", product.openTime())
                .param("closeTime", product.closeTime())
                .param("onSale", product.onSale())
                .param("parking", product.parking())
                .update(keyHolder);
        Number key = Objects.requireNonNull((keyHolder.getKey()), "생성된 ID를 받지 못했습니다.");
        return key.longValue();
    }

    public List<Product> findByRoomTypeId(Long roomTypeId){
        return jdbcClient.sql("SELECT id, room_type_id, name, product_type, price_weekday, price_weekend, check_in_time, check_out_time, duration_minutes, open_time, close_time, on_sale, parking, created_at, updated_at FROM product" +
                    " WHERE room_type_id = :roomTypeId")
                .param("roomTypeId", roomTypeId)
                .query(Product.class)
                .list();
    }

    public Optional<Product> findById(Long id){
        return jdbcClient.sql("SELECT id, room_type_id, name, product_type, price_weekday, price_weekend, check_in_time, check_out_time, duration_minutes, open_time, close_time, on_sale, parking, created_at, updated_at FROM product" +
                    " WHERE id = :id")
                .param("id", id)
                .query(Product.class)
                .optional();
    }

    public Optional<ProductBookingInfo> findBookingInfo(Long id){
        return jdbcClient.sql("SELECT p.room_type_id, p.product_type, p.price_weekday, p.price_weekend, p.check_in_time, p.check_out_time, p.duration_minutes, p.open_time, p.close_time, p.on_sale, " +
                "property.cleaning_minutes, property.hold_minutes, room.room_count, room.overbooking_rate, room.max_occupancy " +
                "FROM product AS p " +
                "JOIN room_type AS room ON p.room_type_id = room.id " +
                "JOIN property ON room.property_id = property.id " +
                "WHERE p.id = :id")
                .param("id", id)
                .query(ProductBookingInfo.class)
                .optional();
    }

    public int deleteById(Long id){
        return jdbcClient.sql("DELETE FROM product WHERE id = :id")
                .param("id", id)
                .update();
    }

    public int update(Long id, Product product){
        return jdbcClient.sql("UPDATE product" +
                    " SET room_type_id = :roomTypeId, name = :name, product_type = :productType, price_weekday = :priceWeekday, price_weekend = :priceWeekend, check_in_time = :checkInTime, check_out_time = :checkOutTime, duration_minutes = :durationMinutes, open_time = :openTime, close_time = :closeTime, on_sale = :onSale, parking = :parking" +
                    " WHERE id = :id")
                .param("roomTypeId", product.roomTypeId())
                .param("name", product.name())
                .param("productType", product.productType().name())
                .param("priceWeekday", product.priceWeekday())
                .param("priceWeekend", product.priceWeekend())
                .param("checkInTime", product.checkInTime())
                .param("checkOutTime", product.checkOutTime())
                .param("durationMinutes", product.durationMinutes())
                .param("openTime", product.openTime())
                .param("closeTime", product.closeTime())
                .param("onSale", product.onSale())
                .param("parking", product.parking())
                .param("id", id)
                .update();
    }

    public boolean existsByRoomTypeId(Long roomTypeId){
        return jdbcClient.sql("SELECT EXISTS(SELECT 1 FROM product WHERE room_type_id = :roomTypeId)")
                .param("roomTypeId", roomTypeId)
                .query(Boolean.class)
                .single();
    }
}
