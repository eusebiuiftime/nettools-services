package dev.eusebiu.nettools.dto;

import lombok.Builder;

import java.util.List;

@Builder
public record AccountResponse(
        Long id,
        String email,
        String nickname,
        Boolean emailVerified,
        List<String> roles
) {
}
