package com.learneo.user.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class PublicProfileResponse {

    private Long id;
    private String name;
    private String profilePhoto;
    private String bio;
    private String role;
    private LocalDateTime createdAt;

    private List<PublicSkillDto> skills = new ArrayList<>();
    private int completedSessionsAsTeacher;
    private int completedSessionsAsLearner;
    
    private double averageRating;
    private int totalReviews;
    private List<PublicReviewDto> recentReviews = new ArrayList<>();

    public PublicProfileResponse() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getProfilePhoto() { return profilePhoto; }
    public void setProfilePhoto(String profilePhoto) { this.profilePhoto = profilePhoto; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<PublicSkillDto> getSkills() { return skills; }
    public void setSkills(List<PublicSkillDto> skills) { this.skills = skills != null ? skills : new ArrayList<>(); }

    public int getCompletedSessionsAsTeacher() { return completedSessionsAsTeacher; }
    public void setCompletedSessionsAsTeacher(int completedSessionsAsTeacher) { this.completedSessionsAsTeacher = completedSessionsAsTeacher; }

    public int getCompletedSessionsAsLearner() { return completedSessionsAsLearner; }
    public void setCompletedSessionsAsLearner(int completedSessionsAsLearner) { this.completedSessionsAsLearner = completedSessionsAsLearner; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }

    public List<PublicReviewDto> getRecentReviews() { return recentReviews; }
    public void setRecentReviews(List<PublicReviewDto> recentReviews) { this.recentReviews = recentReviews != null ? recentReviews : new ArrayList<>(); }

    // ==========================================
    // INNER CLASSES
    // ==========================================

    public static class PublicSkillDto {
        private Long skillId;
        private String skillName;
        private String category;
        private String roleType; 
        private String skillLevel;
        private String description;
        private BigDecimal hourlyRate; 
        private String preferredMode;

        public PublicSkillDto() {}

        public Long getSkillId() { return skillId; }
        public void setSkillId(Long skillId) { this.skillId = skillId; }

        public String getSkillName() { return skillName; }
        public void setSkillName(String skillName) { this.skillName = skillName; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        public String getRoleType() { return roleType; }
        public void setRoleType(String roleType) { this.roleType = roleType; }

        public String getSkillLevel() { return skillLevel; }
        public void setSkillLevel(String skillLevel) { this.skillLevel = skillLevel; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public BigDecimal getHourlyRate() { return hourlyRate; }
        public void setHourlyRate(BigDecimal hourlyRate) { this.hourlyRate = hourlyRate; }

        public String getPreferredMode() { return preferredMode; }
        public void setPreferredMode(String preferredMode) { this.preferredMode = preferredMode; }
    }

    public static class PublicReviewDto {
        private Integer rating;
        private String comment;
        private String reviewerName;
        private LocalDateTime createdAt;

        public PublicReviewDto() {}

        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }

        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }

        public String getReviewerName() { return reviewerName; }
        public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }

        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }
}