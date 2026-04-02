package ru.ani.chatsservice.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MessageResponse(
        UUID id,
        UUID senderId,
        String encryptedContent,
        OffsetDateTime sentAt
) {}
