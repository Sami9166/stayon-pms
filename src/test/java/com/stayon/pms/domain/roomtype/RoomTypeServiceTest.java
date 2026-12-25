package com.stayon.pms.domain.roomtype;

import com.stayon.pms.TestcontainersConfiguration;
import com.stayon.pms.domain.product.service.ProductService;
import com.stayon.pms.domain.product.dto.ProductRequest;
import com.stayon.pms.domain.product.type.ProductType;
import com.stayon.pms.domain.property.dto.PropertyRequest;
import com.stayon.pms.domain.property.service.PropertyService;
import com.stayon.pms.domain.property.type.PropertyType;
import com.stayon.pms.domain.roomtype.dto.RoomTypeRequest;
import com.stayon.pms.domain.roomtype.dto.RoomTypeResponse;
import com.stayon.pms.domain.roomtype.dto.RoomTypeUpdateRequest;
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
import static org.assertj.core.api.InstanceOfAssertFactories.LONG;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
public class RoomTypeServiceTest {
    @Autowired
    RoomTypeService roomTypeService;
    @Autowired
    PropertyService propertyService;
    @Autowired
    ProductService productService;

    private PropertyRequest propertyRequest;
    private RoomTypeRequest roomTypeRequest;
    private Long propertyId;
    private Long roomTypeId;

    @BeforeEach
    public void setUp(){
        // 모든 테스트 앞에서 매번 실행.
        propertyRequest =  new PropertyRequest("천호 이너스모텔", "서울시 강동구 ..", "010-0000-0000", null, PropertyType.MOTEL, 60, 30, new BigDecimal("0.10"));
        propertyId =  propertyService.create(propertyRequest).id();

        roomTypeRequest = new RoomTypeRequest("디럭스", 2, 2, 4, new BigDecimal("0.10"));
        roomTypeId = roomTypeService.create(propertyId, roomTypeRequest).id();
    }

    @Test
    @DisplayName("룸 타입이 생성되는지 확인할 수 있습니다")
    void createRoomTypeTest(){
        RoomTypeResponse response = roomTypeService.create(propertyId, roomTypeRequest);

        assertThat(response.id()).isNotNull();
        assertThat(response.propertyId()).isEqualTo(propertyId);
        assertThat(response.name()).isEqualTo(roomTypeRequest.name());
        assertThat(response.overbookingRate()).isEqualByComparingTo("0.10");
    }

    @Test
    @DisplayName("룸 타입 오버부킹의 기본값을 확인할 수 있습니다")
    void createOverbookingRateTest(){
        RoomTypeRequest request = new RoomTypeRequest("스탠다드", 2, 2, 4, null);
        RoomTypeResponse response = roomTypeService.create(propertyId, request);

        assertThat(response.overbookingRate()).isEqualByComparingTo("0.10");
    }

    @Test
    @DisplayName("생성 시 최대 수용인원이 기본 수용인원보다 작으면 오류를 발생시킵니다")
    void createMaxLessThanBase(){
        RoomTypeRequest request = new RoomTypeRequest("스탠다드", 10, 2, 1, null);
        assertThatThrownBy(() -> roomTypeService.create(propertyId, request))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_OCCUPANCY);
    }

    @Test
    @DisplayName("없는 숙소에 생성 시 오류를 발생시킵니다")
    void createWrongPropertyId(){
        assertThatThrownBy(() -> roomTypeService.create(Long.MAX_VALUE, roomTypeRequest))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROPERTY_NOT_FOUND);
    }

    @Test
    @DisplayName("룸 타입을 숙소별로 확인합니다")
    void checkRoomTypeByPropertyTest(){
        PropertyRequest propertyRequest2 = new PropertyRequest("호텔2", "서울시 ...", null, null, PropertyType.HOTEL, 60, 30, new BigDecimal("0.20"));
        Long propertyId2 = propertyService.create(propertyRequest2).id();

        RoomTypeRequest roomTypeRequest2 = new RoomTypeRequest("스탠다드", 10, 2, 3, null);
        roomTypeService.create(propertyId, roomTypeRequest2);
        Long otherRoomTypeId = roomTypeService.create(propertyId2, roomTypeRequest2).id();

        List<RoomTypeResponse> result = roomTypeService.findByPropertyId(propertyId);
        assertThat(result).extracting(RoomTypeResponse::id).doesNotContain(otherRoomTypeId);
        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("수정 후 나머지 필드가 유지되는지 확인할 수 있습니다")
    void updateRoomTypeTest(){
        RoomTypeUpdateRequest updateRequest = new RoomTypeUpdateRequest();
        updateRequest.setOverbookingRate(new BigDecimal("0.4"));

        roomTypeService.update(roomTypeId, updateRequest);
        RoomTypeResponse result = roomTypeService.findById(roomTypeId);

        assertThat(result.overbookingRate()).isEqualByComparingTo(new BigDecimal("0.4"));
        assertThat(result.name()).isEqualTo(roomTypeRequest.name());
    }

    @Test
    @DisplayName("수정 시 최대 수용인원이 기본 수용인원보다 작으면 오류를 발생시킵니다")
    void updateMaxLessThanBaseTest(){
        RoomTypeUpdateRequest updateRequest = new RoomTypeUpdateRequest();
        updateRequest.setBaseOccupancy(3);
        updateRequest.setMaxOccupancy(2);

        RoomTypeResponse response = roomTypeService.create(propertyId, roomTypeRequest);
        assertThatThrownBy(() -> roomTypeService.update(response.id(), updateRequest))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_OCCUPANCY);
    }

    @Test
    @DisplayName("조회 시 id와 name이 맞는지 확인합니다")
    void findRoomTypeTest(){
        RoomTypeResponse response = roomTypeService.findById(roomTypeId);
        assertThat(response.id()).isEqualTo(roomTypeId);
        assertThat(response.name()).isEqualTo("디럭스");
    }

    @Test
    @DisplayName("없는 id를 조회 시 에러를 발생시킵니다")
    void findWrongIdTest(){
        assertThatThrownBy(() -> roomTypeService.findById(Long.MAX_VALUE))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ROOM_TYPE_NOT_FOUND);
    }

    @Test
    @DisplayName("없는 숙소를 조회 시 에러를 발생시킵니다")
    void findWrongPropertyTest(){
        assertThatThrownBy(() -> roomTypeService.findByPropertyId(Long.MAX_VALUE))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROPERTY_NOT_FOUND);
    }

    @Test
    @DisplayName("상품이 있는 룸 타입 삭제시 에러를 발생시킵니다")
    void deleteRoomTypeWithProduct_Test(){
        ProductRequest productRequest = new ProductRequest("디럭스 숙박", ProductType.STAY, 50000, 70000,
                LocalTime.of(15, 0), LocalTime.of(11, 0), null, null, null, true, false);
        productService.create(roomTypeId, productRequest);

        assertThatThrownBy(() -> roomTypeService.deleteById(roomTypeId))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ROOM_TYPE_HAS_PRODUCT);
    }

    @Test
    @DisplayName("없는 id를 삭제 시 오류를 발생시킵니다.")
    void deleteWrongRoomTypeTest(){
        assertThatThrownBy(() -> roomTypeService.deleteById(Long.MAX_VALUE))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ROOM_TYPE_NOT_FOUND);
    }

    @Test
    @DisplayName("삭제 후 조회 시 오류를 발생시킵니다")
    void delteById_NotFound_Test(){
        roomTypeService.deleteById(roomTypeId);
        assertThatThrownBy(() -> roomTypeService.findById(roomTypeId))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ROOM_TYPE_NOT_FOUND);
    }
}
