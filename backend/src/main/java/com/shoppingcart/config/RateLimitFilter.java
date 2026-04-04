package com.shoppingcart.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Sliding-window rate limiter for authentication endpoints.
 * 20 requests per IP per minute — enough for genuine users,
 * tight enough to slow credential-stuffing attacks.
 * No external library needed; uses ConcurrentHashMap + expiry tracking.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int    LIMIT         = 20;
    private static final long   WINDOW_MILLIS = 60_000L;

    private record Window(AtomicInteger count, long resetAt) {}

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        return !req.getServletPath().startsWith("/api/v1/auth/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        String ip = resolveIp(req);
        long now = Instant.now().toEpochMilli();

        Window window = windows.compute(ip, (k, w) ->
                (w == null || now >= w.resetAt())
                        ? new Window(new AtomicInteger(0), now + WINDOW_MILLIS)
                        : w);

        if (window.count().incrementAndGet() <= LIMIT) {
            chain.doFilter(req, res);
        } else {
            res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            res.setContentType("application/json");
            res.getWriter().write("{\"status\":429,\"title\":\"Too Many Requests\"," +
                    "\"detail\":\"Rate limit exceeded. Please wait before retrying.\"}");
        }
    }

    private String resolveIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) return forwarded.split(",")[0].trim();
        return req.getRemoteAddr();
    }
}
