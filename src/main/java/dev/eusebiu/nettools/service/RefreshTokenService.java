package dev.eusebiu.nettools.service;

import dev.eusebiu.nettools.dto.RefreshRequest;
import dev.eusebiu.nettools.dto.RefreshResponse;
import dev.eusebiu.nettools.entity.User;

public interface RefreshTokenService {

    String createRefreshToken(User user);

    RefreshResponse refresh(RefreshRequest request);

    void revokeSession(String refreshToken);

    void revokeAllSessions(String email);
}
