package dev.eusebiu.nettools.dto;

public record VerifyEmailRequest(
        String email,
        String code
) {
}
