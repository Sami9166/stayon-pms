package com.stayon.pms.domain.product;

import com.stayon.pms.TestcontainersConfiguration;
import com.stayon.pms.domain.product.dto.ProductRequest;
import com.stayon.pms.domain.product.dto.ProductResponse;
import com.stayon.pms.domain.product.dto.ProductUpdateRequest;
import com.stayon.pms.domain.product.service.ProductService;
import com.stayon.pms.domain.product.type.ProductType;
import com.stayon.pms.domain.property.dto.PropertyRequest;
import com.stayon.pms.domain.property.service.PropertyService;
import com.stayon.pms.domain.property.type.PropertyType;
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
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
public class ProductServiceTest {
    @Autowired
    PropertyService propertyService;
    @Autowired
    RoomTypeService roomTypeService;
    @Autowired
    ProductService productService;


    private PropertyRequest propertyRequest;
    private RoomTypeRequest roomTypeRequest;
    private ProductRequest productRequest;
    private Long propertyId;
    private Long roomTypeId;
    private Long productId;

    @BeforeEach
    public void setUp(){
        propertyRequest =  new PropertyRequest("천호 이너스모텔", "서울시 강동구 ..", "010-0000-0000", null, PropertyType.MOTEL, 60, 30, new BigDecimal("0.10"));
        propertyId =  propertyService.create(propertyRequest).id();

        roomTypeRequest = new RoomTypeRequest("디럭스", 2, 2, 4, new BigDecimal("0.10"));
        roomTypeId = roomTypeService.create(propertyId, roomTypeRequest).id();

        productRequest = new ProductRequest("디럭스 숙박", ProductType.STAY, 50000, 70000,
                LocalTime.of(15, 0), LocalTime.of(11, 0), null, null, null, true, false);
        productId = productService.create(roomTypeId, productRequest).id();
    }

    private ProductRequest dayUseRequest(Integer durationMinutes, LocalTime openTime, LocalTime closeTime){
        return new ProductRequest("디럭스 대실", ProductType.DAY_USE, 30000, 40000,
                null, null, durationMinutes, openTime, closeTime, true, false);
    }

    @Test
    @DisplayName("숙박 상품이 생성되는지 확인할 수 있습니다")
    void createStayTest(){
        ProductResponse response = productService.create(roomTypeId, productRequest);

        assertThat(response.id()).isNotNull();
        assertThat(response.roomTypeId()).isEqualTo(roomTypeId);
        assertThat(response.name()).isEqualTo("디럭스 숙박");
        assertThat(response.productType()).isEqualTo(ProductType.STAY);
        assertThat(response.priceWeekday()).isEqualTo(50000);
        assertThat(response.priceWeekend()).isEqualTo(70000);
        assertThat(response.checkInTime()).isEqualTo(LocalTime.of(15, 0));
        assertThat(response.checkOutTime()).isEqualTo(LocalTime.of(11, 0));
        assertThat(response.durationMinutes()).isNull();
    }

    @Test
    @DisplayName("대실 상품이 생성되는지 확인할 수 있습니다")
    void createDayUseTest(){
        ProductResponse response = productService.create(roomTypeId, dayUseRequest(240, LocalTime.of(10, 0), LocalTime.of(22, 0)));

        assertThat(response.productType()).isEqualTo(ProductType.DAY_USE);
        assertThat(response.durationMinutes()).isEqualTo(240);
        assertThat(response.openTime()).isEqualTo(LocalTime.of(10, 0));
        assertThat(response.closeTime()).isEqualTo(LocalTime.of(22, 0));
        assertThat(response.checkInTime()).isNull();
    }

    @Test
    @DisplayName("판매 여부와 주차 가능의 기본값을 확인할 수 있습니다")
    void createDefaultValueTest(){
        ProductRequest request = new ProductRequest("디럭스 숙박", ProductType.STAY, 50000, 70000,
                LocalTime.of(15, 0), LocalTime.of(11, 0), null, null, null, null, null);
        ProductResponse response = productService.create(roomTypeId, request);

        assertThat(response.onSale()).isTrue();
        assertThat(response.parking()).isFalse();
    }

