package com.learneo.report.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReportCreateRequest {

    @NotBlank(message = "Entity type is required")
    private String reportedEntityType;

    @NotNull(message = "Entity ID is required")
    private Long reportedEntityId;

    @NotBlank(message = "Reason is required")
    @Size(max = 1000, message = "Reason must not exceed 1000 characters")
    private String reason;

    public ReportCreateRequest() {
    }

    public String getReportedEntityType() { return reportedEntityType; }
    public void setReportedEntityType(String reportedEntityType) { this.reportedEntityType = reportedEntityType; }

    public Long getReportedEntityId() { return reportedEntityId; }
    public void setReportedEntityId(Long reportedEntityId) { this.reportedEntityId = reportedEntityId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}