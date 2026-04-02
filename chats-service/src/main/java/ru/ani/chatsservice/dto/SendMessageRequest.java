package ru.ani.chatsservice.dto;

public record SendMessageRequest(
        String encryptedContent
) {}
