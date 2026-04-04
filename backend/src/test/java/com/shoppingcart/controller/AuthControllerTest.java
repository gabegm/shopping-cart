package com.shoppingcart.controller;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
class AuthControllerTest extends AbstractIntegrationTest {

    @Autowired
    TestRestTemplate rest;

    @Test
    void register_thenLogin_returnsUsernameAndRoles() {
        // Register
        var registerBody = Map.of(
                "username", "testuser",
                "password", "Password1!",
                "email",    "testuser@example.com",
                "firstName","Test",
                "lastName", "User"
        );
        ResponseEntity<Map> registerRes = rest.postForEntity(
                "/api/v1/auth/register", registerBody, Map.class);
        assertThat(registerRes.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Login
        var loginBody = Map.of("username", "testuser", "password", "Password1!");
        ResponseEntity<Map> loginRes = rest.postForEntity(
                "/api/v1/auth/login", loginBody, Map.class);
        assertThat(loginRes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginRes.getBody()).containsKey("username");
        assertThat(loginRes.getBody()).containsKey("roles");
    }

    @Test
    void login_withWrongPassword_returns401() {
        var loginBody = Map.of("username", "nobody", "password", "wrong");
        ResponseEntity<Map> res = rest.postForEntity(
                "/api/v1/auth/login", loginBody, Map.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void register_withDuplicateUsername_returns400() {
        var body = Map.of("username", "dupuser", "password", "Password1!",
                "email", "dup@example.com", "firstName", "Dup", "lastName", "User");
        rest.postForEntity("/api/v1/auth/register", body, Map.class);
        ResponseEntity<Map> res = rest.postForEntity("/api/v1/auth/register", body, Map.class);
        assertThat(res.getStatusCode().is4xxClientError()).isTrue();
    }
}
