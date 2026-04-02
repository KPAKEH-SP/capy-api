package ru.ani.chatsservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "message")
@NoArgsConstructor
public class Message {
    @Id
    private UUID id = UUID.randomUUID();
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id", nullable = false)
    private Chat chat;
    @Column(nullable = false)
    private UUID senderId;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    private OffsetDateTime sentAt;
}
