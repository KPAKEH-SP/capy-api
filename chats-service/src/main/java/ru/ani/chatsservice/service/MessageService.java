package ru.ani.chatsservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ani.chatsservice.dto.*;
import ru.ani.chatsservice.entity.Chat;
import ru.ani.chatsservice.entity.Message;
import ru.ani.chatsservice.exception.ChatNotFoundException;
import ru.ani.chatsservice.exception.NotChatMemberException;
import ru.ani.chatsservice.repository.ChatMemberRepository;
import ru.ani.chatsservice.repository.ChatRepository;
import ru.ani.chatsservice.repository.MessageRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final ChatRepository chatRepository;
    private final ChatMemberRepository chatMemberRepository;
    private final MessageRepository messageRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;

    /// REST отправка сообщения
    @Transactional
    public MessageResponse sendMessage(UUID chatId, UUID senderId, SendMessageRequest request) {
        Message message = saveMessage(chatId, senderId, request.encryptedContent());
        deliverMessage(message);
        return toMessageResponse(message);
    }

    /// WS отправка сообщения
    @Transactional
    public void sendMessageWs(UUID chatId, UUID senderId, WsIncomingMessage incoming) {
        Message message = saveMessage(chatId, senderId, incoming.encryptedContent());
        deliverMessage(message);
    }

    private Message saveMessage(UUID chatId, UUID senderId, String encryptedContent) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ChatNotFoundException(chatId));

        if (!chatMemberRepository.existsByChatAndUserId(chat, senderId)) {
            throw new NotChatMemberException(senderId, chatId);
        }

        Message message = new Message();
        message.setChat(chat);
        message.setSenderId(senderId);
        message.setContent(encryptedContent);
        message.setSentAt(OffsetDateTime.now());
        messageRepository.save(message);

        chat.setLastMessage(message);
        chatRepository.save(chat);

        return message;
    }

    private void deliverMessage(Message message) {
        UUID chatId = message.getChat().getId();
        UUID senderId = message.getSenderId();

        WsOutgoingMessage outgoing = new WsOutgoingMessage(
                message.getId(),
                chatId,
                senderId,
                message.getContent(),
                message.getSentAt()
        );

        simpMessagingTemplate.convertAndSend("/topic/chat." + chatId, outgoing);

        simpMessagingTemplate.convertAndSendToUser(
                senderId.toString(),
                "/queue/ack",
                new WsDeliveryAck(message.getId(), chatId, message.getSentAt())
        );
    }

    public List<MessageResponse> getMessageHistory(UUID chatId, UUID requesterId, OffsetDateTime before, int limit) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ChatNotFoundException(chatId));

        if (!chatMemberRepository.existsByChatAndUserId(chat, requesterId)) {
            throw new NotChatMemberException(requesterId, chatId);
        }

        OffsetDateTime cursor = before != null ? before : OffsetDateTime.now();

        return messageRepository.findMessages(chatId, cursor, Math.min(limit, 100))
                .stream()
                .map(this::toMessageResponse)
                .toList();
    }

    public void notifyNewChat(UUID userId, Chat chat) {
        simpMessagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/chats",
                new WsChatNotification(
                        chat.getId(),
                        chat.getName(),
                        chat.getType()
                )
        );
    }

    private MessageResponse toMessageResponse(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getSenderId(),
                message.getContent(),
                message.getSentAt()
        );
    }
}
