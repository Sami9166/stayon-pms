package com.stayon.pms.domain.property;

import com.stayon.pms.TestcontainersConfiguration;
import com.stayon.pms.domain.property.dto.PropertyRequest;
import com.stayon.pms.domain.property.dto.PropertyResponse;
import com.stayon.pms.domain.property.dto.PropertyUpdateRequest;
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

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
public class PropertyServiceTest {
    @Autowired
    PropertyService propertyService;
    @Autowired
    RoomTypeService roomTypeService;

    private PropertyRequest request;
    private Long propertyId;

    @BeforeEach
    public void setUp(){
        request =  new PropertyRequest("천호 이너스모텔", "서울시 강동구 ..", "010-0000-0000", null, PropertyType.MOTEL, 60, 30, new BigDecimal("0.10"));
        propertyId =  propertyService.create(request).id();
    }

    @Test
    @DisplayName("숙소가 생성되는지 확인할 수 있습니다")
    void createPropertyTest(){
        PropertyResponse result = propertyService.create(request);

        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo("천호 이너스모텔");
        assertThat(result.createdAt()).isNotNull();
        assertThat(result.penaltyRate()).isEqualByComparingTo("0.10");
    }

    @Test
    @DisplayName("저장한 숙소를 id로 조회할 수 있습니다")
    void findPropertyTest(){
        PropertyResponse result = propertyService.findById(propertyId);

        assertThat(result.id()).isEqualTo(propertyId);
        assertThat(result.name()).isEqualTo("천호 이너스모텔");
    }

    @Test
    @DisplayName("없는 id를 조회했을 때 오류를 확인할 수 있습니다")
    void findWrongPropertyTest(){
        assertThatThrownBy(() -> propertyService.findById(Long.MAX_VALUE))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROPERTY_NOT_FOUND);
    }

    @Test
    @DisplayName("수정 후 나머지 필드가 유지되는지 확인할 수 있습니다")
    void updatePropertyTest(){
        PropertyUpdateRequest updateRequest = new PropertyUpdateRequest();
        updateRequest.setPhone("010-9999-9999");

        propertyService.update(propertyId, updateRequest);
        PropertyResponse result = propertyService.findById(propertyId);

        assertThat(result.phone()).isEqualTo("010-9999-9999");
        assertThat(result.name()).isEqualTo(request.name());
    }

    @Test
    @DisplayName("수정할 필드가 하나도 없을 때 오류를 발생시킵니다")
    void updateEmptyRequestTest(){
        PropertyUpdateRequest updateRequest = new PropertyUpdateRequest();

        assertThatThrownBy(() -> propertyService.update(propertyId, updateRequest))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_INPUT);
    }

    @Test
    @DisplayName("수정할 숙소가 없을 때 오류를 발생시킵니다")
    void updateWrongPropertyTest(){
        PropertyUpdateRequest updateRequest = new PropertyUpdateRequest();
        updateRequest.setPhone("010-9999-9999");

        assertThatThrownBy(() -> propertyService.update(Long.MAX_VALUE, updateRequest))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROPERTY_NOT_FOUND);
    }

    @Test
    @DisplayName("삭제 후 조회 시 오류를 발생시킵니다")
    void deleteById_NotFound_Test(){
        propertyService.deleteById(propertyId);
        assertThatThrownBy(() -> propertyService.findById(propertyId))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROPERTY_NOT_FOUND);
    }

    @Test
    @DisplayName("없는 id를 삭제 시 오류를 발생시킵니다")
    void deleteWrongIdTest(){
        assertThatThrownBy(() -> propertyService.deleteById(Long.MAX_VALUE))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROPERTY_NOT_FOUND);
    }

    @Test
    @DisplayName("객실 타입이 있는 숙소를 삭제 시 오류를 발생시킵니다.")
    void delete_PropertyWithRoomTypes_Test(){
        roomTypeService.create(propertyId, new RoomTypeRequest("디럭스", 10, 2, 4, null));
        assertThatThrownBy(() -> propertyService.deleteById(propertyId))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROPERTY_HAS_ROOM_TYPES);
    }
}
