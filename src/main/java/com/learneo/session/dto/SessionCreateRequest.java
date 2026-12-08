package com.learneo.session.dto;

public class SessionCreateRequest {

    private Long negotiationId;

    public SessionCreateRequest() {
    }

    public Long getNegotiationId() {
        return negotiationId;
    }

    public void setNegotiationId(Long negotiationId) {
        this.negotiationId = negotiationId;
    }
}