package com.stayon.pms.domain.reservation;

import com.stayon.pms.TestcontainersConfiguration;
import com.stayon.pms.domain.product.dto.ProductRequest;
import com.stayon.pms.domain.product.service.ProductService;
import com.stayon.pms.domain.product.type.ProductType;
import com.stayon.pms.domain.property.dto.PropertyRequest;
import com.stayon.pms.domain.property.service.PropertyService;
import com.stayon.pms.domain.property.type.PropertyType;
import com.stayon.pms.domain.reservation.dto.ReservationRequest;
import com.stayon.pms.domain.reservation.dto.ReservationResponse;
import com.stayon.pms.domain.reservation.service.ReservationService;
import com.stayon.pms.domain.roomtype.dto.RoomTypeRequest;
import com.stayon.pms.domain.roomtype.service.RoomTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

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

    private PropertyRequest propertyRequest;
    private RoomTypeRequest roomTypeRequest;
    private ProductRequest productDayUseRequest;
    private ProductRequest productStayRequest;
    private ReservationRequest dayUseRequest;
    private ReservationRequest stayRequest;
    private Long propertyId;
    private Long roomTypeId;
    private Long productDayUseId;
    private Long productStayId;
    private Long dayUseId;
    private Long stayId;

    @BeforeEach
    public void setUp(){
        LocalDate monday = LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        propertyRequest =  new PropertyRequest("천호 이너스모텔", "서울시 강동구 ..", "010-0000-0000", null, PropertyType.MOTEL, 60, 30, new BigDecimal("0.10"));
        propertyId =  propertyService.create(propertyRequest).id();

        roomTypeRequest = new RoomTypeRequest("디럭스", 2, 2, 4, new BigDecimal("0.10"));
        roomTypeId = roomTypeService.create(propertyId, roomTypeRequest).id();

        productDayUseRequest = new ProductRequest("디럭스 대실", ProductType.DAY_USE, 30000, 40000,
                null, null, 240, LocalTime.of(10, 0), LocalTime.of(22, 0), true, false);
        productStayRequest = new ProductRequest("디럭스 숙박", ProductType.STAY, 50000, 70000,
                LocalTime.of(15, 0), LocalTime.of(11, 0), null, null, null, true, false);

        productDayUseId = productService.create(roomTypeId, productDayUseRequest).id();
        productStayId = productService.create(roomTypeId, productStayRequest).id();

        dayUseRequest = new ReservationRequest(monday, 2, null, LocalTime.of(13, 0), 1, "홍길동", "010-1111-2222")
        stayRequest = new ReservationRequest(monday, 2, 2, null, 1, "홍길동", "010-1111-2222")
    }

    @Test
    @DisplayName("대실 예약이 생성되었는지 확인할 수 있습니다")
    void createDayUseTest(){
        ReservationResponse response = reservationService.create(productDayUseId, dayUseRequest);


    }
}
