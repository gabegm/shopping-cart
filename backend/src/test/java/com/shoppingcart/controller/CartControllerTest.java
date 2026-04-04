package com.shoppingcart.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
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
        ResponseEntity<Map> res = rest.get().uri("/api/v1/cart")
                .headers(h -> h.addAll(authHeaders))
                .retrieve().toEntity(new ParameterizedTypeReference<>() {});
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody()).containsKey("items");
    }

    @Test
    void getCart_unauthenticated_returns401() {
        ResponseEntity<String> res = rest.get().uri("/api/v1/cart")
                .retrieve().toEntity(String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}

