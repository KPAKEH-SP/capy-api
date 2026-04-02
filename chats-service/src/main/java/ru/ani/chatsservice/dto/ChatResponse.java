package ru.ani.chatsservice.dto;

import ru.ani.chatsservice.enums.ChatType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ChatResponse(
        UUID id,
        String name,
        ChatType type,
        OffsetDateTime createdAt
) {}
