package ru.ani.chatsservice.exception;

import java.util.UUID;

public class UserKeyNotFoundException extends RuntimeException {
    public UserKeyNotFoundException(UUID userId) {
        super("User " + userId + " has not registered a public key yet");
    }
}
