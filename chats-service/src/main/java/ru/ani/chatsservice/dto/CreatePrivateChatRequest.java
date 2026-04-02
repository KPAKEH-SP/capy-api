package ru.ani.chatsservice.dto;

import java.util.UUID;

public record CreatePrivateChatRequest (UUID targetUserId){}