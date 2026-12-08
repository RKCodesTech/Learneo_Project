package com.learneo.negotiation.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class NegotiationResponse {

    // --- Negotiation fields ---
    private Long id;
    private Long learningRequestId;
    private String status;
    private BigDecimal agreedPrice;
    private LocalDateTime agreedSchedule;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // --- Learning Request Context ---
    private Long requesterId;
    private String requesterName;
    private Long teacherId;
    private String teacherName;
    private String skillName;

    // --- Shortcut for latest offer ---
    private NegotiationOfferResponse latestOffer;

    public NegotiationResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getLearningRequestId() {
        return learningRequestId;
    }

    public void setLearningRequestId(Long learningRequestId) {
        this.learningRequestId = learningRequestId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getAgreedPrice() {
        return agreedPrice;
    }

    public void setAgreedPrice(BigDecimal agreedPrice) {
        this.agreedPrice = agreedPrice;
    }

    public LocalDateTime getAgreedSchedule() {
        return agreedSchedule;
    }

    public void setAgreedSchedule(LocalDateTime agreedSchedule) {
        this.agreedSchedule = agreedSchedule;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(Long requesterId) {
        this.requesterId = requesterId;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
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

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public NegotiationOfferResponse getLatestOffer() {
        return latestOffer;
    }

    public void setLatestOffer(NegotiationOfferResponse latestOffer) {
        this.latestOffer = latestOffer;
    }
}