package dev.eusebiu.nettools.service.impl;

import dev.eusebiu.nettools.entity.RefreshToken;
import dev.eusebiu.nettools.entity.User;
import dev.eusebiu.nettools.repository.RefreshTokenRepository;
import dev.eusebiu.nettools.service.RefreshTokenService;
import dev.eusebiu.nettools.util.HashUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public String createRefreshToken(User user) {
        String token = generateToken();
        Instant now = Instant.now();

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(HashUtils.sha256(token))
                .tokenHash(token)
                .sessionId(UUID.randomUUID())
                .createdAt(now)
                .expiresAt(now.plus(15, ChronoUnit.DAYS))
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
