package com.shoppingcart.controller;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Base class for integration tests.
 * The PostgreSQL container is started ONCE (via static initializer) and shared
 * across all test classes. This prevents Spring context recreation between
 * classes, which would add ~60 s of startup overhead per class.
 * <p>
 * When Docker is not available the container start is caught gracefully and
 * every test is skipped via {@code Assumptions.assumeTrue}.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class AbstractIntegrationTest {

    /** Town UUID inserted by V4__bootstrap_data.sql — always available in tests. */
    protected static final String DEFAULT_TOWN_ID = "44444444-0000-0000-0000-000000000001";

    // Start the container once for the entire test suite.
    // NOT annotated with @Container so JUnit/Testcontainers doesn't stop it
    // between test classes — stopping it would force a new container (new port)
    // and therefore a new Spring context for every class (~60 s each).
    static final PostgreSQLContainer<?> POSTGRES;
    private static final Throwable POSTGRES_START_ERROR;

    static {
        PostgreSQLContainer<?> container = null;
        Throwable error = null;
        try {
            container = new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("shoppingcart_test")
                    .withUsername("test")
                    .withPassword("test");
            container.start();
        } catch (Throwable t) {
            error = t;
        }
        POSTGRES = container;
        POSTGRES_START_ERROR = error;
    }

    @LocalServerPort
    protected int port;

    /** Shared RestClient — rebuilt before each test with the random server port. */
    protected RestClient rest;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        if (POSTGRES == null || !POSTGRES.isRunning()) {
            // Docker unavailable: configure an unreachable datasource and disable
            // Flyway so the Spring context can start. Tests are skipped via @BeforeEach.
            registry.add("spring.datasource.url",
                    () -> "jdbc:postgresql://localhost:15432/unavailable");
            registry.add("spring.datasource.username", () -> "test");
            registry.add("spring.datasource.password", () -> "test");
            registry.add("spring.flyway.enabled", () -> "false");
            registry.add("spring.datasource.hikari.initialization-fail-timeout", () -> "-1");
            return;
        }
        registry.add("spring.datasource.url",      POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("app.jwt.secret",
                () -> "test-secret-key-must-be-at-least-256-bits-long-padding-here");
        registry.add("app.jwt.expiration-ms", () -> "86400000");
        // Disable the Secure cookie flag so the JWT cookie is usable over plain HTTP.
        registry.add("app.jwt.cookie-secure", () -> "false");
        registry.add("spring.mail.host", () -> "localhost");
        registry.add("spring.mail.port", () -> "1025");
        registry.add("spring.mail.properties.mail.smtp.auth", () -> "false");
        registry.add("spring.mail.properties.mail.smtp.starttls.enable", () -> "false");
    }

    /** Skip the test if Docker was unavailable when the container tried to start. */
    @BeforeEach
    void requireDocker() {
        Assumptions.assumeTrue(
                POSTGRES != null && POSTGRES.isRunning(),
                "Docker not available — skipping integration test: " +
                (POSTGRES_START_ERROR != null ? POSTGRES_START_ERROR.getMessage() : "container not running")
        );
        // Build a RestClient that does NOT throw on 4xx/5xx so tests can assert on status codes.
        rest = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .defaultStatusHandler(status -> true, (req, res) -> {})
                .build();
    }

    /**
     * Registers a user with all required fields, logs in, and returns headers
     * containing the JWT cookie and XSRF-TOKEN for use in subsequent requests.
     */
    protected HttpHeaders registerAndLogin(String username, String password, String email) {
        var body = Map.ofEntries(
            Map.entry("username",  username),
            Map.entry("password",  password),
            Map.entry("email",     email),
            Map.entry("firstName", "Test"),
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
                .body(body)
                .retrieve().toBodilessEntity();

        ResponseEntity<Map> loginRes = rest.post().uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("username", username, "password", password))
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});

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

