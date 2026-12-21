package dev.eusebiu.nettools.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        boolean passwordResetRequired
) {
}
