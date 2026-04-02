package ru.ani.keyservice.dto;

public record RegisterPublicKeyRequest(
        String publicKey,
        String salt
) {}
