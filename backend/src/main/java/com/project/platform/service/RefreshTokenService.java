package com.project.platform.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.RefreshToken;
import com.project.platform.entity.User;
import com.project.platform.exception.InvalidRefreshTokenException;
import com.project.platform.repository.RefreshTokenRepository;
import com.project.platform.repository.UserRepository;

@Service
public class RefreshTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final long refreshExpiration;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            UserRepository userRepository,
            @Value("${app.jwt.refresh-expiration}") long refreshExpiration) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.refreshExpiration = refreshExpiration;
    }

    @Transactional
    public String createRefreshToken(UUID userId) {

        User user = userRepository.findById(userId)
                .filter(account -> Boolean.TRUE.equals(account.getEnabled()))
                .orElseThrow(() ->
                        new InvalidRefreshTokenException("Account is unavailable."));

        String rawToken = generateSecureToken();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(user.getId());
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpiresAt(
                Instant.now().plusMillis(refreshExpiration));

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Transactional
    public RefreshTokenResult rotateRefreshToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidRefreshTokenException(
                    "Refresh token is missing.");
        }

        String oldHash = hashToken(rawToken);

        RefreshToken existing = refreshTokenRepository
                .findByTokenHash(oldHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Invalid refresh token."));

        Instant now = Instant.now();

        if (existing.getRevokedAt() != null
                || !existing.getExpiresAt().isAfter(now)) {

            throw new InvalidRefreshTokenException(
                    "Refresh token has expired or been revoked. Please log in again.");
        }

        User user = userRepository.findById(existing.getUserId())
                .filter(account -> Boolean.TRUE.equals(account.getEnabled()))
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Account is unavailable. Please log in again."));

        String newRawToken = generateSecureToken();
        String newHash = hashToken(newRawToken);

        existing.setRevokedAt(now);
        existing.setReplacedByTokenHash(newHash);

        refreshTokenRepository.save(existing);

        RefreshToken replacement = new RefreshToken();
        replacement.setUserId(user.getId());
        replacement.setTokenHash(newHash);
        replacement.setExpiresAt(
                now.plusMillis(refreshExpiration));

        refreshTokenRepository.save(replacement);

        return new RefreshTokenResult(user, newRawToken);
    }

    @Transactional
    public void revokeRefreshToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        refreshTokenRepository.revokeToken(
                hashToken(rawToken),
                Instant.now());
    }

    private String generateSecureToken() {

        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable.", exception);
        }
    }

    public record RefreshTokenResult(
            User user,
            String refreshToken) {
    }
}