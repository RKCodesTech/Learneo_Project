package com.learneo.review.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.review.dto.ReviewCreateRequest;
import com.learneo.review.dto.ReviewResponse;
import com.learneo.review.service.ReviewService;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    public ReviewController(ReviewService reviewService, UserService userService) {
        this.reviewService = reviewService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            Authentication authentication,
            @Valid @RequestBody ReviewCreateRequest request) {
        Long userId = currentUserId(authentication);
        ReviewResponse response = reviewService.createReview(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Review submitted successfully", response));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getReviewsForUser(
            @PathVariable("userId") Long userId) {
        List<ReviewResponse> response = reviewService.getReviewsForUser(userId);
        return ResponseEntity.ok(ApiResponse.success("Reviews fetched successfully", response));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}