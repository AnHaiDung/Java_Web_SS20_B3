package com.demo.ss20_b3.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken
) {
}
