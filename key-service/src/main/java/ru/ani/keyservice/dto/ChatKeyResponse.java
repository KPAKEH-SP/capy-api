package ru.ani.keyservice.dto;

import java.util.UUID;

public record ChatKeyResponse(
        UUID chatId,
        String encryptedKey
) {}
