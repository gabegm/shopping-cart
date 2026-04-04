package com.shoppingcart.controller;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
class AuthControllerTest extends AbstractIntegrationTest {

    @Test
    void register_thenLogin_returnsUsernameAndRoles() {
        var registerBody = Map.ofEntries(
                Map.entry("username",  "testuser"),
                Map.entry("password",  "Password1!"),
                Map.entry("email",     "testuser@example.com"),
                Map.entry("firstName", "Test"),
                Map.entry("lastName",  "User"),
                Map.entry("dob",       "1990-01-01"),
                Map.entry("gender",    "Male"),
                Map.entry("contact",   12345678),
                Map.entry("house",     "1"),
                Map.entry("street",    "Test St"),
                Map.entry("townId",    DEFAULT_TOWN_ID)
        );
        ResponseEntity<Map> registerRes = rest.post().uri("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(registerBody)
                .retrieve().toEntity(new ParameterizedTypeReference<>() {});
        assertThat(registerRes.getStatusCode()).isEqualTo(HttpStatus.OK);

        var loginBody = Map.of("username", "testuser", "password", "Password1!");
        ResponseEntity<Map> loginRes = rest.post().uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(loginBody)
                .retrieve().toEntity(new ParameterizedTypeReference<>() {});
        assertThat(loginRes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginRes.getBody()).containsKey("username");
        assertThat(loginRes.getBody()).containsKey("roles");
    }

    @Test
    void login_withWrongPassword_returns400() {
        var loginBody = Map.of("username", "nobody", "password", "wrong");
        ResponseEntity<Map> res = rest.post().uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(loginBody)
                .retrieve().toEntity(new ParameterizedTypeReference<>() {});
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void register_withDuplicateUsername_returns400() {
        var body = Map.ofEntries(
                Map.entry("username",  "dupuser"),
                Map.entry("password",  "Password1!"),
                Map.entry("email",     "dup@example.com"),
                Map.entry("firstName", "Dup"),
                Map.entry("lastName",  "User"),
                Map.entry("dob",       "1990-01-01"),
                Map.entry("gender",    "Male"),
                Map.entry("contact",   12345678),
                Map.entry("house",     "1"),
                Map.entry("street",    "Test St"),
                Map.entry("townId",    DEFAULT_TOWN_ID)
        );
        rest.post().uri("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body).retrieve().toBodilessEntity();
        ResponseEntity<Map> res = rest.post().uri("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve().toEntity(new ParameterizedTypeReference<>() {});
        assertThat(res.getStatusCode().is4xxClientError()).isTrue();
    }
}

