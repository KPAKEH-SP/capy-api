package ru.ani.capy.socialservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ani.capy.socialservice.entity.Friend;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FriendsRepository extends JpaRepository<Friend, UUID> {
    Optional<Friend> findBySenderIdAndReceiverId(UUID senderId, UUID receiverId);
    List<Friend> findAllBySenderId(UUID senderId);
    List<Friend> findAllByReceiverId(UUID receiverId);
}
