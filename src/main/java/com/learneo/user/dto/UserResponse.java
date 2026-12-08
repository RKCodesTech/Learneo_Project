package com.learneo.user.dto;

import java.time.LocalDateTime;

import com.learneo.user.entity.User;

public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private String profilePhoto;
    private String bio;
    private String phone;
    private String role;
    private boolean active;
    private LocalDateTime createdAt;

    public UserResponse() {
    }

    /**
     * Converts a User entity into a safe response DTO.
     * Password is never included; private contact fields (email, phone) are included only for the owner.
     */
    public static UserResponse fromUser(User user, boolean includePrivateContact) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setProfilePhoto(user.getProfilePhoto());
        dto.setBio(user.getBio());
        dto.setRole(user.getRole());
        dto.setActive(user.isActive());
        dto.setCreatedAt(user.getCreatedAt());

        if (includePrivateContact) {
            dto.setEmail(user.getEmail());
            dto.setPhone(user.getPhone());
        }
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProfilePhoto() {
        return profilePhoto;
    }

    public void setProfilePhoto(String profilePhoto) {
        this.profilePhoto = profilePhoto;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
