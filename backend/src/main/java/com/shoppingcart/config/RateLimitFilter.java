package com.shoppingcart.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.InetAddress;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Sliding-window rate limiter for authentication endpoints.
 * 20 requests per IP per minute — enough for genuine users,
 * tight enough to slow credential-stuffing attacks.
 *
 * X-Forwarded-For is only trusted when the direct request arrives from a
 * configured trusted-proxy CIDR, preventing header-spoofing bypasses.
 * The Caffeine cache automatically evicts stale windows to prevent memory leaks.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int  LIMIT         = 20;
    private static final long WINDOW_SECONDS = 60L;

    private final List<String> trustedProxyCidrs;

    private record Window(AtomicInteger count, long resetAtMillis) {}

    private final Cache<String, Window> windows = Caffeine.newBuilder()
            .expireAfterWrite(WINDOW_SECONDS * 2, TimeUnit.SECONDS)
            .maximumSize(50_000)
            .build();

    public RateLimitFilter(
            @Value("${app.security.trusted-proxy-cidrs:}") String trustedProxyCidrsRaw) {
        this.trustedProxyCidrs = trustedProxyCidrsRaw.isBlank()
                ? List.of()
                : List.of(trustedProxyCidrsRaw.split(","));
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        return !req.getServletPath().startsWith("/api/v1/auth/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        String ip  = resolveIp(req);
        long   now = System.currentTimeMillis();

        Window window = windows.get(ip, k ->
                new Window(new AtomicInteger(0), now + WINDOW_SECONDS * 1000));

        // Reset expired window inline
        if (window == null || now >= window.resetAtMillis()) {
            window = new Window(new AtomicInteger(0), now + WINDOW_SECONDS * 1000);
            windows.put(ip, window);
        }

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
        String remoteAddr = req.getRemoteAddr();
        if (!trustedProxyCidrs.isEmpty() && isTrustedProxy(remoteAddr)) {
            String forwarded = req.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
        }
        return remoteAddr;
    }

    private boolean isTrustedProxy(String remoteAddr) {
        try {
            InetAddress addr = InetAddress.getByName(remoteAddr);
            for (String cidr : trustedProxyCidrs) {
                if (matchesCidr(addr, cidr.trim())) return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    private boolean matchesCidr(InetAddress addr, String cidr) {
        try {
            if (!cidr.contains("/")) {
                return addr.equals(InetAddress.getByName(cidr));
            }
            String[] parts  = cidr.split("/");
            int      prefix = Integer.parseInt(parts[1]);
            InetAddress network = InetAddress.getByName(parts[0]);
            byte[] addrBytes = addr.getAddress();
            byte[] netBytes  = network.getAddress();
            if (addrBytes.length != netBytes.length) return false;
            int bits = prefix;
            for (int i = 0; i < addrBytes.length; i++) {
                if (bits <= 0) break;
                int mask = bits >= 8 ? 0xFF : (0xFF << (8 - bits)) & 0xFF;
                if ((addrBytes[i] & mask) != (netBytes[i] & mask)) return false;
                bits -= 8;
            }
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }
}
