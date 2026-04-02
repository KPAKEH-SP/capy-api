package ru.ani.capy.socialservice.dto;

import ru.ani.capy.socialservice.enums.FriendStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record FriendResponse(
        UUID senderId,
        UUID receiverId,
        FriendStatus status,
        OffsetDateTime createdAt
) {}
