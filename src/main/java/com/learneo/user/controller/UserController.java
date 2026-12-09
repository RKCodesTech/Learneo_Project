package com.learneo.user.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.user.dto.PublicProfileResponse;
import com.learneo.user.dto.UpdateProfileRequest;
import com.learneo.user.dto.UserResponse;
import com.learneo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 1. Get My Profile (Logged in user)
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile(Authentication authentication) {
        UserResponse response = userService.getMyProfile(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Profile fetched successfully", response));
    }

    // 2. Update My Profile
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {
        UserResponse response = userService.updateProfile(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    // 3. Get Basic Public Profile (Old method - if used anywhere)
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getBasicPublicProfile(@PathVariable Long id) {
        UserResponse response = userService.getBasicPublicProfile(id);
        return ResponseEntity.ok(ApiResponse.success("Basic profile fetched", response));
    }

    // 4. Get Detailed Public Profile (Naya method - with stats & reviews)
    @GetMapping("/{id}/public-profile")
    public ResponseEntity<ApiResponse<PublicProfileResponse>> getDetailedPublicProfile(@PathVariable Long id) {
        PublicProfileResponse response = userService.getDetailedPublicProfile(id);
        return ResponseEntity.ok(ApiResponse.success("Public profile fetched successfully", response));
    }
}