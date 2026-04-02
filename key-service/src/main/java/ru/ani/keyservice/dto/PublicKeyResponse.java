package ru.ani.keyservice.dto;

import java.util.UUID;

public record PublicKeyResponse(
        UUID userId,
        String publicKey
) {}
