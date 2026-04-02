package ru.ani.chatsservice.dto;

import ru.ani.chatsservice.enums.ChatType;

import java.util.UUID;

public record WsChatNotification(
        UUID chatId,
        String chatName,
        ChatType chatType
) {}
