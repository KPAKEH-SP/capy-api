package ru.ani.keyservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Entity
@Table(name = "chat_key")
@NoArgsConstructor
public class ChatKey {
    @Id
    private UUID id = UUID.randomUUID();

    @Column(nullable = false)
    private UUID chatId;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String encryptedKey;
}
