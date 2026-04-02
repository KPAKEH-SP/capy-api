package ru.ani.capy.profileservice.dto;

import java.util.List;
import java.util.UUID;

public record ProfilesRequest(
   List<UUID> usersIds
) {}
