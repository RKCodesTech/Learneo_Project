package com.learneo.resource.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.resource.dto.ResourceCreateRequest;
import com.learneo.resource.dto.ResourceResponse;
import com.learneo.resource.service.ResourceService;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService resourceService;
    private final UserService userService;

    public ResourceController(ResourceService resourceService, UserService userService) {
        this.resourceService = resourceService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ResourceResponse>> createResource(
            Authentication authentication,
            @Valid @RequestBody ResourceCreateRequest request) {
        Long userId = currentUserId(authentication);
        ResourceResponse response = resourceService.createResource(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Resource uploaded successfully", response));
    }

    @GetMapping("/skill/{skillId}")
    public ResponseEntity<ApiResponse<List<ResourceResponse>>> getResourcesForSkill(
            @PathVariable("skillId") Long skillId) {
        List<ResourceResponse> response = resourceService.getResourcesForSkill(skillId);
        return ResponseEntity.ok(ApiResponse.success("Resources fetched successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteResource(
            Authentication authentication,
            @PathVariable("id") Long id) {
        Long userId = currentUserId(authentication);
        resourceService.deleteResource(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Resource deleted successfully"));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}