package ru.ani.keyservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ani.keyservice.dto.*;
import ru.ani.keyservice.entity.ChatKey;
import ru.ani.keyservice.entity.UserPublicKey;
import ru.ani.keyservice.exception.ChatKeyAlreadyExistsException;
import ru.ani.keyservice.exception.ChatKeyNotFoundException;
import ru.ani.keyservice.exception.PublicKeyNotFoundException;
import ru.ani.keyservice.repository.ChatKeyRepository;
import ru.ani.keyservice.repository.UserPublicKeyRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KeyService {
    private final UserPublicKeyRepository userPublicKeyRepository;
    private final ChatKeyRepository chatKeyRepository;

    @Transactional
    public void registerPublicKey(UUID userId, RegisterPublicKeyRequest request) {
        UserPublicKey key = userPublicKeyRepository
                .findById(userId)
                .orElse(new UserPublicKey());
        key.setUserId(userId);
        key.setPublicKey(request.publicKey());
        key.setSalt(request.salt());
        key.setCreatedAt(OffsetDateTime.now());
        userPublicKeyRepository.save(key);
    }

    public SaltResponse getSalt(UUID userId) {
        return userPublicKeyRepository.findById(userId)
                .map(key -> new SaltResponse(key.getSalt()))
                .orElseThrow(() -> new PublicKeyNotFoundException(userId));
    }

    public PublicKeyResponse getPublicKey(UUID userId) {
        UserPublicKey key = userPublicKeyRepository.findById(userId)
                .orElseThrow(() -> new PublicKeyNotFoundException(userId));
        return new PublicKeyResponse(userId, key.getPublicKey());
    }

    @Transactional
    public void uploadChatKeys(UUID chatId, UploadChatKeysRequest request) {
        if (chatKeyRepository.existsByChatId(chatId)) {
            throw new ChatKeyAlreadyExistsException(chatId);
        }

        List<ChatKey> keys = request.keys().stream()
                .map(entry -> {
                    ChatKey chatKey = new ChatKey();
                    chatKey.setChatId(chatId);
                    chatKey.setUserId(entry.userId());
                    chatKey.setEncryptedKey(entry.encryptedKey());
                    return chatKey;
                }).toList();

        chatKeyRepository.saveAll(keys);
    }

    public ChatKeyResponse getChatKey(UUID chatId, UUID userId) {
        ChatKey key = chatKeyRepository.findByChatIdAndUserId(chatId, userId)
                .orElseThrow(() -> new ChatKeyNotFoundException(chatId, userId));

        return new ChatKeyResponse(chatId, key.getEncryptedKey());
    }
}
