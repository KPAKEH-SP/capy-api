package ru.ani.capy.profileservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ani.capy.profileservice.dto.CreateProfileRequest;
import ru.ani.capy.profileservice.dto.ProfileResponse;
import ru.ani.capy.profileservice.dto.ProfilesRequest;
import ru.ani.capy.profileservice.entity.Profile;
import ru.ani.capy.profileservice.exception.ProfileNotFoundException;
import ru.ani.capy.profileservice.repository.ProfileRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final ProfileRepository profileRepository;

    public ProfileResponse getUserProfile(UUID userId) {
        Profile profile = profileRepository.findById(userId).orElseThrow(() -> new ProfileNotFoundException(userId));
        return toResponse(profile);
    }

    public List<ProfileResponse> getProfiles(ProfilesRequest request) {
        return profileRepository.findAllByUserIdIn(request.usersIds())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ProfileResponse toResponse(Profile profile) {
        return new ProfileResponse(profile.getUserId(), profile.getUserTag(), profile.getShowedUsername(), profile.getAvatarUrl());
    }

    @Transactional
    public void createProfile(CreateProfileRequest request) {
        Profile profile = new Profile();
        profile.setUserId(request.userId());
        profile.setUserTag(request.userTag());
        profileRepository.save(profile);
    }
}
