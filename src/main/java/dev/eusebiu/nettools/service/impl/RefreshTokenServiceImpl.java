package dev.eusebiu.nettools.service.impl;

import dev.eusebiu.nettools.dto.RefreshRequest;
import dev.eusebiu.nettools.dto.RefreshResponse;
import dev.eusebiu.nettools.entity.RefreshToken;
import dev.eusebiu.nettools.entity.User;
import dev.eusebiu.nettools.exception.InvalidRefreshTokenException;
import dev.eusebiu.nettools.exception.UserNotFoundException;
import dev.eusebiu.nettools.repository.RefreshTokenRepository;
import dev.eusebiu.nettools.repository.UserRepository;
import dev.eusebiu.nettools.security.JwtService;
import dev.eusebiu.nettools.service.RefreshTokenService;
import dev.eusebiu.nettools.util.HashUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Override
    @Transactional
    public String createRefreshToken(User user) {
        return saveRefreshToken(
                user,
                UUID.randomUUID(),
                Instant.now().plus(15, ChronoUnit.MINUTES)
        );
    }

    @Override
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public RefreshResponse refresh(RefreshRequest request) {
        if (request.refreshToken() == null || request.refreshToken().isBlank()) {
            throw new InvalidRefreshTokenException();
        }

        String tokenHash = HashUtils.sha256(request.refreshToken());

        var user = this.userRepository.findForUpdateByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidRefreshTokenException());

        var oldToken = this.refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidRefreshTokenException());

        Instant now = Instant.now();

        if (oldToken.getRevokedAt() != null) {
            this.refreshTokenRepository.revokeSession(oldToken.getSessionId(), now);
            throw new InvalidRefreshTokenException();
        }

        if (!now.isBefore(oldToken.getExpiresAt())
                || !Boolean.TRUE.equals(user.getEnabled())
                || !Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new InvalidRefreshTokenException();
        }

        oldToken.setRevokedAt(now);

        //creazione del nuovo token
        String refreshToken = saveRefreshToken(
                user,
                oldToken.getSessionId(),
                oldToken.getExpiresAt()
        );

        String accessToken = this.jwtService.generateAccessToken(
                user.getEmail(),
                user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .toList()
        );

        return RefreshResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .build();
    }

    @Override
    @Transactional
    public void revokeSession(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new IllegalArgumentException("Refresh token is required");
        }

        String tokenHash = HashUtils.sha256(refreshToken);

        if (this.userRepository.findForUpdateByTokenHash(tokenHash).isEmpty()) {
            return;
        }

        this.refreshTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(token -> this.refreshTokenRepository.revokeSession(
                        token.getSessionId(), Instant.now()
                ));
    }

    @Override
    @Transactional
    public void revokeAllSessions(String email) {
        var user = this.userRepository.findForUpdateByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        this.refreshTokenRepository.revokeAllSessions(
                user.getId(),
                Instant.now()
        );
    }

    private String saveRefreshToken(User user, UUID sessionId, Instant expiresAt) {
        String token = generateToken();
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(HashUtils.sha256(token))
                .sessionId(sessionId)
                .createdAt(Instant.now())
                .expiresAt(expiresAt)
                .build();
        this.refreshTokenRepository.save(refreshToken);
        return token;
    }

    private String generateToken() {
        SecureRandom secureRandom = new SecureRandom();
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }
}
