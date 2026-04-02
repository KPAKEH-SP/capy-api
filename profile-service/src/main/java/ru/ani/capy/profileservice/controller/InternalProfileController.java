package ru.ani.capy.profileservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ani.capy.profileservice.dto.CreateProfileRequest;
import ru.ani.capy.profileservice.service.ProfileService;

@RestController
@RequestMapping("/internal/profiles")
@RequiredArgsConstructor
public class InternalProfileController {
    private final ProfileService profileService;

    @PostMapping
    public ResponseEntity<Void> createProfile(@RequestBody CreateProfileRequest request) {
        profileService.createProfile(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
