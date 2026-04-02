package ru.ani.capy.profileservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.ani.capy.profileservice.dto.ProfileResponse;
import ru.ani.capy.profileservice.dto.ProfilesRequest;
import ru.ani.capy.profileservice.service.ProfileService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;

    @GetMapping("/my")
    public ResponseEntity<ProfileResponse> getUserProfile(@AuthenticationPrincipal UUID currentUserId) {
        return ResponseEntity.ok(profileService.getUserProfile(currentUserId));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ProfileResponse> getUserProfileById(@PathVariable UUID userId) {
        return ResponseEntity.ok(profileService.getUserProfile(userId));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<ProfileResponse>> getUserProfiles(@RequestBody ProfilesRequest request) {
        return ResponseEntity.ok(profileService.getProfiles(request));
    }
}