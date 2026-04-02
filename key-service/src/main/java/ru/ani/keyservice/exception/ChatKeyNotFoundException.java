package ru.ani.keyservice.exception;

import java.util.UUID;

public class ChatKeyNotFoundException extends RuntimeException {
    public ChatKeyNotFoundException(UUID chatId, UUID userId) {
        super("Chat key not found for chat: " + chatId + " and user: " + userId);
    }
}
