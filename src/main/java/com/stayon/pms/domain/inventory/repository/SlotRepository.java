package com.stayon.pms.domain.inventory.repository;

import com.stayon.pms.domain.inventory.entity.Slot;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SlotRepository {
    private final JdbcClient jdbcClient;
    public static final int SLOT_MINUTES = 30;

    public void createSlots(Long roomTypeId, LocalDateTime from, LocalDateTime to){
        // from부터 to까지 시간을 SLOT MINUTES 단위로 쪼개서 slot을 만듭니다.
        JdbcClient.BatchSpec batch = jdbcClient.sql("INSERT INTO inventory_slot (room_type_id, slot_start) VALUES (?, ?)").batch();

        LocalDateTime current = from;
        while (current.isBefore(to)){
            batch.entry(List.of(roomTypeId, current));
            current = current.plusMinutes(SLOT_MINUTES);
        }
        batch.update();
    }

    public List<Slot> findSlots(Long roomTypeId, LocalDateTime from, LocalDateTime to){
        return jdbcClient.sql("SELECT room_type_id, slot_start, sold FROM inventory_slot " +
                "WHERE room_type_id = :roomTypeId AND slot_start >= :from AND slot_start < :to " +
                "ORDER BY slot_start")
                .param("roomTypeId", roomTypeId)
                .param("from", from)
                .param("to", to)
                .query(Slot.class)
                .list();
    }

    public Optional<LocalDateTime> findLastSlotStart(Long roomTypeId){
        return jdbcClient.sql("SELECT slot_start FROM inventory_slot " +
                "WHERE room_type_id = :roomTypeId " +
                "ORDER BY slot_start DESC " +
                "LIMIT 1")
                .param("roomTypeId", roomTypeId)
                .query(LocalDateTime.class)
                .optional();
    }

    public int deleteBefore(Long roomTypeId, LocalDateTime before){
        return jdbcClient.sql("DELETE FROM inventory_slot " +
                "WHERE room_type_id = :roomTypeId AND slot_start < :before")
                .param("roomTypeId", roomTypeId)
                .param("before", before)
                .update();
    }

    public int increase(Long roomTypeId, LocalDateTime from, LocalDateTime to, int quantity, int limit){
        return jdbcClient.sql("UPDATE inventory_slot " +
                "SET sold = sold + :quantity " +
                "WHERE room_type_id = :roomTypeId AND slot_start >= :from AND slot_start < :to AND sold + :quantity <= :limit"
                )
                .param("roomTypeId", roomTypeId)
                .param("quantity", quantity)
                .param("from", from)
                .param("to", to)
                .param("limit", limit)
                .update();
    }

    public int decrease(Long roomTypeId, LocalDateTime from, LocalDateTime to, int quantity){
        return jdbcClient.sql("UPDATE inventory_slot " +
                "SET sold = sold - :quantity " +
                "WHERE room_type_id = :roomTypeId AND slot_start >= :from AND slot_start < :to AND sold - :quantity >= 0")
                .param("roomTypeId", roomTypeId)
                .param("quantity", quantity)
                .param("from", from)
                .param("to", to)
                .update();
    }
}
