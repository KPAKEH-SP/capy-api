package ru.ani.chatsservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import ru.ani.chatsservice.dto.WsIncomingMessage;
import ru.ani.chatsservice.service.MessageService;

import java.security.Principal;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class WebSocketController {
    private final MessageService messageService;

    @MessageMapping("/chat.{chatId}.send")
    public void sendMessage(@DestinationVariable UUID chatId,
                            Principal principal,
                            WsIncomingMessage incoming) {
        UUID senderId = UUID.fromString(principal.getName());
        messageService.sendMessageWs(chatId, senderId, incoming);
    }
}
