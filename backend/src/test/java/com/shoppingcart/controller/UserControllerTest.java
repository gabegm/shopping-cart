package com.shoppingcart.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
class UserControllerTest extends AbstractIntegrationTest {

    private HttpHeaders authHeaders;

    @BeforeEach
    void setUp() {
        authHeaders = registerAndLogin("profileuser", "Password1!", "profile@example.com");
    }

    @Test
    void getProfile_whenAuthenticated_returnsUsernameField() {
        ResponseEntity<Map> res = rest.get().uri("/api/v1/users/me")
                .headers(h -> h.addAll(authHeaders))
                .retrieve().toEntity(new ParameterizedTypeReference<>() {});
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody()).containsKey("username");
    }

    @Test
    void getProfile_whenUnauthenticated_returns401() {
        ResponseEntity<String> res = rest.get().uri("/api/v1/users/me")
                .retrieve().toEntity(String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void updateProfile_withValidPayload_returns200() {
        var payload = Map.of(
                "email",     "profile@example.com",
                "firstName", "Updated",
                "lastName",  "User",
                "contact",   123456789,
                "dob",       "1990-01-01",
                "gender",    "Male",
                "house",     "1",
                "street",    "Main St",
                "townId",    DEFAULT_TOWN_ID
        );
        ResponseEntity<Map> res = rest.put().uri("/api/v1/users/me")
                .headers(h -> h.addAll(authHeaders))
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve().toEntity(new ParameterizedTypeReference<>() {});
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody()).containsEntry("firstName", "Updated");
    }
}

