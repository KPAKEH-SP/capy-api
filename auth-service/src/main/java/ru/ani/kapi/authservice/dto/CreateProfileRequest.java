package ru.ani.kapi.authservice.dto;

import java.util.UUID;

public record CreateProfileRequest(
        UUID userId,
        String userTag
) {}
