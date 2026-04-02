package ru.ani.chatsservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.ani.chatsservice.entity.Chat;
import ru.ani.chatsservice.entity.ChatMember;

import java.util.UUID;

@Repository
public interface ChatMemberRepository extends JpaRepository<ChatMember, UUID> {
    boolean existsByChatAndUserId(Chat chat, UUID userId);
}
