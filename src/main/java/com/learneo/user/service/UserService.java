package com.learneo.user.service;

import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.user.dto.PublicProfileResponse;
import com.learneo.user.dto.UpdateProfileRequest;
import com.learneo.user.dto.UserResponse;
import com.learneo.user.entity.User;
import com.learneo.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User findEntityByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    public User findEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public UserResponse getMyProfile(String email) {
        User user = findEntityByEmail(email);
        return UserResponse.fromUser(user, true);
    }

    // PURANA METHOD: Iska naam badal diya taaki naye method se clash na ho
    public UserResponse getBasicPublicProfile(Long userId) {
        User user = findEntityById(userId);
        return UserResponse.fromUser(user, false);
    }

    public UserResponse updateProfile(String email, UpdateProfileRequest request) {
        User existing = findEntityByEmail(email);

        String trimmedName = request.getName().trim();
        String trimmedBio = request.getBio() != null ? request.getBio().trim() : null;
        String trimmedPhoto = request.getProfilePhoto() != null ? request.getProfilePhoto().trim() : null;
        String trimmedPhone = request.getPhone() != null ? request.getPhone().trim() : null;

        User updated = userRepository.updateProfile(
                existing.getId(),
                trimmedName,
                trimmedBio,
                trimmedPhoto,
                trimmedPhone
        );
        return UserResponse.fromUser(updated, true);
    }

    // ==========================================
    // NAYA METHOD: Full Public Profile Fetch
    // ==========================================
    public PublicProfileResponse getDetailedPublicProfile(Long userId) {
        User user = findEntityById(userId);

        PublicProfileResponse response = new PublicProfileResponse();
        response.setId(user.getId());
        response.setName(user.getName() != null ? user.getName() : "Unknown User");
        response.setProfilePhoto(user.getProfilePhoto());
        response.setBio(user.getBio());
        response.setRole(user.getRole() != null ? user.getRole() : "USER");
        response.setCreatedAt(user.getCreatedAt());

        // Temporarily skipping complex SQL to prevent crash
        try {
            response.setSkills(userRepository.getUserSkillsForProfile(userId));
        } catch (Exception e) {
            System.out.println("Error fetching skills: " + e.getMessage());
        }

        // Dummy values for stats to test UI
        response.setCompletedSessionsAsTeacher(0);
        response.setCompletedSessionsAsLearner(0);
        response.setTotalReviews(0);
        response.setAverageRating(0.0);
        response.setRecentReviews(new java.util.ArrayList<>());

        return response;
    }
}