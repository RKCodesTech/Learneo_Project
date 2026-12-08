package com.learneo.resource.service;

import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.common.exception.UnauthorizedException;
import com.learneo.resource.dto.ResourceCreateRequest;
import com.learneo.resource.dto.ResourceResponse;
import com.learneo.resource.entity.Resource;
import com.learneo.resource.repository.ResourceRepository;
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
public class ResourceService {

    private final ResourceRepository resourceRepo;
    private final SkillRepository skillRepo;
    private final UserService userService;

    public ResourceService(ResourceRepository resourceRepo, SkillRepository skillRepo, UserService userService) {
        this.resourceRepo = resourceRepo;
        this.skillRepo = skillRepo;
        this.userService = userService;
    }

    @Transactional
    public ResourceResponse createResource(Long currentUserId, ResourceCreateRequest request) {
        Skill skill = skillRepo.findSkillById(request.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        // Check if current user is a TEACHER for this skill
        List<UserSkill> teacherEntries = skillRepo.findUserSkillsBySkillIdAndRole(skill.getId(), "TEACH");
        boolean isTeacher = teacherEntries.stream().anyMatch(us -> us.getUserId().equals(currentUserId));
        
        if (!isTeacher) {
            throw new UnauthorizedException("Only teachers of this skill can upload resources");
        }

        Resource resource = new Resource();
        resource.setSkillId(skill.getId());
        resource.setUploaderId(currentUserId);
        resource.setTitle(request.getTitle());
        resource.setDescription(request.getDescription());
        resource.setFileUrl(request.getFileUrl());
        resource.setType(request.getType());

        Long id = resourceRepo.insert(resource);
        resource.setId(id);

        return toResponse(resource, skill);
    }

    public List<ResourceResponse> getResourcesForSkill(Long skillId) {
        Skill skill = skillRepo.findSkillById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        List<Resource> rows = resourceRepo.findBySkillId(skillId);
        List<ResourceResponse> out = new ArrayList<>();
        for (Resource r : rows) {
            out.add(toResponse(r, skill));
        }
        return out;
    }

    @Transactional
    public void deleteResource(Long currentUserId, Long resourceId) {
        Resource resource = resourceRepo.findById(resourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        if (!resource.getUploaderId().equals(currentUserId)) {
            throw new UnauthorizedException("You can only delete your own resources");
        }

        resourceRepo.delete(resourceId);
    }

    private ResourceResponse toResponse(Resource r, Skill skill) {
        ResourceResponse res = new ResourceResponse();
        res.setId(r.getId());
        res.setSkillId(r.getSkillId());
        res.setSkillName(skill.getName());
        res.setUploaderId(r.getUploaderId());
        res.setTitle(r.getTitle());
        res.setDescription(r.getDescription());
        res.setFileUrl(r.getFileUrl());
        res.setType(r.getType());
        res.setCreatedAt(r.getCreatedAt());

        User uploader = userService.findEntityById(r.getUploaderId());
        res.setUploaderName(uploader.getName());

        return res;
    }
}