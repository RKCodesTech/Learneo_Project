package com.learneo.report.dto;

import jakarta.validation.constraints.NotBlank;

public class ReportStatusUpdateRequest {

    @NotBlank(message = "Status is required")
    private String status;

    public ReportStatusUpdateRequest() {
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}