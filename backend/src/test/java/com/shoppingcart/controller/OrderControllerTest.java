package com.shoppingcart.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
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
        ResponseEntity<Object> res = rest.get().uri("/api/v1/orders")
                .headers(h -> h.addAll(authHeaders))
                .retrieve().toEntity(Object.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void listOrders_whenUnauthenticated_returns401() {
        ResponseEntity<String> res = rest.get().uri("/api/v1/orders")
                .retrieve().toEntity(String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void checkout_withEmptyCart_returns400() {
        ResponseEntity<Map> res = rest.post().uri("/api/v1/orders/checkout")
                .headers(h -> h.addAll(authHeaders))
                .retrieve().toEntity(new ParameterizedTypeReference<>() {});
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}

