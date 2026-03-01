package ru.noname.backend.dto;

public record AuthResponse(
        String accessToken,
        long accessTokenTtl,
        String refreshToken
) {
}
