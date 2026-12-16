package com.learneo.skill.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.skill.dto.SkillRequest;
import com.learneo.skill.dto.SkillResponse;
import com.learneo.skill.service.SkillService;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skillService;
    private final UserService userService;

    public SkillController(SkillService skillService, UserService userService) {
        this.skillService = skillService;
        this.userService = userService;
    }

    // ==================== Create ====================

    @PostMapping
    public ResponseEntity<ApiResponse<SkillResponse>> addSkill(
            Authentication authentication,
            @Valid @RequestBody SkillRequest request) {

        Long userId = currentUserId(authentication);
        SkillResponse response = skillService.addSkill(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Skill added successfully", response));
    }

    // ==================== Read (authenticated) ====================

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<SkillResponse>>> getMySkills(
            Authentication authentication) {

        Long userId = currentUserId(authentication);
        List<SkillResponse> skills = skillService.getMySkills(userId);

        return ResponseEntity.ok(
                ApiResponse.success("My skills fetched successfully", skills));
    }

    // ==================== Read (single, public) ====================

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SkillResponse>> getSkillById(
            @PathVariable("id") Long id) {

        SkillResponse response = skillService.getSkillById(id);

        return ResponseEntity.ok(
                ApiResponse.success("Skill fetched successfully", response));
    }

    // ==================== Update ====================

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SkillResponse>> updateSkill(
            Authentication authentication,
            @PathVariable("id") Long id,
            @Valid @RequestBody SkillRequest request) {

        Long userId = currentUserId(authentication);
        SkillResponse response = skillService.updateSkill(userId, id, request);

        return ResponseEntity.ok(
                ApiResponse.success("Skill updated successfully", response));
    }

    // ==================== Deactivate (soft delete) ====================

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivateSkill(
            Authentication authentication,
            @PathVariable("id") Long id) {

        Long userId = currentUserId(authentication);
        skillService.deactivateSkill(userId, id);

        return ResponseEntity.ok(
                ApiResponse.success("Skill deactivated successfully"));
    }

    // ==================== Public listings ====================

    @GetMapping("/{skillId}/teachers")
    public ResponseEntity<ApiResponse<List<SkillResponse>>> getTeachersForSkill(
            @PathVariable("skillId") Long skillId) {

        List<SkillResponse> teachers = skillService.getTeachersForSkill(skillId);

        return ResponseEntity.ok(
                ApiResponse.success("Teachers fetched successfully", teachers));
    }

    @GetMapping("/{skillId}/learners")
    public ResponseEntity<ApiResponse<List<SkillResponse>>> getLearnersForSkill(
            @PathVariable("skillId") Long skillId) {

        List<SkillResponse> learners = skillService.getLearnersForSkill(skillId);

        return ResponseEntity.ok(
                ApiResponse.success("Learners fetched successfully", learners));
    }

    // ==================== Helpers ====================

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}