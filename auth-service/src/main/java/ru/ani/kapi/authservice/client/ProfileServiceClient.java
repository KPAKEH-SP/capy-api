package ru.ani.kapi.authservice.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.ani.kapi.authservice.dto.CreateProfileRequest;
import ru.ani.kapi.authservice.exception.ProfileServiceException;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProfileServiceClient {
    private final RestClient restClient;

    @Value("${services.profile.url}")
    private String profileServiceUrl;

    public void createProfile(UUID userId, String userTag) {
        restClient.post()
                .uri(profileServiceUrl + "/internal/profiles")
                .body(new CreateProfileRequest(userId, userTag))
                .retrieve()
                .onStatus(status -> !status.is2xxSuccessful(), (request, response) -> {
                    throw new ProfileServiceException("Failed to create profile, status: " + response.getStatusCode());
                })
                .toBodilessEntity();
    }
}
