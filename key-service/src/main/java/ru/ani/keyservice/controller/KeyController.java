package ru.ani.keyservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.ani.keyservice.dto.*;
import ru.ani.keyservice.service.KeyService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/key")
public class KeyController {
    private final KeyService keyService;

    @PostMapping("/public")
    public ResponseEntity<Void> registerPublicKey(
            @AuthenticationPrincipal UUID currentUserId,
            @RequestBody RegisterPublicKeyRequest request) {
        keyService.registerPublicKey(currentUserId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/public/{userId}")
    public ResponseEntity<PublicKeyResponse> getPublicKey(@PathVariable UUID userId) {
        return ResponseEntity.ok(keyService.getPublicKey(userId));
    }

    @PostMapping("/chat/{chatId}")
    public ResponseEntity<Void> uploadChatKeys(
            @PathVariable UUID chatId,
            @RequestBody UploadChatKeysRequest request) {
        keyService.uploadChatKeys(chatId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/chat/{chatId}")
    public ResponseEntity<ChatKeyResponse> getChatKey(
            @PathVariable UUID chatId,
            @AuthenticationPrincipal UUID currentUserId) {
        return ResponseEntity.ok(keyService.getChatKey(chatId, currentUserId));
    }

    @GetMapping("/salt")
    public ResponseEntity<SaltResponse> getSalt(
            @AuthenticationPrincipal UUID currentUserId) {
        return ResponseEntity.ok(keyService.getSalt(currentUserId));
    }
}
