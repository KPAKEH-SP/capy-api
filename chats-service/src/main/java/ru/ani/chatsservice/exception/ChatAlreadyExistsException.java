package ru.ani.chatsservice.exception;

public class ChatAlreadyExistsException extends RuntimeException {
    public ChatAlreadyExistsException() {
        super("Private chat between these users already exists");
    }
}
