package dev.eusebiu.nettools.dto;

import lombok.Builder;

@Builder
public record RefreshResponse(
        String accessToken,
        String refreshToken,
        String tokenType
) {
}
