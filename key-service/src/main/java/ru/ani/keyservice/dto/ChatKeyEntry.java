package ru.ani.keyservice.dto;

import java.util.UUID;

public record ChatKeyEntry(
        UUID userId,
        String encryptedKey
) {}
