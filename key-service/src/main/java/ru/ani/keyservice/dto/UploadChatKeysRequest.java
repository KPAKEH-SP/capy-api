package ru.ani.keyservice.dto;

import java.util.List;

public record UploadChatKeysRequest(
        List<ChatKeyEntry> keys
) {}