    @Test
    @DisplayName("없는 룸 타입에 생성 시 오류를 발생시킵니다")
    void createWrongRoomTypeTest(){
        assertThatThrownBy(() -> productService.create(Long.MAX_VALUE, productRequest))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ROOM_TYPE_NOT_FOUND);
    }

    @Test
    @DisplayName("숙박 상품에 퇴실 시각이 없으면 오류를 발생시킵니다")
    void createStayWithoutTimeTest(){
        ProductRequest request = new ProductRequest("디럭스 숙박", ProductType.STAY, 50000, 70000,
                LocalTime.of(15, 0), null, null, null, null, true, false);

        assertThatThrownBy(() -> productService.create(roomTypeId, request))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_PRODUCT_TIME);
    }

    @Test
    @DisplayName("대실 상품에 운영 시작 시각이 없으면 오류를 발생시킵니다")
    void createDayUseWithoutTimeTest(){
        assertThatThrownBy(() -> productService.create(roomTypeId, dayUseRequest(240, null, LocalTime.of(22, 0))))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_PRODUCT_TIME);
    }

    @Test
    @DisplayName("이용 시간이 운영 시간과 딱 맞으면 생성됩니다")
    void createDayUseExactFitTest(){
        ProductResponse response = productService.create(roomTypeId, dayUseRequest(240, LocalTime.of(10, 0), LocalTime.of(14, 0)));

        assertThat(response.id()).isNotNull();
    }

    @Test
    @DisplayName("이용 시간이 운영 시간보다 30분 길면 오류를 발생시킵니다")
    void createDayUseTooLongTest(){
        assertThatThrownBy(() -> productService.create(roomTypeId, dayUseRequest(270, LocalTime.of(10, 0), LocalTime.of(14, 0))))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_OPERATING_HOURS);
    }

    @Test
    @DisplayName("이용 시간이 자정을 넘으면 오류를 발생시킵니다")
    void createDayUseOverMidnightTest(){
        // 20:00 + 5시간 = 01:00. 시각만 비교하면 23:30보다 일러서 통과해 버린다.
        assertThatThrownBy(() -> productService.create(roomTypeId, dayUseRequest(300, LocalTime.of(20, 0), LocalTime.of(23, 30))))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_OPERATING_HOURS);
    }

    @Test
    @DisplayName("운영 종료가 시작보다 이르면 오류를 발생시킵니다")
    void createDayUseCloseBeforeOpenTest(){
        assertThatThrownBy(() -> productService.create(roomTypeId, dayUseRequest(240, LocalTime.of(22, 0), LocalTime.of(10, 0))))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_OPERATING_HOURS);
    }

    @Test
    @DisplayName("상품을 룸 타입별로 확인합니다")
    void findByRoomTypeTest(){
        Long otherRoomTypeId = roomTypeService.create(propertyId, new RoomTypeRequest("스탠다드", 10, 2, 3, null)).id();
        productService.create(otherRoomTypeId, productRequest);

        List<ProductResponse> result = productService.findByRoomTypeId(roomTypeId);

        assertThat(result).extracting(ProductResponse::id).containsExactly(productId);
        assertThat(result).extracting(ProductResponse::roomTypeId).containsExactly(roomTypeId);
    }

    @Test
    @DisplayName("없는 룸 타입의 상품 조회 시 오류를 발생시킵니다")
    void findByWrongRoomTypeTest(){
        assertThatThrownBy(() -> productService.findByRoomTypeId(Long.MAX_VALUE))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ROOM_TYPE_NOT_FOUND);
    }

    @Test
    @DisplayName("없는 id를 조회 시 오류를 발생시킵니다")
    void findWrongIdTest(){
        assertThatThrownBy(() -> productService.findById(Long.MAX_VALUE))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PRODUCT_NOT_FOUND);
    }

    @Test
    @DisplayName("수정 후 나머지 필드가 유지되는지 확인할 수 있습니다")
    void updateProductTest(){
        ProductUpdateRequest updateRequest = new ProductUpdateRequest();
        updateRequest.setPriceWeekday(55000);
        updateRequest.setOnSale(false);

        productService.update(productId, updateRequest);
        ProductResponse result = productService.findById(productId);

        assertThat(result.priceWeekday()).isEqualTo(55000);
        assertThat(result.onSale()).isFalse();
        assertThat(result.roomTypeId()).isEqualTo(roomTypeId);
        assertThat(result.name()).isEqualTo("디럭스 숙박");
        assertThat(result.priceWeekend()).isEqualTo(70000);
        assertThat(result.checkInTime()).isEqualTo(LocalTime.of(15, 0));
    }

    @Test
    @DisplayName("숙박을 대실로 바꿀 때 대실 시간이 없으면 오류를 발생시킵니다")
    void updateTypeWithoutTimeTest(){
        ProductUpdateRequest updateRequest = new ProductUpdateRequest();
        updateRequest.setProductType(ProductType.DAY_USE);

        assertThatThrownBy(() -> productService.update(productId, updateRequest))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_PRODUCT_TIME);
    }

    @Test
    @DisplayName("이용 시간만 수정해도 기존 운영 시간을 넘으면 오류를 발생시킵니다")
    void updateDurationTooLongTest(){
        Long dayUseId = productService.create(roomTypeId, dayUseRequest(240, LocalTime.of(10, 0), LocalTime.of(14, 0))).id();
        ProductUpdateRequest updateRequest = new ProductUpdateRequest();
        updateRequest.setDurationMinutes(270);

        assertThatThrownBy(() -> productService.update(dayUseId, updateRequest))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_OPERATING_HOURS);
    }

    @Test
    @DisplayName("빈 수정 요청 시 오류를 발생시킵니다")
    void updateEmptyRequestTest(){
        assertThatThrownBy(() -> productService.update(productId, new ProductUpdateRequest()))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_INPUT);
    }

    @Test
    @DisplayName("없는 id를 수정 시 오류를 발생시킵니다")
    void updateWrongIdTest(){
        ProductUpdateRequest updateRequest = new ProductUpdateRequest();
        updateRequest.setName("스위트 숙박");

        assertThatThrownBy(() -> productService.update(Long.MAX_VALUE, updateRequest))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PRODUCT_NOT_FOUND);
    }
}
