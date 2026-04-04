package ru.ani.kapi.authservice.dto;

public record UserCredentialDto(
    String email,
    String password
) {}
