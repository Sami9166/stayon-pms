package com.stayon.pms.domain.reservation.repository;

import com.stayon.pms.domain.reservation.entity.Reservation;
import com.stayon.pms.domain.reservation.type.ReservationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ReservationRepository {
    private final JdbcClient jdbcClient;

    public Long save(Reservation reservation){
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql("INSERT INTO reservation (product_id, room_type_id, guest_count, quantity, status, start_at, end_at, occupied_until, total_price, hold_expires_at, guest_name, guest_phone)" +
                "VALUES (:productId, :roomTypeId, :guestCount, :quantity, :status, :startAt, :endAt, :occupiedUntil, :totalPrice, :holdExpiresAt, :guestName, :guestPhone)")
                .param("productId", reservation.productId())
                .param("roomTypeId", reservation.roomTypeId())
                .param("guestCount", reservation.guestCount())
                .param("quantity", reservation.quantity())
                .param("status", reservation.status().name())
                .param("startAt", reservation.startAt())
                .param("endAt", reservation.endAt())
                .param("occupiedUntil", reservation.occupiedUntil())
                .param("totalPrice", reservation.totalPrice())
                .param("holdExpiresAt", reservation.holdExpiresAt())
                .param("guestName", reservation.guestName())
                .param("guestPhone", reservation.guestPhone())
                .update(keyHolder);

        Number key = Objects.requireNonNull(keyHolder.getKey(), "생성된 ID를 받지 못했습니다.");
        return key.longValue();
    }

    public Optional<Reservation> findById(Long id){
        return jdbcClient.sql("SELECT id, product_id, room_type_id, guest_count, quantity, status, start_at, end_at, occupied_until, total_price, hold_expires_at, guest_name, guest_phone, created_at, updated_at FROM reservation" +
                " WHERE id = :id")
                .param("id", id)
                .query(Reservation.class)
                .optional();
    }

    public List<Long> findExpiredHoldIds(LocalDateTime now){
        return jdbcClient.sql("SELECT id FROM reservation " +
                "WHERE status = :hold AND hold_expires_at < :now")
                .param("hold", ReservationStatus.HOLD.name())
                .param("now", now)
                .query(Long.class)
                .list();
    }

    public boolean existsByProductId(Long productId){
        return jdbcClient.sql("SELECT EXISTS (SELECT 1 FROM reservation WHERE product_id = :productId)")
                .param("productId", productId)
                .query(Boolean.class)
                .single();
    }

    public int updateStatus(Long id, ReservationStatus from, ReservationStatus to){
        return jdbcClient.sql("UPDATE reservation " +
                "SET status = :to " +
                "WHERE id = :id AND status = :from")
                .param("id", id)
                .param("from", from.name())
                .param("to", to.name())
                .update();
    }

}
