package com.project.platform.controller;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.project.platform.dto.AuthResponse;
import com.project.platform.dto.LoginRequest;
import com.project.platform.dto.RegisterRequest;
import com.project.platform.dto.UserResponse;
import com.project.platform.entity.User;
import com.project.platform.entity.UserRole;
import com.project.platform.repository.UserRoleRepository;
import com.project.platform.security.JwtService;
import com.project.platform.service.LoginService;
import com.project.platform.service.RefreshTokenService;
import com.project.platform.service.RegistrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String REFRESH_COOKIE = "refreshToken";
    private static final String REFRESH_HEADER = "X-Refresh-Request";

    private final RegistrationService registrationService;
    private final LoginService loginService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final UserRoleRepository userRoleRepository;
    private final long refreshExpiration;
    private final boolean refreshCookieSecure;

    public AuthController(
            RegistrationService registrationService,
            LoginService loginService,
            RefreshTokenService refreshTokenService,
            JwtService jwtService,
            UserRoleRepository userRoleRepository,
            @Value("${app.jwt.refresh-expiration}") long refreshExpiration,
            @Value("${app.jwt.refresh-cookie-secure:false}") boolean refreshCookieSecure) {

        this.registrationService = registrationService;
        this.loginService = loginService;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
        this.userRoleRepository = userRoleRepository;
        this.refreshExpiration = refreshExpiration;
        this.refreshCookieSecure = refreshCookieSecure;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse response = registrationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = loginService.login(request);

        String refreshToken =
                refreshTokenService.createRefreshToken(response.getUserId());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, createRefreshCookie(refreshToken).toString())
                .body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false)
            String refreshToken,
            @RequestHeader(name = REFRESH_HEADER, required = false)
            String refreshHeader) {

        validateRefreshRequest(refreshHeader);

        RefreshTokenService.RefreshTokenResult result =
                refreshTokenService.rotateRefreshToken(refreshToken);

        User user = result.user();

        List<UserRole> roles = userRoleRepository.findByUserId(user.getId());

        if (roles.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "No role is assigned to this account.");
        }

        String role = roles.get(0).getRole().getName();
        String accessToken = jwtService.generateToken(user.getEmail());

        AuthResponse response = new AuthResponse(
                accessToken,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                role);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        createRefreshCookie(result.refreshToken()).toString())
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false)
            String refreshToken,
            @RequestHeader(name = REFRESH_HEADER, required = false)
            String refreshHeader) {

        validateRefreshRequest(refreshHeader);

        refreshTokenService.revokeRefreshToken(refreshToken);

        return ResponseEntity.noContent()
                .header(
                        HttpHeaders.SET_COOKIE,
                        clearRefreshCookie().toString())
                .build();
    }

    private void validateRefreshRequest(String headerValue) {

        if (!"true".equals(headerValue)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid refresh request.");
        }
    }

    private ResponseCookie createRefreshCookie(String token) {

        return ResponseCookie.from(REFRESH_COOKIE, token)
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(Duration.ofMillis(refreshExpiration))
                .build();
    }

    private ResponseCookie clearRefreshCookie() {

        return ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(Duration.ZERO)
                .build();
    }
}