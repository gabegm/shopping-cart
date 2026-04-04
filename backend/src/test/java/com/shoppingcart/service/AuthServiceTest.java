package com.shoppingcart.service;

import com.shoppingcart.config.JwtProperties;
import com.shoppingcart.config.JwtTokenProvider;
import com.shoppingcart.dto.request.LoginRequest;
import com.shoppingcart.dto.request.RegisterRequest;
import com.shoppingcart.dto.response.AuthResponse;
import com.shoppingcart.exception.BadRequestException;
import com.shoppingcart.model.Role;
import com.shoppingcart.model.UserAccount;
import com.shoppingcart.repository.UserRepository;
import com.shoppingcart.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthServiceTest {

    @Mock UserRepository    userRepository;
    @Mock PasswordEncoder   passwordEncoder;
    @Mock JwtTokenProvider  tokenProvider;
    @Mock JwtProperties     jwtProperties;
    @Mock HttpServletResponse response;
    @InjectMocks AuthService authService;

    private final UUID      accountId = UUID.randomUUID();
    private final UUID      typeId    = UUID.randomUUID();
    private final UUID      roleId    = UUID.randomUUID();
    private final String    TOKEN     = "mock.jwt.token";

    private UserAccount activeAccount(String username, String hashedPw) {
        return new UserAccount(accountId, username, hashedPw, true);
    }

    @BeforeEach
    void setupJwt() {
        when(jwtProperties.cookieName()).thenReturn("jwt");
        when(jwtProperties.expirationMs()).thenReturn(86_400_000L);
        when(jwtProperties.cookieSecure()).thenReturn(false);
    }

    // ── login ─────────────────────────────────────────────────────────────────

    @Test
    void login_withValidCredentials_returnsAuthResponse() {
        when(userRepository.findAccountByUsername("alice"))
                .thenReturn(Optional.of(activeAccount("alice", "hashed")));
        when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);
        when(userRepository.findRolesByAccountId(accountId))
                .thenReturn(List.of(new Role(roleId, "USR", "User", true)));
        when(tokenProvider.generateToken("alice", List.of("USR"))).thenReturn(TOKEN);

        AuthResponse res = authService.login(new LoginRequest("alice", "secret"), response);

        assertThat(res.username()).isEqualTo("alice");
        assertThat(res.roles()).containsExactly("USR");
        verify(response).addHeader(eq(HttpHeaders.SET_COOKIE),
                argThat(h -> h.contains("jwt=") && h.contains("HttpOnly") && h.contains("SameSite=Strict")));
    }

    @Test
    void login_withUnknownUsername_throwsBadRequest() {
        when(userRepository.findAccountByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("ghost", "pw"), response))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid");
    }

    @Test
    void login_withDisabledAccount_throwsBadRequest() {
        var disabled = new UserAccount(accountId, "disabled", "hashed", false);
        when(userRepository.findAccountByUsername("disabled")).thenReturn(Optional.of(disabled));

        assertThatThrownBy(() -> authService.login(new LoginRequest("disabled", "pw"), response))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("disabled");
    }

    @Test
    void login_withWrongPassword_throwsBadRequest() {
        when(userRepository.findAccountByUsername("alice"))
                .thenReturn(Optional.of(activeAccount("alice", "hashed")));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("alice", "wrong"), response))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid");
    }

    // ── register ──────────────────────────────────────────────────────────────

    @Test
    void register_withValidData_createsUserAndReturnsAuthResponse() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.findDefaultUserTypeId()).thenReturn(Optional.of(typeId));
        when(userRepository.findDefaultRoleId()).thenReturn(Optional.of(roleId));
        when(passwordEncoder.encode("pass")).thenReturn("$hashed");
        when(userRepository.createAccount("newuser", "$hashed")).thenReturn(accountId);
        when(tokenProvider.generateToken(eq("newuser"), any())).thenReturn(TOKEN);

        var req = new RegisterRequest("newuser", "pass", "new@example.com",
                "New", "User", null, null, 0, null, null, typeId.toString());
        AuthResponse res = authService.register(req, response);

        assertThat(res.username()).isEqualTo("newuser");
        assertThat(res.roles()).containsExactly("USR");
        verify(userRepository).createAccount("newuser", "$hashed");
        verify(userRepository).assignRole(accountId, roleId);
    }

    @Test
    void register_withDuplicateUsername_throwsBadRequest() {
        when(userRepository.existsByUsername("taken")).thenReturn(true);

        var req = new RegisterRequest("taken", "pass", "x@x.com",
                "A", "B", null, null, 0, null, null, typeId.toString());
        assertThatThrownBy(() -> authService.register(req, response))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Username");
    }

    @Test
    void register_withDuplicateEmail_throwsBadRequest() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("dup@example.com")).thenReturn(true);

        var req = new RegisterRequest("newuser", "pass", "dup@example.com",
                "A", "B", null, null, 0, null, null, typeId.toString());
        assertThatThrownBy(() -> authService.register(req, response))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Email");
    }

    // ── logout ────────────────────────────────────────────────────────────────

    @Test
    void logout_clearsCookieWithZeroMaxAge() {
        authService.logout(response);

        verify(response).addHeader(eq(HttpHeaders.SET_COOKIE),
                argThat(h -> h.contains("jwt=") && h.contains("Max-Age=0") && h.contains("HttpOnly")));
    }
}
