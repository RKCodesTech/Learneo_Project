package com.learneo.chat.controller;

import com.learneo.chat.dto.ChatMessageRequest;
import com.learneo.chat.dto.ChatMessageResponse;
import com.learneo.chat.service.ChatService;
import com.learneo.common.dto.ApiResponse;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final UserService userService;

    public ChatController(ChatService chatService, UserService userService) {
        this.chatService = chatService;
        this.userService = userService;
    }

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<ChatMessageResponse>> sendMessage(
            Authentication authentication,
            @Valid @RequestBody ChatMessageRequest request) {
        Long userId = currentUserId(authentication);
        ChatMessageResponse response = chatService.sendMessage(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Message sent successfully", response));
    }

    @GetMapping("/conversation/{otherUserId}")
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> getConversation(
            Authentication authentication,
            @PathVariable Long otherUserId) {
        Long userId = currentUserId(authentication);
        List<ChatMessageResponse> response = chatService.getConversation(userId, otherUserId);
        return ResponseEntity.ok(ApiResponse.success("Conversation fetched successfully", response));
    } 

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}