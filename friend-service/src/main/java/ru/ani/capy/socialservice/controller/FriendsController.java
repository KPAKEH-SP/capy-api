package ru.ani.capy.socialservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.ani.capy.socialservice.dto.FriendResponse;
import ru.ani.capy.socialservice.service.FriendsService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendsController {
    private final FriendsService friendService;

    @GetMapping
    public ResponseEntity<List<FriendResponse>> getFriends(@AuthenticationPrincipal UUID currentUserId) {
        return ResponseEntity.ok(friendService.getFriends(currentUserId));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<FriendResponse>> getRequests(@AuthenticationPrincipal UUID currentUserId) {
        return ResponseEntity.ok(friendService.getFriendsRequests(currentUserId));
    }

    @PostMapping("/{userId}")
    public ResponseEntity<FriendResponse> addFriend(
            @AuthenticationPrincipal UUID currentUserId,
            @PathVariable UUID userId) {
        return ResponseEntity.ok(friendService.addFriend(currentUserId, userId));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<FriendResponse> acceptFriend(
            @AuthenticationPrincipal UUID currentUserId,
            @PathVariable UUID userId) {
        return ResponseEntity.ok(friendService.acceptFriend(currentUserId, userId));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeFriend(
            @AuthenticationPrincipal UUID currentUserId,
            @PathVariable UUID userId) {
        friendService.removeFriend(currentUserId, userId);
        return ResponseEntity.noContent().build();
    }
}
