package ru.ani.chatsservice.exception;

import java.util.UUID;

public class AlreadyChatMemberException extends RuntimeException {
    public AlreadyChatMemberException(UUID userId, UUID chatId) {
        super("User " + userId + " is already member of chat " + chatId);
    }
}
