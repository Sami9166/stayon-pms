package com.stayon.pms;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;

/* test 전용 설정 클래스. @Bean 넣으면 test용 빈이 등록됨.
    자동 스캔이 아니라서 @Import(TestcontainersConfiguration.class)로 가져와야함
    proxyBeanMethods: true면 Spring이 이 클래스를 프록시로 감쌈.
    다른 @Bean을 호출해도 같은 객체를 돌려주기 위함임.
    bean이 testcontainers면 start 자동 호출. 바로 flyway가 연결됨.
*/
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    // 컨테이너는 실행될 때마다 랜덤 포트로 뜸.그래서 boot가 읽어서 계정이랑 비번 넣어줌.
    MySQLContainer mySQLContainer() {
        return new MySQLContainer("mysql:8.4")
                .withUrlParam("rewriteBatchedStatements", "true");  // application.yaml과 같은 설정
    }
}
