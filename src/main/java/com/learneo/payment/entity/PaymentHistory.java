package com.learneo.payment.entity;

import java.time.LocalDateTime;

public class PaymentHistory {

    private Long id;
    private Long paymentId;
    private Long actionById;
    private String actionType; // INITIATED, UTR_SUBMITTED, VERIFIED, REJECTED
    private String oldStatus;
    private String newStatus;
    private String notes;
    private LocalDateTime createdAt;

    public PaymentHistory() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

    public Long getActionById() { return actionById; }
    public void setActionById(Long actionById) { this.actionById = actionById; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public String getOldStatus() { return oldStatus; }
    public void setOldStatus(String oldStatus) { this.oldStatus = oldStatus; }

    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String newStatus) { this.newStatus = newStatus; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}