package ru.ani.chatsservice.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.ani.chatsservice.enums.ChatType;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "chat")
@NoArgsConstructor
public class Chat {
    @Id
    private UUID id = UUID.randomUUID();

    private String name;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "chat_type", nullable = false)
    private ChatType type;

    private OffsetDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_message_id")
    private Message lastMessage;
}
