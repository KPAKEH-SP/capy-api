package ru.ani.capy.profileservice.dto;

import java.util.UUID;

public record ProfileResponse(
        UUID userId,
        String userTag,
        String showedUsername,
        String avatarUrl
) {}
