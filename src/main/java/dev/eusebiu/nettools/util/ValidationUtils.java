package dev.eusebiu.nettools.util;

import java.nio.charset.StandardCharsets;

public final class ValidationUtils {

    public static void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        if (password.length() < 15) {
            throw new IllegalArgumentException("Password must contain at least 15 characters");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password exceeds maximum length");
        }
    }
}
