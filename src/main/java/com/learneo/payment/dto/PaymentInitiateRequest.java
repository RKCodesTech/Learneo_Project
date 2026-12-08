package com.learneo.payment.dto;

public class PaymentInitiateRequest {

    private Long negotiationId;
    private String paymentMethod;

    public PaymentInitiateRequest() {
    }

    public Long getNegotiationId() {
        return negotiationId;
    }

    public void setNegotiationId(Long negotiationId) {
        this.negotiationId = negotiationId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}