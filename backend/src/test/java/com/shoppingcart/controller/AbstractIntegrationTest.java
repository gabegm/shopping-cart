package com.shoppingcart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Base class for integration tests.
 * Starts a real PostgreSQL container via Testcontainers and wires it into
 * Spring's datasource — Flyway migrations run automatically.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public abstract class AbstractIntegrationTest {

    /** Town UUID inserted by V4__bootstrap_data.sql — always available in tests. */
    protected static final String DEFAULT_TOWN_ID = "44444444-0000-0000-0000-000000000001";

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("shoppingcart_test")
                    .withUsername("test")
                    .withPassword("test");

    @LocalServerPort
    protected int port;

    @Autowired
    protected TestRestTemplate rest;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",      POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("app.jwt.secret",
                () -> "test-secret-key-must-be-at-least-256-bits-long-padding-here");
        registry.add("app.jwt.expiration-ms", () -> "86400000");
        registry.add("spring.mail.host", () -> "localhost");
        registry.add("spring.mail.port", () -> "1025");
        registry.add("spring.mail.properties.mail.smtp.auth", () -> "false");
        registry.add("spring.mail.properties.mail.smtp.starttls.enable", () -> "false");
    }

    /**
     * Registers a user with all required fields, logs in, and returns headers
     * containing the JWT cookie and XSRF-TOKEN for use in subsequent requests.
     */
    protected HttpHeaders registerAndLogin(String username, String password, String email) {
        var body = Map.ofEntries(
            Map.entry("username", username),
            Map.entry("password", password),
            Map.entry("email",    email),
            Map.entry("firstName", "Test"),
            Map.entry("lastName",  "User"),
            Map.entry("dob",       "1990-01-01"),
            Map.entry("gender",    "Male"),
            Map.entry("contact",   12345678),
            Map.entry("house",     "1"),
            Map.entry("street",    "Test St"),
            Map.entry("townId",    DEFAULT_TOWN_ID)
        );
        rest.postForEntity("/api/v1/auth/register", body, Map.class);

        ResponseEntity<Map> loginRes = rest.postForEntity(
                "/api/v1/auth/login",
                Map.of("username", username, "password", password), Map.class);

        return authHeadersFrom(loginRes);
    }

    /**
     * Extracts auth headers from a login response:
     * - Cookie header containing all cookies (jwt + XSRF-TOKEN)
     * - X-XSRF-TOKEN header for CSRF validation on mutating requests
     */
    protected static HttpHeaders authHeadersFrom(ResponseEntity<?> loginResponse) {
        HttpHeaders headers = new HttpHeaders();
        List<String> setCookies = loginResponse.getHeaders().get(HttpHeaders.SET_COOKIE);
        if (setCookies == null) return headers;

        // Combine all cookies (jwt + XSRF-TOKEN) into a single Cookie header
        String cookieHeader = setCookies.stream()
                .map(c -> c.split(";")[0])
                .collect(Collectors.joining("; "));
        headers.set(HttpHeaders.COOKIE, cookieHeader);

        // Extract XSRF token value for the X-XSRF-TOKEN header (required on POST/PUT/DELETE)
        setCookies.stream()
                .filter(c -> c.startsWith("XSRF-TOKEN="))
                .findFirst()
                .map(c -> c.split(";")[0].substring("XSRF-TOKEN=".length()))
                .ifPresent(token -> headers.set("X-XSRF-TOKEN", token));

        return headers;
    }
}
