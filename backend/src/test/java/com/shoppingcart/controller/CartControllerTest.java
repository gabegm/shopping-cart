package com.shoppingcart.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
class CartControllerTest extends AbstractIntegrationTest {

    private HttpHeaders authHeaders;

    @BeforeEach
    void setUp() {
        authHeaders = registerAndLogin("cartuser", "Password1!", "cart@example.com");
    }

    @Test
    void getCart_whenEmpty_returnsEmptyCart() {
        var req = new HttpEntity<>(authHeaders);
        ResponseEntity<Map> res = rest.exchange(
                "/api/v1/cart", HttpMethod.GET, req, Map.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody()).containsKey("items");
    }

    @Test
    void getCart_unauthenticated_returns401() {
        ResponseEntity<String> res = rest.getForEntity("/api/v1/cart", String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
