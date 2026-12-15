package com.learneo.learningrequest.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.learningrequest.dto.LearningRequestCreateRequest;
import com.learneo.learningrequest.dto.LearningRequestResponse;
import com.learneo.learningrequest.service.LearningRequestService;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/learning-requests")
public class LearningRequestController {

    private final LearningRequestService learningRequestService;
    private final UserService userService;

    public LearningRequestController(LearningRequestService learningRequestService,
                                     UserService userService) {
        this.learningRequestService = learningRequestService;
        this.userService = userService;
    }

    // ==================== Create ====================

    @PostMapping
    public ResponseEntity<ApiResponse<LearningRequestResponse>> create(
            Authentication authentication,
            @Valid @RequestBody LearningRequestCreateRequest request) {

        Long requesterId = currentUserId(authentication);
        LearningRequestResponse response = learningRequestService.create(requesterId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Learning request created successfully", response));
    }

    // ==================== Read ====================

    @GetMapping("/sent")
    public ResponseEntity<ApiResponse<List<LearningRequestResponse>>> getSent(
            Authentication authentication) {

        Long requesterId = currentUserId(authentication);
        List<LearningRequestResponse> requests = learningRequestService.getSent(requesterId);

        return ResponseEntity.ok(
                ApiResponse.success("Sent learning requests fetched successfully", requests));
    }

    @GetMapping("/received")
    public ResponseEntity<ApiResponse<List<LearningRequestResponse>>> getReceived(
            Authentication authentication) {

        Long teacherId = currentUserId(authentication);
        List<LearningRequestResponse> requests = learningRequestService.getReceived(teacherId);

        return ResponseEntity.ok(
                ApiResponse.success("Received learning requests fetched successfully", requests));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LearningRequestResponse>> getById(
            Authentication authentication,
            @PathVariable("id") Long id) {

        Long currentUserId = currentUserId(authentication);
        LearningRequestResponse response = learningRequestService.getById(id, currentUserId);

        return ResponseEntity.ok(
                ApiResponse.success("Learning request fetched successfully", response));
    }

    // ==================== Status transitions ====================

    @PutMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<LearningRequestResponse>> accept(
            Authentication authentication,
            @PathVariable("id") Long id) {

        Long teacherId = currentUserId(authentication);
        LearningRequestResponse response = learningRequestService.accept(teacherId, id);

        return ResponseEntity.ok(
                ApiResponse.success("Learning request accepted successfully", response));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<LearningRequestResponse>> reject(
            Authentication authentication,
            @PathVariable("id") Long id) {

        Long teacherId = currentUserId(authentication);
        LearningRequestResponse response = learningRequestService.reject(teacherId, id);

        return ResponseEntity.ok(
                ApiResponse.success("Learning request rejected successfully", response));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<LearningRequestResponse>> cancel(
            Authentication authentication,
            @PathVariable("id") Long id) {

        Long requesterId = currentUserId(authentication);
        LearningRequestResponse response = learningRequestService.cancel(requesterId, id);

        return ResponseEntity.ok(
                ApiResponse.success("Learning request cancelled successfully", response));
    }

    // ==================== Helper ====================

    /**
     * Resolves the authenticated user's ID via the existing UserService.
     * Uses authentication.getName() -> UserService.findEntityByEmail() -> getId()
     * Consistent with the pattern in UserController and SkillController.
     */
    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}