package ru.ani.chatsservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.ani.chatsservice.entity.Message;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    @Query("""
        SELECT m FROM Message m
        WHERE m.chat.id = :chatId
        AND m.sentAt < :before
        ORDER BY m.sentAt DESC
        LIMIT :limit
    """)
    List<Message> findMessages(UUID chatId, OffsetDateTime before, int limit);
}
