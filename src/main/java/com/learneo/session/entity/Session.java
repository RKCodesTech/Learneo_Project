package com.learneo.session.entity;

import java.time.LocalDateTime;

public class Session {
    private Long id;
    private Long negotiationId;
    private Long paymentId;
    private LocalDateTime scheduledAt;
    private String status;
    
    // Naye Fields
    private Integer durationMinutes;
    private Long cancelledBy;
    private String cancelReason;
    private String tutorAttendance;
    private String learnerAttendance;
    private LocalDateTime completedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Session() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getNegotiationId() { return negotiationId; }
    public void setNegotiationId(Long negotiationId) { this.negotiationId = negotiationId; }
    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public Long getCancelledBy() { return cancelledBy; }
    public void setCancelledBy(Long cancelledBy) { this.cancelledBy = cancelledBy; }
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
    public String getTutorAttendance() { return tutorAttendance; }
    public void setTutorAttendance(String tutorAttendance) { this.tutorAttendance = tutorAttendance; }
    public String getLearnerAttendance() { return learnerAttendance; }
    public void setLearnerAttendance(String learnerAttendance) { this.learnerAttendance = learnerAttendance; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}