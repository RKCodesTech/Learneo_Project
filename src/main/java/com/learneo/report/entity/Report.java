package com.learneo.report.entity;

import java.time.LocalDateTime;

public class Report {

    private Long id;
    private Long reporterId;
    private String reportedEntityType;
    private Long reportedEntityId;
    private String reason;
    private String status;
    private LocalDateTime createdAt;

    public Report() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReporterId() { return reporterId; }
    public void setReporterId(Long reporterId) { this.reporterId = reporterId; }

    public String getReportedEntityType() { return reportedEntityType; }
    public void setReportedEntityType(String reportedEntityType) { this.reportedEntityType = reportedEntityType; }

    public Long getReportedEntityId() { return reportedEntityId; }
    public void setReportedEntityId(Long reportedEntityId) { this.reportedEntityId = reportedEntityId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}