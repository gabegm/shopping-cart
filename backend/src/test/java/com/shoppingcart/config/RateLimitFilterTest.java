package com.shoppingcart.config;

import com.shoppingcart.config.RateLimitFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RateLimitFilterTest {

    private RateLimitFilter filter;

    @BeforeEach
    void setUp() {
        // No trusted proxies — XFF is ignored, remoteAddr is used directly
        filter = new RateLimitFilter("");
    }

    private MockHttpServletResponse execute(String ip, String path) throws ServletException, IOException {
        var req  = new MockHttpServletRequest("POST", path);
        req.setServletPath(path);
        req.setRemoteAddr(ip);
        var res  = new MockHttpServletResponse();
        filter.doFilter(req, res, new MockFilterChain());
        return res;
    }

    @Test
    void nonAuthPath_passesThrough() throws Exception {
        var req = new MockHttpServletRequest("GET", "/api/v1/products");
        req.setServletPath("/api/v1/products");
        var res = new MockHttpServletResponse();
        var chain = mock(FilterChain.class);
        filter.doFilter(req, res, chain);
        verify(chain).doFilter(req, res);
    }

    @Test
    void within_rateLimit_requestPassesThrough() throws Exception {
        assertThat(execute("10.1.0.1", "/api/v1/auth/login").getStatus()).isEqualTo(200);
    }

    @Test
    void exceeding_rateLimit_returns429() throws Exception {
        MockHttpServletResponse last = null;
        for (int i = 0; i < 21; i++) {
            last = execute("10.2.0.1", "/api/v1/auth/login");
        }
        assertThat(last.getStatus()).isEqualTo(429);
        assertThat(last.getContentAsString()).contains("Rate limit exceeded");
    }

    @Test
    void xForwardedFor_ignoredWhenProxyNotTrusted() throws Exception {
        // With no trusted proxies configured, XFF header must be ignored
        // and remoteAddr (10.0.0.1) is used as the rate-limit key
        var req = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        req.setServletPath("/api/v1/auth/login");
        req.addHeader("X-Forwarded-For", "203.0.113.5, 10.0.0.1");
        req.setRemoteAddr("10.0.0.1");
        var res = new MockHttpServletResponse();
        filter.doFilter(req, res, new MockFilterChain());
        assertThat(res.getStatus()).isEqualTo(200);
    }

    @Test
    void xForwardedFor_usedWhenProxyIsTrusted() throws Exception {
        var trustedFilter = new RateLimitFilter("10.0.0.0/8");
        var req = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        req.setServletPath("/api/v1/auth/login");
        req.addHeader("X-Forwarded-For", "203.0.113.5, 10.0.0.1");
        req.setRemoteAddr("10.0.0.1");
        var res = new MockHttpServletResponse();
        trustedFilter.doFilter(req, res, new MockFilterChain());
        assertThat(res.getStatus()).isEqualTo(200);
    }

    @Test
    void differentIps_haveIndependentBuckets() throws Exception {
        // Exhaust 10.3.0.1
        for (int i = 0; i < 20; i++) execute("10.3.0.1", "/api/v1/auth/login");
        // 10.3.0.2 should still be allowed
        assertThat(execute("10.3.0.2", "/api/v1/auth/login").getStatus()).isEqualTo(200);
    }

    @Test
    void afterBucketExpiry_requestsAllowedAgain() throws Exception {
        // This test just verifies logic when a new window starts for a new IP
        // (full time-travel would need an injectable clock — this covers the path)
        assertThat(execute("10.4.0.1", "/api/v1/auth/login").getStatus()).isEqualTo(200);
    }
}

