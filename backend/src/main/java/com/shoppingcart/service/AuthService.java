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
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final JwtProperties jwtProperties;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider,
                       JwtProperties jwtProperties) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.jwtProperties = jwtProperties;
    }

    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        UserAccount account = userRepository.findAccountByUsername(request.username())
                .orElseThrow(() -> new BadRequestException("Invalid username or password"));

        if (!account.active()) {
            throw new BadRequestException("Account is disabled");
        }
        if (!passwordEncoder.matches(request.password(), account.password())) {
            throw new BadRequestException("Invalid username or password");
        }

        List<String> roles = userRepository.findRolesByAccountId(account.id())
                .stream().map(Role::code).toList();

        String token = tokenProvider.generateToken(account.username(), roles);
        addJwtCookie(response, token);

        return new AuthResponse(account.username(), roles);
    }

    public AuthResponse register(RegisterRequest request, HttpServletResponse response) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BadRequestException("Username already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already registered");
        }

        UUID defaultUserTypeId = userRepository.findDefaultUserTypeId()
                .orElseThrow(() -> new BadRequestException("No user type configured"));
        UUID defaultRoleId = userRepository.findDefaultRoleId()
                .orElseThrow(() -> new BadRequestException("No default role configured"));

        String hashed = passwordEncoder.encode(request.password());
        UUID accountId = userRepository.createAccount(request.username(), hashed);
        userRepository.createUser(
                accountId, defaultUserTypeId,
                request.email(), request.firstName(), request.lastName(),
                request.contact(), request.dob(), request.gender(),
                request.house(), request.street(), UUID.fromString(request.townId())
        );
        userRepository.assignRole(accountId, defaultRoleId);

        List<String> roles = List.of("USR");
        String token = tokenProvider.generateToken(request.username(), roles);
        addJwtCookie(response, token);

        return new AuthResponse(request.username(), roles);
    }

    public void logout(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(jwtProperties.cookieName(), "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .secure(jwtProperties.cookieSecure())
                .sameSite("Strict")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void addJwtCookie(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from(jwtProperties.cookieName(), token)
                .httpOnly(true)
                .path("/")
                .maxAge(jwtProperties.expirationMs() / 1000)
                .secure(jwtProperties.cookieSecure())
                .sameSite("Strict")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
