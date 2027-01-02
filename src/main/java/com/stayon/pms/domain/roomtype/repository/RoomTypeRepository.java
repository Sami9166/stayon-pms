package com.stayon.pms.domain.roomtype.repository;

import com.stayon.pms.domain.roomtype.entity.RoomType;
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
public class RoomTypeRepository {
    private final JdbcClient jdbcClient;

    public Long save(RoomType roomType){
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql("INSERT INTO room_type (property_id, name, room_count, base_occupancy, max_occupancy, overbooking_rate) VALUES (:propertyId, :name, :roomCount, :baseOccupancy, :maxOccupancy, :overbookingRate)")
                .param("propertyId", roomType.propertyId())
                .param("name", roomType.name())
                .param("roomCount", roomType.roomCount())
                .param("baseOccupancy", roomType.baseOccupancy())
                .param("maxOccupancy", roomType.maxOccupancy())
                .param("overbookingRate", roomType.overbookingRate())
                .update(keyHolder);

        Number key = Objects.requireNonNull(keyHolder.getKey(), "생성된 ID를 받지 못했습니다.");
        return key.longValue();
    }

    public List<RoomType> findByPropertyId(Long propertyId){
        return jdbcClient.sql("SELECT id, property_id, name, room_count, base_occupancy, max_occupancy, overbooking_rate, created_at, updated_at FROM room_type" +
                        " WHERE property_id = :propertyId")
                .param("propertyId", propertyId)
                .query(RoomType.class)
                .list();
    }

    public Optional<RoomType> findById(Long id){
        return jdbcClient.sql("SELECT id, property_id, name, room_count, base_occupancy, max_occupancy, overbooking_rate, created_at, updated_at FROM room_type WHERE id = :id")
                .param("id", id)
                .query(RoomType.class)
                .optional();
    }

    public List<Long> findAllIds(){
        return jdbcClient.sql("SELECT id FROM room_type")
                .query(Long.class)
                .list();
    }

    public int deleteById(Long id) {
        return jdbcClient.sql("DELETE FROM room_type WHERE id = :id")
                .param("id", id)
                .update();
    }

    public int update(Long id, RoomType roomType){
        return jdbcClient.sql("UPDATE room_type " +
                        "SET name = :name, room_count = :roomCount, base_occupancy = :baseOccupancy, max_occupancy = :maxOccupancy, overbooking_rate = :overbookingRate" +
                        " WHERE id = :id")
                .param("name", roomType.name())
                .param("roomCount", roomType.roomCount())
                .param("baseOccupancy", roomType.baseOccupancy())
                .param("maxOccupancy", roomType.maxOccupancy())
                .param("overbookingRate", roomType.overbookingRate())
                .param("id", id)
                .update();
    }

    public boolean existsByPropertyId(Long propertyId){
        return jdbcClient.sql("SELECT EXISTS (SELECT 1 FROM room_type WHERE property_id = :propertyId)")
                .param("propertyId", propertyId)
                .query(Boolean.class)
                .single();
    }

    public boolean existsById(Long id){
        return jdbcClient.sql("SELECT EXISTS (SELECT 1 FROM room_type WHERE id = :id)")
                .param("id", id)
                .query(Boolean.class)
                .single();
    }
}
