package ru.ani.chatsservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ani.chatsservice.client.KeyServiceClient;
import ru.ani.chatsservice.dto.ChatResponse;
import ru.ani.chatsservice.dto.CreateGroupChatRequest;
import ru.ani.chatsservice.dto.CreatePrivateChatRequest;
import ru.ani.chatsservice.entity.Chat;
import ru.ani.chatsservice.entity.ChatMember;
import ru.ani.chatsservice.enums.ChatType;
import ru.ani.chatsservice.exception.AlreadyChatMemberException;
import ru.ani.chatsservice.exception.ChatAlreadyExistsException;
import ru.ani.chatsservice.exception.UserKeyNotFoundException;
import ru.ani.chatsservice.repository.ChatMemberRepository;
import ru.ani.chatsservice.repository.ChatRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatRepository chatRepository;
    private final ChatMemberRepository chatMemberRepository;
    private final MessageService messageService;
    private final KeyServiceClient keyServiceClient;

    @Transactional
    public ChatResponse createPrivateChat(UUID currentUserId, CreatePrivateChatRequest request) {
        chatRepository.findPrivateChatBetween(currentUserId, request.targetUserId())
                .ifPresent(existing -> {
                    throw new ChatAlreadyExistsException();
                });

        if (!keyServiceClient.hasPublicKey(request.targetUserId())) {
            throw new UserKeyNotFoundException(request.targetUserId());
        }

        Chat chat = new Chat();
        chat.setType(ChatType.PRIVATE);
        chatRepository.save(chat);

        addMember(chat, currentUserId);
        addMember(chat, request.targetUserId());

        messageService.notifyNewChat(currentUserId, chat);
        messageService.notifyNewChat(request.targetUserId(), chat);

        return toResponse(chat);
    }

    @Transactional
    public ChatResponse createGroupChat(UUID currentUserId, CreateGroupChatRequest request) {
        List<UUID> allMembers = Stream.concat(
                Stream.of(currentUserId),
                request.memberIds().stream().distinct()
        ).toList();

        allMembers.forEach(memberId -> {
            if (!keyServiceClient.hasPublicKey(memberId)) {
                throw new UserKeyNotFoundException(memberId);
            }
        });

        Chat chat = new Chat();
        chat.setType(ChatType.GROUP);
        chat.setName(request.name());
        chatRepository.save(chat);

        addMember(chat, currentUserId);
        messageService.notifyNewChat(currentUserId, chat);
        request.memberIds().stream()
                .distinct()
                .filter(id -> !id.equals(currentUserId))
                .forEach(memberId -> {
                    addMember(chat, memberId);
                    messageService.notifyNewChat(memberId, chat);
                });

        return toResponse(chat);
    }

    public List<ChatResponse> getMyChats(UUID currentUserId) {
        return chatRepository.findAllByUserId(currentUserId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void addMember(Chat chat, UUID memberId) {
        if (chatMemberRepository.existsByChatAndUserId(chat, memberId)) {
            throw new AlreadyChatMemberException(memberId, chat.getId());
        }

        ChatMember chatMember = new ChatMember();
        chatMember.setChat(chat);
        chatMember.setUserId(memberId);
        chatMemberRepository.save(chatMember);
    }

    private ChatResponse toResponse(Chat chat) {
        return new ChatResponse(chat.getId(), chat.getName(), chat.getType(), chat.getCreatedAt());
    }
}
