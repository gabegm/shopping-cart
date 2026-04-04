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
class CartControllerTest extends AbstractIntegrationTest {

    @Autowired
    TestRestTemplate rest;

    private HttpHeaders authHeaders;

    @BeforeEach
    void setUp() {
        // Register + login to get a session cookie
        var body = Map.of("username", "cartuser", "password", "Password1!",
                "email", "cart@example.com", "firstName", "Cart", "lastName", "User");
        rest.postForEntity("/api/v1/auth/register", body, Map.class);

        ResponseEntity<Map> loginRes = rest.postForEntity(
                "/api/v1/auth/login",
                Map.of("username", "cartuser", "password", "Password1!"),
                Map.class);

        authHeaders = new HttpHeaders();
        String cookie = loginRes.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        if (cookie != null) authHeaders.set(HttpHeaders.COOKIE, cookie);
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
