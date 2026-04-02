package ru.ani.chatsservice.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record WsDeliveryAck(
        UUID messageId,
        UUID chatId,
        OffsetDateTime sentAt
) {}
