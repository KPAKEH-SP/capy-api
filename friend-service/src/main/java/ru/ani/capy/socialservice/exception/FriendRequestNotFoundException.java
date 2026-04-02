package ru.ani.capy.socialservice.exception;

import java.util.UUID;

public class FriendRequestNotFoundException extends RuntimeException {
    public FriendRequestNotFoundException(UUID senderId, UUID receiverId) {
        super("Friend request could not be found for " + senderId + " and " + receiverId);
    }
}
