package ru.ani.chatsservice.dto;

import java.util.List;
import java.util.UUID;

public record CreateGroupChatRequest(String name, List<UUID> memberIds) {}
