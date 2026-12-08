package com.learneo.skill.service;

import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.common.exception.UnauthorizedException;
import com.learneo.skill.dto.SkillRequest;
import com.learneo.skill.dto.SkillResponse;
import com.learneo.skill.entity.Skill;
import com.learneo.skill.entity.UserSkill;
import com.learneo.skill.repository.SkillRepository;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SkillService {

    private static final String ROLE_TEACH = "TEACH";
    private static final String ROLE_LEARN = "LEARN";

    private final SkillRepository skillRepository;
    private final UserService userService;

    public SkillService(SkillRepository skillRepository, UserService userService) {
        this.skillRepository = skillRepository;
        this.userService = userService;
    }

    // ==================== Create ====================

    @Transactional
    public SkillResponse addSkill(Long userId, SkillRequest request) {
        validateTeachRules(request);

        // 1. Atomic insert-or-reuse of skill catalog
        Skill skill = skillRepository.insertSkillIfNotExists(
                request.getSkillName(),
                request.getCategory()
        );

        // 2. Duplicate (user_id, skill_id, role_type) guard
        if (skillRepository.existsByUserIdAndSkillIdAndRoleType(
                userId, skill.getId(), request.getRoleType())) {
            throw new BadRequestException(
                    "You already have a " + request.getRoleType() +
                    " entry for skill: " + skill.getName());
        }

        // 3. Build and insert user_skill row
        UserSkill userSkill = new UserSkill();
        userSkill.setUserId(userId);
        userSkill.setSkillId(skill.getId());
        userSkill.setRoleType(request.getRoleType());
        userSkill.setSkillLevel(request.getSkillLevel());
        userSkill.setDescription(request.getDescription());
        userSkill.setExperienceYears(request.getExperienceYears());
        userSkill.setPreferredMode(request.getPreferredMode());
        userSkill.setHourlyRate(request.getHourlyRate());
        userSkill.setOffersFreeDemo(Boolean.TRUE.equals(request.getOffersFreeDemo()));
        userSkill.setActive(true);

        Long newId = skillRepository.insertUserSkill(userSkill);
        userSkill.setId(newId);

        return toResponse(userSkill, skill);
    }

    // ==================== Read ====================

    public List<SkillResponse> getMySkills(Long userId) {
        List<UserSkill> rows = skillRepository.findUserSkillsByUserId(userId);
        List<SkillResponse> out = new ArrayList<>(rows.size());
        for (UserSkill row : rows) {
            Skill skill = skillRepository.findSkillById(row.getSkillId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Skill catalog entry missing for id: " + row.getSkillId()));
            out.add(toResponse(row, skill));
        }
        return out;
    }

    public SkillResponse getSkillById(Long userSkillId) {
        UserSkill userSkill = skillRepository.findUserSkillById(userSkillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User skill not found: " + userSkillId));

        if (!userSkill.isActive()) {
            throw new ResourceNotFoundException("User skill not found: " + userSkillId);
        }

        Skill skill = skillRepository.findSkillById(userSkill.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Skill catalog entry missing for id: " + userSkill.getSkillId()));

        return toResponse(userSkill, skill);
    }

    public List<SkillResponse> getTeachersForSkill(Long skillId) {
        return listBySkillAndRole(skillId, ROLE_TEACH);
    }

    public List<SkillResponse> getLearnersForSkill(Long skillId) {
        return listBySkillAndRole(skillId, ROLE_LEARN);
    }

    // ==================== Update ====================

    @Transactional
    public SkillResponse updateSkill(Long userId, Long userSkillId, SkillRequest request) {
        UserSkill existing = skillRepository.findUserSkillById(userSkillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User skill not found: " + userSkillId));

        if (!existing.isActive()) {
            throw new ResourceNotFoundException("User skill not found: " + userSkillId);
        }

        if (!existing.getUserId().equals(userId)) {
            throw new UnauthorizedException(
                    "You can only update your own skill entries");
        }

        // Role cannot be changed on update (uniqueness + semantics); keep existing roleType
        validateTeachRulesForRole(existing.getRoleType(), request);

        existing.setSkillLevel(request.getSkillLevel());
        existing.setDescription(request.getDescription());
        existing.setExperienceYears(request.getExperienceYears());
        existing.setPreferredMode(request.getPreferredMode());
        existing.setHourlyRate(request.getHourlyRate());
        existing.setOffersFreeDemo(Boolean.TRUE.equals(request.getOffersFreeDemo()));

        boolean updated = skillRepository.updateUserSkill(existing);
        if (!updated) {
            throw new ResourceNotFoundException("User skill not found: " + userSkillId);
        }

        Skill skill = skillRepository.findSkillById(existing.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Skill catalog entry missing for id: " + existing.getSkillId()));

        return toResponse(existing, skill);
    }

    // ==================== Delete (soft) ====================

    @Transactional
    public void deactivateSkill(Long userId, Long userSkillId) {
        UserSkill existing = skillRepository.findUserSkillById(userSkillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User skill not found: " + userSkillId));

        if (!existing.isActive()) {
            throw new ResourceNotFoundException("User skill not found: " + userSkillId);
        }

        if (!existing.getUserId().equals(userId)) {
            throw new UnauthorizedException(
                    "You can only deactivate your own skill entries");
        }

        boolean ok = skillRepository.deactivateUserSkill(userSkillId);
        if (!ok) {
            throw new ResourceNotFoundException("User skill not found: " + userSkillId);
        }
    }

    // ==================== Helpers ====================

    private List<SkillResponse> listBySkillAndRole(Long skillId, String roleType) {
        Skill skill = skillRepository.findSkillById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Skill not found: " + skillId));

        List<UserSkill> rows = skillRepository.findUserSkillsBySkillIdAndRole(skillId, roleType);
        List<SkillResponse> out = new ArrayList<>(rows.size());
        for (UserSkill row : rows) {
            out.add(toResponse(row, skill));
        }
        return out;
    }

    /**
     * Current implementation: hourlyRate is @NotNull in DTO and NOT NULL in DB,
     * therefore mandatory for BOTH roles. This helper documents intent and gives
     * a single place to change if the rule becomes role-specific later.
     */
    private void validateTeachRules(SkillRequest request) {
        validateTeachRulesForRole(request.getRoleType(), request);
    }

    private void validateTeachRulesForRole(String roleType, SkillRequest request) {
        if (ROLE_TEACH.equals(roleType) || ROLE_LEARN.equals(roleType)) {
            if (request.getHourlyRate() == null) {
                // Should already be caught by @NotNull, kept as a defensive check
                throw new BadRequestException("hourlyRate is required");
            }
        }
    }

    private SkillResponse toResponse(UserSkill userSkill, Skill skill) {
        SkillResponse response = new SkillResponse();

        // -- user_skills fields --
        response.setId(userSkill.getId());
        response.setUserId(userSkill.getUserId());
        response.setSkillId(userSkill.getSkillId());
        response.setRoleType(userSkill.getRoleType());
        response.setSkillLevel(userSkill.getSkillLevel());
        response.setDescription(userSkill.getDescription());
        response.setExperienceYears(userSkill.getExperienceYears());
        response.setPreferredMode(userSkill.getPreferredMode());
        response.setHourlyRate(userSkill.getHourlyRate());
        response.setOffersFreeDemo(userSkill.isOffersFreeDemo());
        response.setActive(userSkill.isActive());
        response.setCreatedAt(userSkill.getCreatedAt());
       

        // -- skill catalog fields --
        response.setSkillName(skill.getName());
        response.setCategory(skill.getCategory());

        // -- user fields (safe subset: name + profilePhoto only) --
        User user = userService.findEntityById(userSkill.getUserId());
        if (user != null) {
            response.setUserName(user.getName());
            response.setUserProfilePhoto(user.getProfilePhoto());
        }

        return response;
    }
}