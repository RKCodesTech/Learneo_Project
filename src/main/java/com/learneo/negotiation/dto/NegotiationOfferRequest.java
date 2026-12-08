package com.learneo.negotiation.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class NegotiationOfferRequest {

    private BigDecimal offeredPrice;
    private LocalDateTime proposedSchedule;
    private String message;

    public NegotiationOfferRequest() {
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
}