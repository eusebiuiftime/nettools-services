package dev.eusebiu.nettools.dto;

import lombok.Builder;

@Builder
public record LoginResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        boolean passwordResetRequired
) {
}
