package com.learneo.negotiation.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Negotiation {

    private Long id;
    private Long learningRequestId;
    private String status;
    private BigDecimal agreedPrice;
    private LocalDateTime agreedSchedule;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Negotiation() {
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
}