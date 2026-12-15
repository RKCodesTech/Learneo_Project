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
        Long currentUserId = currentUserId(authentication);
        SessionResponse response = sessionService.createSession(currentUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Session scheduled successfully", response));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getMySessions(Authentication authentication) {
        Long currentUserId = currentUserId(authentication);
        List<SessionResponse> sessions = sessionService.getMySessions(currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Sessions fetched successfully", sessions));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SessionResponse>> getSessionById(
            Authentication authentication,
            @PathVariable("id") Long id) {
        Long currentUserId = currentUserId(authentication);
        SessionResponse response = sessionService.getSessionById(currentUserId, id);
        return ResponseEntity.ok(ApiResponse.success("Session fetched successfully", response));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<SessionResponse>> completeSession(
            Authentication authentication,
            @PathVariable("id") Long id) {
        Long currentUserId = currentUserId(authentication);
        SessionResponse response = sessionService.completeSession(currentUserId, id);
        return ResponseEntity.ok(ApiResponse.success("Session marked as COMPLETED", response));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<SessionResponse>> cancelSession(
            Authentication authentication,
            @PathVariable("id") Long id) {
        Long currentUserId = currentUserId(authentication);
        SessionResponse response = sessionService.cancelSession(currentUserId, id);
        return ResponseEntity.ok(ApiResponse.success("Session marked as CANCELLED", response));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}