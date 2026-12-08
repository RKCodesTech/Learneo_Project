package com.learneo.negotiation.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class NegotiationOffer {

    private Long id;
    private Long negotiationId;
    private Long senderId;
    private BigDecimal offeredPrice;
    private LocalDateTime proposedSchedule;
    private String message;
    private LocalDateTime createdAt;

    public NegotiationOffer() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getNegotiationId() {
        return negotiationId;
    }

    public void setNegotiationId(Long negotiationId) {
        this.negotiationId = negotiationId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public BigDecimal getOfferedPrice() {
        return offeredPrice;
    }

    public void setOfferedPrice(BigDecimal offeredPrice) {
        this.offeredPrice = offeredPrice;
    }

    public LocalDateTime getProposedSchedule() {
        return proposedSchedule;
    }

    public void setProposedSchedule(LocalDateTime proposedSchedule) {
        this.proposedSchedule = proposedSchedule;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}