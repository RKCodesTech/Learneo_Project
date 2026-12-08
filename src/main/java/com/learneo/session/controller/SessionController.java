package com.learneo.session.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.session.dto.SessionCreateRequest;
import com.learneo.session.dto.SessionResponse;
import com.learneo.session.service.SessionService;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;
    private final UserService userService;

    public SessionController(SessionService sessionService, UserService userService) {
        this.sessionService = sessionService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SessionResponse>> createSession(
            Authentication authentication,
            @Valid @RequestBody SessionCreateRequest request) {
        Long userId = currentUserId(authentication);
        SessionResponse response = sessionService.createSession(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Session created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SessionResponse>> getSessionById(
            Authentication authentication,
            @PathVariable Long id) {
        Long userId = currentUserId(authentication);
        SessionResponse response = sessionService.getSessionById(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Session fetched successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getMySessions(
            Authentication authentication) {
        Long userId = currentUserId(authentication);
        List<SessionResponse> response = sessionService.getMySessions(userId);
        return ResponseEntity.ok(ApiResponse.success("Sessions fetched successfully", response));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<SessionResponse>> completeSession(
            Authentication authentication,
            @PathVariable Long id) {
        Long userId = currentUserId(authentication);
        SessionResponse response = sessionService.completeSession(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Session completed successfully", response));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<SessionResponse>> cancelSession(
            Authentication authentication,
            @PathVariable Long id) {
        Long userId = currentUserId(authentication);
        SessionResponse response = sessionService.cancelSession(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Session cancelled successfully", response));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}