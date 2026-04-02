package ru.ani.capy.socialservice.service;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ani.capy.socialservice.dto.FriendResponse;
import ru.ani.capy.socialservice.entity.Friend;
import ru.ani.capy.socialservice.enums.FriendStatus;
import ru.ani.capy.socialservice.exception.FriendRequestNotFoundException;
import ru.ani.capy.socialservice.exception.UserAlreadyInFriendsException;
import ru.ani.capy.socialservice.repository.FriendsRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FriendsService {
    private final FriendsRepository friendsRepository;

    public List<FriendResponse> getFriends(UUID userId) {
        List<Friend> friends = friendsRepository.findAllBySenderId(userId);
        friends.addAll(friendsRepository.findAllByReceiverId(userId));

        return friends
                .stream()
                .filter(friend -> friend.getStatus() == FriendStatus.ACCEPTED)
                .map(this::toResponse)
                .toList();
    }

    public List<FriendResponse> getFriendsRequests(UUID currentUserId) {
        List<Friend> friends = friendsRepository.findAllBySenderId(currentUserId);
        friends.addAll(friendsRepository.findAllByReceiverId(currentUserId));

        return friends
                .stream()
                .filter(friend -> friend.getStatus() == FriendStatus.WAITING)
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public FriendResponse addFriend(UUID userId, UUID receiverId) {
        friendsRepository.findBySenderIdAndReceiverId(userId, receiverId).ifPresent(friend ->{
                throw new UserAlreadyInFriendsException(friend.getSenderId(), friend.getReceiverId());
        });

        friendsRepository.findBySenderIdAndReceiverId(receiverId, userId).ifPresent(friend -> {
                    throw new UserAlreadyInFriendsException(friend.getSenderId(), friend.getReceiverId());
        });

        Friend friend = new Friend();
        friend.setSenderId(userId);
        friend.setReceiverId(receiverId);
        friendsRepository.save(friend);

        return toResponse(friend);
    }

    @Transactional
    public FriendResponse acceptFriend(UUID userId, UUID senderId) {
        Friend friendRequest = friendsRepository.findBySenderIdAndReceiverId(senderId, userId)
                .orElseThrow(() -> new FriendRequestNotFoundException(senderId, userId));

        friendRequest.setStatus(FriendStatus.ACCEPTED);
        friendRequest.setUpdatedAt(OffsetDateTime.now());
        friendsRepository.save(friendRequest);

        return toResponse(friendRequest);
    }

    @Transactional
    public void removeFriend(UUID userId, UUID deletedFriendUserId) {
        friendsRepository.findBySenderIdAndReceiverId(userId, deletedFriendUserId).ifPresent(friendsRepository::delete);
        friendsRepository.findBySenderIdAndReceiverId(deletedFriendUserId, userId).ifPresent(friendsRepository::delete);
    }

    private FriendResponse toResponse(Friend friend) {
        return new FriendResponse(friend.getSenderId(), friend.getReceiverId(), friend.getStatus(), friend.getCreatedAt());
    }
}