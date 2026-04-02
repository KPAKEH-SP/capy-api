package ru.ani.chatsservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.ani.chatsservice.entity.Chat;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatRepository extends JpaRepository<Chat, UUID> {
    @Query("""
            SELECT c FROM Chat c
            JOIN ChatMember cm ON cm.chat = c
            WHERE cm.userId = :userId
            ORDER BY c.createdAt DESC
            """)
    List<Chat> findAllByUserId(UUID userId);

    @Query("""
            SELECT c FROM Chat c
            JOIN ChatMember cm1 ON cm1.chat = c AND cm1.userId = :userId1
            JOIN ChatMember cm2 ON cm2.chat = c AND cm2.userId = :userId2
            WHERE c.type = ru.ani.chatsservice.enums.ChatType.PRIVATE
            """)
    Optional<Chat> findPrivateChatBetween(UUID userId1, UUID userId2);
}
