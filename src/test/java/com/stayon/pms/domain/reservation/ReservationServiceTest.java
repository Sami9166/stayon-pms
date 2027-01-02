package com.stayon.pms.domain.reservation;

import com.stayon.pms.TestcontainersConfiguration;
import com.stayon.pms.domain.inventory.entity.Slot;
import com.stayon.pms.domain.inventory.repository.SlotRepository;
import com.stayon.pms.domain.product.dto.ProductRequest;
import com.stayon.pms.domain.product.service.ProductService;
import com.stayon.pms.domain.product.type.ProductType;
import com.stayon.pms.domain.property.dto.PropertyRequest;
import com.stayon.pms.domain.property.service.PropertyService;
import com.stayon.pms.domain.property.type.PropertyType;
import com.stayon.pms.domain.reservation.dto.ReservationRequest;
import com.stayon.pms.domain.reservation.dto.ReservationResponse;
import com.stayon.pms.domain.reservation.service.ReservationService;
import com.stayon.pms.domain.reservation.type.ReservationStatus;
import com.stayon.pms.domain.roomtype.dto.RoomTypeRequest;
import com.stayon.pms.domain.roomtype.service.RoomTypeService;
import com.stayon.pms.global.exception.CustomException;
import com.stayon.pms.global.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
public class ReservationServiceTest {
    @Autowired
    PropertyService propertyService;
    @Autowired
    RoomTypeService roomTypeService;
    @Autowired
    ProductService productService;
    @Autowired
    ReservationService reservationService;
    @Autowired
    SlotRepository slotRepository;
    @Autowired
    JdbcClient jdbcClient;

    private PropertyRequest propertyRequest;
    private RoomTypeRequest roomTypeRequest;
    private ProductRequest dayUseProduct;
    private ProductRequest stayProduct;
    private ReservationRequest weekdayDayUse;
    private ReservationRequest weekendDayUse;
    private ReservationRequest weekdayStay;
    private ReservationRequest weekendStay;

    private Long propertyId;
    private Long roomTypeId;
    private Long dayUseId;
    private Long stayId;

