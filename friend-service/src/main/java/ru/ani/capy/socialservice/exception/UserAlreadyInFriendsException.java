package ru.ani.capy.socialservice.exception;

import java.util.UUID;

public class UserAlreadyInFriendsException extends RuntimeException {
    public UserAlreadyInFriendsException(UUID senderId, UUID receiverId) {
        super("User " + receiverId + " is already in friends list of user " + senderId);
    }
}
