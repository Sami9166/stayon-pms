package com.stayon.pms.property;

import com.stayon.pms.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@Import(TestcontainersConfiguration.class)
@Transactional
public class PropertyRepositoryTest {
    @Autowired
    PropertyRepository propertyRepository;

    @Test
    void findById() {
        Property p  = Property.builder()
                .name("천호 이너스 모텔")
                .address("서울특별시 강동구 올림픽로72길 19")
                .propertyType(PropertyType.MOTEL)
                .cleaningMinutes(30)
                .holdMinutes(30)
                .penaltyRate(new BigDecimal("0.30"))
                .build();
        Long id = propertyRepository.save(p);
        Optional<Property> result = propertyRepository.findById(id);

        assertThat(result).isPresent();
        Property found = result.get();

        assertThat(found.id()).isEqualTo(id);
        assertThat(found.name()).isEqualTo("천호 이너스 모텔");
        assertThat(found.propertyType()).isEqualTo(PropertyType.MOTEL);
        assertThat(found.cleaningMinutes()).isEqualTo(30);
        assertThat(found.holdMinutes()).isEqualTo(30);
        assertThat(found.penaltyRate()).isEqualByComparingTo("0.30");
        assertThat(found.phone()).isNull();
        assertThat(found.createdAt()).isNotNull();
    }
}
