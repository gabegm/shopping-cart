package com.shoppingcart.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
class OrderControllerTest extends AbstractIntegrationTest {

    private HttpHeaders authHeaders;

    @BeforeEach
    void setUp() {
        authHeaders = registerAndLogin("orderuser", "Password1!", "order@example.com");
    }

    @Test
    void listOrders_whenAuthenticated_returns200() {
        var req = new HttpEntity<>(authHeaders);
        ResponseEntity<Object> res = rest.exchange("/api/v1/orders", HttpMethod.GET, req, Object.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void listOrders_whenUnauthenticated_returns401() {
        ResponseEntity<String> res = rest.getForEntity("/api/v1/orders", String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void checkout_withEmptyCart_returns400() {
        var req = new HttpEntity<>(authHeaders);
        ResponseEntity<Map> res = rest.exchange("/api/v1/orders/checkout", HttpMethod.POST, req, Map.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
