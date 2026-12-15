package com.learneo.chat.service;

import com.learneo.chat.dto.ChatMessageRequest;
import com.learneo.chat.dto.ChatMessageResponse;
import com.learneo.chat.entity.ChatMessage;
import com.learneo.chat.repository.ChatRepository;
import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.UnauthorizedException;
import com.learneo.notification.service.NotificationService;
import com.learneo.user.service.UserService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;

    public ChatService(ChatRepository chatRepository, UserService userService, SimpMessagingTemplate messagingTemplate, NotificationService notificationService) {
        this.chatRepository = chatRepository;
        this.userService = userService;
        this.messagingTemplate = messagingTemplate;
        this.notificationService = notificationService;
    }

    @Transactional
    public ChatMessageResponse sendMessage(Long senderId, ChatMessageRequest request) {
        if (senderId.equals(request.getReceiverId())) {
            throw new BadRequestException("You cannot send a message to yourself");
        }

        userService.findEntityById(request.getReceiverId());

        ChatMessage message = new ChatMessage();
        message.setSenderId(senderId);
        message.setReceiverId(request.getReceiverId());
        message.setContent(request.getContent());
        message.setRead(false);
        message.setSeen(false);
        message.setDeleted(false);

        Long id = chatRepository.insert(message);
        message.setId(id);

        ChatMessageResponse response = toResponse(message);

        // 1. Send Real-time Chat Message
        messagingTemplate.convertAndSend("/topic/user/" + request.getReceiverId(), response);

        // 2. Send Notification
        notificationService.createNotification(
                request.getReceiverId(),
                "CHAT_MESSAGE",
                "You received a new message.",
                id
        );

        return response;
    }

    public List<ChatMessageResponse> getConversation(Long currentUserId, Long otherUserId) {
        List<ChatMessage> messages = chatRepository.findConversation(currentUserId, otherUserId);

        // Mark incoming as seen
        chatRepository.markConversationAsSeen(otherUserId, currentUserId);

        List<ChatMessageResponse> out = new ArrayList<>();
        for (ChatMessage m : messages) {
            out.add(toResponse(m));
        }
        return out;
    }

    @Transactional
    public ChatMessageResponse editMessage(Long currentUserId, Long messageId, String newContent) {
        boolean success = chatRepository.editMessage(messageId, newContent, currentUserId);
        if (!success) throw new UnauthorizedException("Cannot edit this message");

        ChatMessageResponse res = new ChatMessageResponse();
        res.setId(messageId);
        res.setContent(newContent);
        return res;
    }

    @Transactional
    public void deleteMessage(Long currentUserId, Long messageId) {
        boolean success = chatRepository.deleteMessage(messageId, currentUserId);
        if (!success) throw new UnauthorizedException("Cannot unsend this message");
    }

    @Transactional
    public void clearConversation(Long currentUserId, Long otherUserId) {
        chatRepository.clearConversation(currentUserId, otherUserId);
    }

    private ChatMessageResponse toResponse(ChatMessage m) {
        ChatMessageResponse res = new ChatMessageResponse();
        res.setId(m.getId());
        res.setSenderId(m.getSenderId());
        res.setReceiverId(m.getReceiverId());
        res.setContent(m.getContent());
        res.setRead(m.isRead());
        res.setSeen(m.isSeen());
        res.setDeleted(m.isDeleted());
        res.setCreatedAt(m.getCreatedAt());
        return res;
    }
}