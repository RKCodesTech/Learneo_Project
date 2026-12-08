package com.learneo.skill.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class SkillRequest {

    @NotBlank(message = "Skill name is required.")
    @Size(max = 100, message = "Skill name cannot exceed 100 characters.")
    private String skillName;

    @NotBlank(message = "Category is required.")
    @Size(max = 80, message = "Category cannot exceed 80 characters.")
    private String category;

    @NotBlank(message = "Role type is required.")
    @Pattern(regexp = "^(?i)(TEACH|LEARN)$", message = "Role type must be TEACH or LEARN.")
    private String roleType;

    @NotBlank(message = "Skill level is required.")
    @Pattern(
            regexp = "^(?i)(BEGINNER|INTERMEDIATE|ADVANCED)$",
            message = "Skill level must be BEGINNER, INTERMEDIATE, or ADVANCED."
    )
    private String skillLevel;

    @NotBlank(message = "Description is required.")
    @Size(max = 2000, message = "Description cannot exceed 2000 characters.")
    private String description;

    @Size(max = 80, message = "Experience summary cannot exceed 80 characters.")
    private String experienceYears;

    @Size(max = 80, message = "Preferred learning mode cannot exceed 80 characters.")
    private String preferredMode;

    @NotNull(message = "Hourly rate is required.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Hourly rate cannot be negative.")
    @Digits(integer = 8, fraction = 2, message = "Hourly rate can have up to 8 digits and 2 decimals.")
    private BigDecimal hourlyRate;

    private Boolean offersFreeDemo;

    public SkillRequest() {
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getRoleType() {
        return roleType;
    }

    public void setRoleType(String roleType) {
        this.roleType = roleType;
    }

    public String getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(String skillLevel) {
        this.skillLevel = skillLevel;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(String experienceYears) {
        this.experienceYears = experienceYears;
    }

    public String getPreferredMode() {
        return preferredMode;
    }

    public void setPreferredMode(String preferredMode) {
        this.preferredMode = preferredMode;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public Boolean getOffersFreeDemo() {
        return offersFreeDemo;
    }

    public void setOffersFreeDemo(Boolean offersFreeDemo) {
        this.offersFreeDemo = offersFreeDemo;
    }
}
