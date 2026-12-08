package com.stayon.pms.domain.property.repository;

import com.stayon.pms.domain.property.entity.Property;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@RequiredArgsConstructor
public class PropertyRepository {
    private final JdbcClient jdbcClient;

    // create
    public Long save(Property property) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql("INSERT INTO property (name, address, phone, description, property_type, cleaning_minutes, hold_minutes, penalty_rate) VALUES (:name, :address, :phone, :description, :property_type, :cleaning_minutes, :hold_minutes, :penalty_rate)")
                .param("name", property.name())
                .param("address", property.address())
                .param("phone", property.phone())
                .param("description", property.description())
                .param("property_type", property.propertyType().name())
                .param("cleaning_minutes", property.cleaningMinutes())
                .param("hold_minutes", property.holdMinutes())
                .param("penalty_rate", property.penaltyRate())
                .update(keyHolder);
        // ID를 BigInteger로 돌려줌 그래서 long 타입 변환이 필요함(getKeyAs는 타입 확인만 함)
        Number key = Objects.requireNonNull(keyHolder.getKey(), "생성된 ID를 받지 못했습니다.");
        return key.longValue();
    }

    // read
    public List<Property> findAll() {
        return jdbcClient.sql("SELECT id, name, address, phone, description, property_type, cleaning_minutes, hold_minutes, penalty_rate, created_at, updated_at FROM property")
                .query(Property.class)
                .list();
    }

    public Optional<Property> findById(Long id) {
        return jdbcClient.sql("SELECT id, name, address, phone, description, property_type, cleaning_minutes, hold_minutes, penalty_rate, created_at, updated_at FROM property WHERE id = :id")
                .param("id", id)
                .query(Property.class)
                .optional();
    }

    // delete
    public int deleteById(Long id) {
        return jdbcClient.sql("DELETE FROM property WHERE id = :id")
                .param("id", id)
                .update();
    }

    // update
    public int update(Long id, Property property){
        return jdbcClient.sql("UPDATE property " +
                "SET name = :name, address = :address, phone = :phone, description = :description, property_type = :propertyType, cleaning_minutes = :cleaningMinutes, hold_minutes = :holdMinutes, penalty_rate = :penaltyRate" +
                " WHERE id = :id")
                .param("name", property.name())
                .param("address", property.address())
                .param("phone", property.phone())
                .param("description", property.description())
                .param("propertyType", property.propertyType().name())
                .param("cleaningMinutes", property.cleaningMinutes())
                .param("holdMinutes", property.holdMinutes())
                .param("penaltyRate", property.penaltyRate())
                .param("id", id)
                .update();
    }

    public boolean existsById(Long id){
        return jdbcClient.sql("SELECT EXISTS (SELECT 1 FROM property WHERE id = :id)")
                .param("id", id)
                .query(Boolean.class)
                .single();
    }
}
