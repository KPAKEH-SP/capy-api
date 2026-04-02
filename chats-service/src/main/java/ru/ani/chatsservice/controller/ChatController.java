package ru.ani.chatsservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.ani.chatsservice.dto.*;
import ru.ani.chatsservice.service.ChatService;
import ru.ani.chatsservice.service.MessageService;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chatService;
    private final MessageService messageService;

    @PostMapping("/private")
    public ResponseEntity<ChatResponse> createPrivateChat(
            @AuthenticationPrincipal UUID currentUserId,
            @RequestBody CreatePrivateChatRequest request) {
        return ResponseEntity.ok(chatService.createPrivateChat(currentUserId, request));
    }

    @PostMapping("/group")
    public ResponseEntity<ChatResponse> createGroupChat(
            @AuthenticationPrincipal UUID currentUserId,
            @RequestBody CreateGroupChatRequest request) {
        return ResponseEntity.ok(chatService.createGroupChat(currentUserId, request));
    }

    @PostMapping("/{chatId}/message")
    public ResponseEntity<MessageResponse> sendMessage(
            @PathVariable UUID chatId,
            @AuthenticationPrincipal UUID currentUserId,
            @RequestBody SendMessageRequest request) {
        return ResponseEntity.ok(messageService.sendMessage(chatId, currentUserId, request));
    }

    @GetMapping("/{chatId}/messages")
    public ResponseEntity<List<MessageResponse>> getMessageHistory(
            @PathVariable UUID chatId,
            @AuthenticationPrincipal UUID currentUserId,
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(required = false) OffsetDateTime before) {
        return ResponseEntity.ok(messageService.getMessageHistory(chatId, currentUserId, before, limit));
    }

    @GetMapping
    public ResponseEntity<List<ChatResponse>> getMyChats(
            @AuthenticationPrincipal UUID currentUserId) {
        return ResponseEntity.ok(chatService.getMyChats(currentUserId));
    }
}
