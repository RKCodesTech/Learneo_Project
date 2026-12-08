package com.learneo.admin.service;

import com.learneo.admin.dto.AdminUserResponse;
import com.learneo.admin.repository.AdminUserRepository;
import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminUserService {

    private final AdminUserRepository adminUserRepository;

    public AdminUserService(AdminUserRepository adminUserRepository) {
        this.adminUserRepository = adminUserRepository;
    }

    public List<AdminUserResponse> getAllUsers() {
        return adminUserRepository.findAllUsers();
    }

    public AdminUserResponse getUserById(Long id) {
        return adminUserRepository.findUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    @Transactional
    public AdminUserResponse updateUserActiveStatus(Long currentAdminId, Long targetUserId, boolean active) {
        if (currentAdminId.equals(targetUserId)) {
            throw new BadRequestException("Admin cannot change their own active status");
        }

        // Verify user exists first
        getUserById(targetUserId);

        boolean updated = adminUserRepository.updateActiveStatus(targetUserId, active);
        if (!updated) {
            throw new ResourceNotFoundException("User not found: " + targetUserId);
        }

        return getUserById(targetUserId);
    }
}