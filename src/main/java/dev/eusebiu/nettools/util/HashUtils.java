package dev.eusebiu.nettools.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;


public final class HashUtils {

    private HashUtils() {
    }

    public static String sha256(String value) {
        try {
            MessageDigest algorithm = MessageDigest.getInstance("SHA-256");

            byte[] hash = algorithm.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not found", e);
        }
    }
}