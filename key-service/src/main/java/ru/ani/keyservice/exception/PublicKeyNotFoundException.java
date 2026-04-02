package ru.ani.keyservice.exception;

import java.util.UUID;

public class PublicKeyNotFoundException extends RuntimeException {
    public PublicKeyNotFoundException(UUID userId) {
        super("Public key not found for user: " + userId);
    }
}
