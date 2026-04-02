package ru.ani.capy.profileservice.dto;

import java.util.UUID;

public record CreateProfileRequest(
    UUID userId,
    String userTag
) {}
