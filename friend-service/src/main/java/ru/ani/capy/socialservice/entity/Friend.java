package ru.ani.capy.socialservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.ani.capy.socialservice.enums.FriendStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "friends")
@NoArgsConstructor
public class Friend {
    @Id
    private UUID id = UUID.randomUUID();

    private UUID senderId;

    private UUID receiverId;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "friend_status", nullable = false)
    private FriendStatus status = FriendStatus.WAITING;

    private OffsetDateTime createdAt = OffsetDateTime.now();
    private OffsetDateTime updatedAt = OffsetDateTime.now();
}

