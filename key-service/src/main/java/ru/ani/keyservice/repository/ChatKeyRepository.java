package ru.ani.keyservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ani.keyservice.entity.ChatKey;

import java.util.Optional;
import java.util.UUID;

public interface ChatKeyRepository extends JpaRepository<ChatKey, UUID> {
    Optional<ChatKey> findByChatIdAndUserId(UUID chatId, UUID userId);
    boolean existsByChatId(UUID chatId);
}
