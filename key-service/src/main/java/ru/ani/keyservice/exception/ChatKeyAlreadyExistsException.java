package ru.ani.keyservice.exception;

import java.util.UUID;

public class ChatKeyAlreadyExistsException extends RuntimeException {
    public ChatKeyAlreadyExistsException(UUID chatId) {
        super("Keys for chat " + chatId + " are already uploaded");
    }
}
