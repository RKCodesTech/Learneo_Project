package com.learneo.user.service;

import org.springframework.stereotype.Service;

import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.user.dto.UpdateProfileRequest;
import com.learneo.user.dto.UserResponse;
import com.learneo.user.entity.User;
import com.learneo.user.repository.UserRepository;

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

    public UserResponse getPublicProfile(Long userId) {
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
}
