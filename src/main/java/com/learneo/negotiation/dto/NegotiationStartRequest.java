package com.learneo.negotiation.dto;

public class NegotiationStartRequest {

    private Long learningRequestId;

    public NegotiationStartRequest() {
    }

    public Long getLearningRequestId() {
        return learningRequestId;
    }

    public void setLearningRequestId(Long learningRequestId) {
        this.learningRequestId = learningRequestId;
    }
}