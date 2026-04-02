package ru.ani.chatsservice.exception;

import java.util.UUID;

public class NotChatMemberException extends RuntimeException {
    public NotChatMemberException(UUID userId, UUID chatId) {
        super("User " + userId + " is not a member of chat " + chatId);
    }
}
