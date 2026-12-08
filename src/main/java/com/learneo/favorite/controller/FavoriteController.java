package com.learneo.favorite.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.favorite.dto.FavoriteSkillResponse;
import com.learneo.favorite.dto.FavoriteTeacherResponse;
import com.learneo.favorite.service.FavoriteService;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final UserService userService;

    public FavoriteController(FavoriteService favoriteService, UserService userService) {
        this.favoriteService = favoriteService;
        this.userService = userService;
    }

    // ==================== Teacher Favorites ====================

    @PostMapping("/teachers/{teacherId}")
    public ResponseEntity<ApiResponse<FavoriteTeacherResponse>> addFavoriteTeacher(
            Authentication authentication, @PathVariable Long teacherId) {
        Long userId = currentUserId(authentication);
        FavoriteTeacherResponse response = favoriteService.addFavoriteTeacher(userId, teacherId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Teacher added to favorites", response));
    }

    @GetMapping("/teachers")
    public ResponseEntity<ApiResponse<List<FavoriteTeacherResponse>>> getFavoriteTeachers(
            Authentication authentication) {
        Long userId = currentUserId(authentication);
        List<FavoriteTeacherResponse> response = favoriteService.getFavoriteTeachers(userId);
        return ResponseEntity.ok(ApiResponse.success("Favorite teachers fetched", response));
    }

    @DeleteMapping("/teachers/{teacherId}")
    public ResponseEntity<ApiResponse<Void>> removeFavoriteTeacher(
            Authentication authentication, @PathVariable Long teacherId) {
        Long userId = currentUserId(authentication);
        favoriteService.removeFavoriteTeacher(userId, teacherId);
        return ResponseEntity.ok(ApiResponse.success("Teacher removed from favorites"));
    }

    // ==================== Skill Favorites ====================

    @PostMapping("/skills/{skillId}")
    public ResponseEntity<ApiResponse<FavoriteSkillResponse>> addFavoriteSkill(
            Authentication authentication, @PathVariable Long skillId) {
        Long userId = currentUserId(authentication);
        FavoriteSkillResponse response = favoriteService.addFavoriteSkill(userId, skillId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Skill added to favorites", response));
    }

    @GetMapping("/skills")
    public ResponseEntity<ApiResponse<List<FavoriteSkillResponse>>> getFavoriteSkills(
            Authentication authentication) {
        Long userId = currentUserId(authentication);
        List<FavoriteSkillResponse> response = favoriteService.getFavoriteSkills(userId);
        return ResponseEntity.ok(ApiResponse.success("Favorite skills fetched", response));
    }

    @DeleteMapping("/skills/{skillId}")
    public ResponseEntity<ApiResponse<Void>> removeFavoriteSkill(
            Authentication authentication, @PathVariable Long skillId) {
        Long userId = currentUserId(authentication);
        favoriteService.removeFavoriteSkill(userId, skillId);
        return ResponseEntity.ok(ApiResponse.success("Skill removed from favorites"));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}