    private LocalDate friday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.FRIDAY));
    private LocalDate sunday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.SUNDAY));


    private ReservationRequest dayUseRequest(LocalDate date){
        return new ReservationRequest(
                date,
                2,
                null,
                LocalTime.of(12, 0),
                1,
                "peter",
                "010-1234-2322"
        );
    }

    private ReservationRequest stayRequest(LocalDate date){
        return new ReservationRequest(
                date,
                2,
                1,
                null,
                1,
                "peter",
                "010-1234-2322"
        );
    }

    private List<Slot> slotsOf(ReservationResponse response){
        LocalDateTime occupiedUntil = response.endAt().plusMinutes(propertyRequest.cleaningMinutes());
        return slotRepository.findSlots(roomTypeId, response.startAt(), occupiedUntil);
    }

    private void changeHoldExpireAt(Long id){
        jdbcClient.sql("UPDATE reservation " +
                        "SET hold_expires_at = :expire " +
                        "WHERE id = :id")
                .param("id", id)
                .param("expire", LocalDateTime.now().minusMinutes(1))
                .update();

    }

    @BeforeEach
    public void setUp(){
        propertyRequest = new PropertyRequest("천호 이너스모텔", "서울시 강동구 ..", "010-0000-0000", null, PropertyType.MOTEL, 60, 30, new BigDecimal("0.10"));
        propertyId = propertyService.create(propertyRequest).id();

        roomTypeRequest = new RoomTypeRequest("디럭스", 2, 2, 4, new BigDecimal("0.10"));
        roomTypeId = roomTypeService.create(propertyId, roomTypeRequest).id();

        dayUseProduct = new ProductRequest("디럭스 대실 4시간", ProductType.DAY_USE, 18000, 30000, null, null, 240, LocalTime.of(10, 0), LocalTime.of(22, 0), true, false);
        stayProduct = new ProductRequest("디럭스 숙박", ProductType.STAY, 50000, 70000, LocalTime.of(15, 0), LocalTime.of(10, 0), null, null, null, true, true);

        dayUseId = productService.create(roomTypeId, dayUseProduct).id();
        stayId = productService.create(roomTypeId, stayProduct).id();

        weekdayDayUse = dayUseRequest(friday);
        weekendDayUse = dayUseRequest(sunday);
        weekdayStay = stayRequest(sunday);
        weekendStay = stayRequest(friday);
    }

    @Test
    @DisplayName("대실 예약이 생성되는지 확인할 수 있습니다")
    void createDayUseTest(){
        ReservationResponse weekdayResponse = reservationService.create(dayUseId, weekdayDayUse);
        ReservationResponse weekendResponse = reservationService.create(dayUseId, weekendDayUse);

        assertThat(weekdayResponse.id()).isNotNull();
        assertThat(weekdayResponse.status()).isEqualTo(ReservationStatus.HOLD);
        assertThat(slotsOf(weekdayResponse)).extracting(Slot::sold).containsOnly(weekdayDayUse.quantity());
        assertThat(weekdayResponse.totalPrice()).isEqualTo(dayUseProduct.priceWeekday());
        assertThat(weekendResponse.totalPrice()).isEqualTo(dayUseProduct.priceWeekend());
        assertThat(weekdayResponse.endAt()).isEqualTo(friday.atTime(16, 0));
    }

    @Test
    @DisplayName("숙박 예약이 생성되는지 확인할 수 있습니다")
    void createStayTest(){
        ReservationResponse weekdayResponse = reservationService.create(stayId, weekdayStay);
        ReservationResponse weekendResponse = reservationService.create(stayId, weekendStay);

        assertThat(weekdayResponse.id()).isNotNull();
        assertThat(weekdayResponse.status()).isEqualTo(ReservationStatus.HOLD);
        assertThat(slotsOf(weekdayResponse)).extracting(Slot::sold).containsOnly(weekdayStay.quantity());
        assertThat(weekdayResponse.totalPrice()).isEqualTo(stayProduct.priceWeekday());
        assertThat(weekendResponse.totalPrice()).isEqualTo(stayProduct.priceWeekend());
        assertThat(weekdayResponse.endAt()).isEqualTo(sunday.plusDays(1).atTime(10, 0));
    }

    @Test
    @DisplayName("대실에서 방이 다 찼을 때 에러가 발생합니다")
    void limitDayUseTest(){
        reservationService.create(dayUseId, weekdayDayUse);
        reservationService.create(dayUseId, weekdayDayUse);

        assertThatThrownBy(() -> reservationService.create(dayUseId, weekdayDayUse))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ROOM_NOT_AVAILABLE);
    }

    @Test
    @DisplayName("숙박에서 방이 다 찼을 때 에러가 발생합니다")
    void limitStayTest(){
        reservationService.create(stayId, weekdayStay);
        reservationService.create(stayId, weekdayStay);
        reservationService.create(stayId, weekdayStay); // overbooking

        assertThatThrownBy(() -> reservationService.create(stayId, weekdayStay))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ROOM_NOT_AVAILABLE);
    }

    @Test
    @DisplayName("대실 예약이 취소되었는지 확인할 수 있습니다")
    void cancelDayUseTest(){
        ReservationResponse weekdayResponse = reservationService.create(dayUseId, weekdayDayUse);
        assertThat(slotsOf(weekdayResponse)).extracting(Slot::sold).containsOnly(weekdayResponse.quantity());

        reservationService.cancel(weekdayResponse.id());
        assertThat(slotsOf(weekdayResponse)).extracting(Slot::sold).containsOnly(0);

        assertThatThrownBy(() -> reservationService.cancel(weekdayResponse.id()))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_RESERVATION_STATUS);
    }

    @Test
    @DisplayName("숙박 예약이 취소되었는지 확인할 수 있습니다")
    void cancelStayTest(){
        ReservationResponse weekdayResponse = reservationService.create(stayId, weekdayStay);
        assertThat(slotsOf(weekdayResponse)).extracting(Slot::sold).containsOnly(weekdayResponse.quantity());

        reservationService.cancel(weekdayResponse.id());
        assertThat(reservationService.findById(weekdayResponse.id()).status()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(slotsOf(weekdayResponse)).extracting(Slot::sold).containsOnly(0);

        assertThatThrownBy(() -> reservationService.cancel(weekdayResponse.id()))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_RESERVATION_STATUS);

    }

    @Test
    @DisplayName("예약이 확정되었는지 확인할 수 있습니다")
    void confirmReservationTest(){
        ReservationResponse weekdayResponse = reservationService.create(dayUseId, weekdayDayUse);
        reservationService.confirm(weekdayResponse.id());
        assertThat(slotsOf(weekdayResponse)).extracting(Slot::sold).containsOnly(weekdayResponse.quantity());
        assertThat(reservationService.findById(weekdayResponse.id()).status()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    @DisplayName("예약이 만료되었는지 확인할 수 있습니다")
    void expireReservationTest(){
        ReservationResponse weekdayResponse = reservationService.create(dayUseId, weekdayDayUse);
        assertThatThrownBy(() -> reservationService.expire(weekdayResponse.id()))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_RESERVATION_STATUS);

        changeHoldExpireAt(weekdayResponse.id());

        reservationService.expire(weekdayResponse.id());
        assertThat(reservationService.findById(weekdayResponse.id()).status()).isEqualTo(ReservationStatus.EXPIRED);
        assertThat(slotsOf(weekdayResponse)).extracting(Slot::sold).containsOnly(0);
    }

    @Test
    @DisplayName("만료 시간이 지난 예약은 확정할 수 없습니다")
    void confirmExpiredHoldTest(){
        ReservationResponse weekdayResponse = reservationService.create(dayUseId, weekdayDayUse);
        changeHoldExpireAt(weekdayResponse.id());

        assertThatThrownBy(() -> reservationService.confirm(weekdayResponse.id()))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_RESERVATION_STATUS);
    }
}
