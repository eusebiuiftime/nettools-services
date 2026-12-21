package dev.eusebiu.nettools.dto;

public record ChangePasswordRequest(
        String currentPassword,
        String newPassword
) {
}
