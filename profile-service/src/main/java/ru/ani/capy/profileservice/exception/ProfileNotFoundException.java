package ru.ani.capy.profileservice.exception;

import java.util.UUID;

public class ProfileNotFoundException extends RuntimeException {
    public ProfileNotFoundException(UUID userId) {
        super("Could not find profile with user ID " + userId.toString());
    }
}
