package dev.eusebiu.nettools.dto;

public record RegisterRequest(
        String nickname,
        String email,
        String password
) {
}
