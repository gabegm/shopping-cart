package com.shoppingcart;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Smoke test — verifies that the Spring application context starts without errors.
 *
 * Uses a dummy datasource with deferred connection validation (initialization-fail-timeout=-1)
 * and Flyway disabled so no Docker or real database is required. This catches wiring errors,
 * missing beans, invalid configuration, and circular dependencies early in CI.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:postgresql://localhost:15432/unavailable",
        "spring.datasource.username=test",
        "spring.datasource.password=test",
        "spring.datasource.hikari.initialization-fail-timeout=-1",
        "spring.flyway.enabled=false",
        "app.jwt.secret=smoke-test-secret-key-must-be-at-least-256-bits-long-padding",
        "app.jwt.cookie-secure=false",
        "spring.mail.host=localhost",
        "spring.mail.port=1025",
        "spring.mail.properties.mail.smtp.auth=false",
        "spring.mail.properties.mail.smtp.starttls.enable=false",
})
class SmokeTest {

    @Autowired
    private ApplicationContext context;

    @Test
    void contextLoads() {
        assertThat(context).isNotNull();
    }

    @Test
    void keyBeansArePresent() {
        assertThat(context.containsBean("securityConfig")).isTrue();
        assertThat(context.containsBean("jwtTokenProvider")).isTrue();
        assertThat(context.containsBean("productController")).isTrue();
        assertThat(context.containsBean("cartController")).isTrue();
        assertThat(context.containsBean("orderController")).isTrue();
        assertThat(context.containsBean("userController")).isTrue();
        assertThat(context.containsBean("authController")).isTrue();
    }
}
