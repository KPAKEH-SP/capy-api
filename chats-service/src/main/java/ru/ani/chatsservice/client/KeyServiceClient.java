package ru.ani.chatsservice.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class KeyServiceClient {
    private final RestClient restClient;

    @Value("${services.key-service.url}")
    private String keyServiceUrl;

    public boolean hasPublicKey(UUID userId) {
        try {
            restClient.get()
                    .uri(keyServiceUrl + "/api/key/public/" + userId)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
