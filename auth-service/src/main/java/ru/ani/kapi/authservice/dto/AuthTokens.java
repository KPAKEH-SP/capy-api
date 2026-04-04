package ru.ani.kapi.authservice.dto;

public record AuthTokens(
        String accessToken,
        String refreshToken
) {}
