package dev.eusebiu.nettools.dto;

public record ResetPasswordRequest(
        String email,
        String temporaryPassword,
        String newPassword
) {
}
