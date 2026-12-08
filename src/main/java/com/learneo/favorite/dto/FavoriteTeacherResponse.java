package com.learneo.favorite.dto;

import java.time.LocalDateTime;

public class FavoriteTeacherResponse {

    private Long id;
    private Long teacherId;
    private String teacherName;
    private String teacherProfilePhoto;
    private LocalDateTime favoritedAt;

    public FavoriteTeacherResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getTeacherProfilePhoto() {
        return teacherProfilePhoto;
    }

    public void setTeacherProfilePhoto(String teacherProfilePhoto) {
        this.teacherProfilePhoto = teacherProfilePhoto;
    }

    public LocalDateTime getFavoritedAt() {
        return favoritedAt;
    }

    public void setFavoritedAt(LocalDateTime favoritedAt) {
        this.favoritedAt = favoritedAt;
    }
}