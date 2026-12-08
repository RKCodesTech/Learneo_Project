package com.learneo.admin.controller;

import com.learneo.admin.dto.AdminUserActiveRequest;
import com.learneo.admin.dto.AdminUserResponse;
import com.learneo.admin.service.AdminUserService;
import com.learneo.common.dto.ApiResponse;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;
    private final UserService userService;

    public AdminUserController(AdminUserService adminUserService, UserService userService) {
        this.adminUserService = adminUserService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AdminUserResponse>>> getAllUsers() {
        List<AdminUserResponse> users = adminUserService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users fetched successfully", users));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AdminUserResponse>> getUserById(@PathVariable Long id) {
        AdminUserResponse user = adminUserService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("User fetched successfully", user));
    }

    @PutMapping("/{id}/active")
    public ResponseEntity<ApiResponse<AdminUserResponse>> updateActiveStatus(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody AdminUserActiveRequest request) {
        Long adminId = currentUserId(authentication);
        AdminUserResponse user = adminUserService.updateUserActiveStatus(adminId, id, request.isActive());
        return ResponseEntity.ok(ApiResponse.success("User status updated successfully", user));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}