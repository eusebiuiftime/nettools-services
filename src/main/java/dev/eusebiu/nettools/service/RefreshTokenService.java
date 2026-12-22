package dev.eusebiu.nettools.service;

import dev.eusebiu.nettools.entity.User;

public interface RefreshTokenService {

    String createRefreshToken(User user);
}
