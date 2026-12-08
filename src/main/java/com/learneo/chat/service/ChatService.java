package com.learneo.chat.service;

import com.learneo.chat.dto.ChatMessageRequest;
import com.learneo.chat.dto.ChatMessageResponse;
import com.learneo.chat.entity.ChatMessage;
import com.learneo.chat.repository.ChatRepository;
import com.learneo.common.exception.BadRequestException;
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

    public ChatService(ChatRepository chatRepository, UserService userService, SimpMessagingTemplate messagingTemplate) {
        this.chatRepository = chatRepository;
        this.userService = userService;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public ChatMessageResponse sendMessage(Long senderId, ChatMessageRequest request) {
        if (senderId.equals(request.getReceiverId())) {
            throw new BadRequestException("You cannot send a message to yourself");
        }

        // Verify receiver exists
        userService.findEntityById(request.getReceiverId());

        ChatMessage message = new ChatMessage();
        message.setSenderId(senderId);
        message.setReceiverId(request.getReceiverId());
        message.setContent(request.getContent());
        message.setRead(false);

        Long id = chatRepository.insert(message);
        message.setId(id);

        ChatMessageResponse response = toResponse(message);

        // Broadcast via WebSocket to the receiver
        messagingTemplate.convertAndSend("/topic/user/" + request.getReceiverId(), response);

        return response;
    }

    public List<ChatMessageResponse> getConversation(Long currentUserId, Long otherUserId) {
        List<ChatMessage> messages = chatRepository.findConversation(currentUserId, otherUserId);
        
        // Mark messages sent by otherUser to currentUser as read
        chatRepository.markConversationAsRead(otherUserId, currentUserId);

        List<ChatMessageResponse> out = new ArrayList<>();
        for (ChatMessage m : messages) {
            out.add(toResponse(m));
        }
        return out;
    }

    private ChatMessageResponse toResponse(ChatMessage m) {
        ChatMessageResponse res = new ChatMessageResponse();
        res.setId(m.getId());
        res.setSenderId(m.getSenderId());
        res.setReceiverId(m.getReceiverId());
        res.setContent(m.getContent());
        res.setRead(m.isRead());
        res.setCreatedAt(m.getCreatedAt());
        return res;
    }
}