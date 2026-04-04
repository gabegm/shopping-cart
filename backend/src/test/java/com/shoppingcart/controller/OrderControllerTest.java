package com.shoppingcart.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
class OrderControllerTest extends AbstractIntegrationTest {

    @Autowired TestRestTemplate rest;

    private HttpHeaders authHeaders;

    @BeforeEach
    void setUp() {
        var body = Map.of("username", "orderuser", "password", "Password1!",
                "email", "order@example.com", "firstName", "Order", "lastName", "User");
        rest.postForEntity("/api/v1/auth/register", body, Map.class);

        ResponseEntity<Map> login = rest.postForEntity(
                "/api/v1/auth/login",
                Map.of("username", "orderuser", "password", "Password1!"), Map.class);

        authHeaders = new HttpHeaders();
        String cookie = login.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        if (cookie != null) authHeaders.set(HttpHeaders.COOKIE, cookie);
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
