package ru.ani.chatsservice.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record WsOutgoingMessage(
        UUID messageId,
        UUID chatId,
        UUID senderId,
        String encryptedContent,
        OffsetDateTime sentAt
) {}
