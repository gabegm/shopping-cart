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
class UserControllerTest extends AbstractIntegrationTest {

    @Autowired TestRestTemplate rest;

    private HttpHeaders authHeaders;

    @BeforeEach
    void setUp() {
        var body = Map.of("username", "profileuser", "password", "Password1!",
                "email", "profile@example.com", "firstName", "Profile", "lastName", "User");
        rest.postForEntity("/api/v1/auth/register", body, Map.class);

        ResponseEntity<Map> login = rest.postForEntity(
                "/api/v1/auth/login",
                Map.of("username", "profileuser", "password", "Password1!"), Map.class);

        authHeaders = new HttpHeaders();
        String cookie = login.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        if (cookie != null) authHeaders.set(HttpHeaders.COOKIE, cookie);
    }

    @Test
    void getProfile_whenAuthenticated_returnsUsernameField() {
        var req = new HttpEntity<>(authHeaders);
        ResponseEntity<Map> res = rest.exchange("/api/v1/users/me", HttpMethod.GET, req, Map.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody()).containsKey("username");
    }

    @Test
    void getProfile_whenUnauthenticated_returns401() {
        ResponseEntity<String> res = rest.getForEntity("/api/v1/users/me", String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void updateProfile_withValidPayload_returns200() {
        var payload = Map.of(
                "email", "profile@example.com",
                "firstName", "Updated",
                "lastName", "User",
                "contact", 123456789,
                "dob", "1990-01-01",
                "gender", "M",
                "house", "1",
                "street", "Main St"
        );
        var req = new HttpEntity<>(payload, authHeaders);
        ResponseEntity<Map> res = rest.exchange("/api/v1/users/me", HttpMethod.PUT, req, Map.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody()).containsEntry("firstName", "Updated");
    }
}
