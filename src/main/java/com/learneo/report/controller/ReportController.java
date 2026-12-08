package com.learneo.report.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.report.dto.ReportCreateRequest;
import com.learneo.report.dto.ReportResponse;
import com.learneo.report.dto.ReportStatusUpdateRequest;
import com.learneo.report.service.ReportService;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;
    private final UserService userService;

    public ReportController(ReportService reportService, UserService userService) {
        this.reportService = reportService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReportResponse>> createReport(
            Authentication authentication,
            @Valid @RequestBody ReportCreateRequest request) {
        Long userId = currentUserId(authentication);
        ReportResponse response = reportService.createReport(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Report submitted successfully", response));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ReportResponse>>> getMyReports(Authentication authentication) {
        Long userId = currentUserId(authentication);
        List<ReportResponse> response = reportService.getMyReports(userId);
        return ResponseEntity.ok(ApiResponse.success("My reports fetched", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReportResponse>>> getAllReports(
            Authentication authentication,
            @RequestParam(required = false) String status) {
        Long userId = currentUserId(authentication);
        List<ReportResponse> response = reportService.getAllReports(userId, status);
        return ResponseEntity.ok(ApiResponse.success("All reports fetched", response));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ReportResponse>> updateStatus(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ReportStatusUpdateRequest request) {
        Long userId = currentUserId(authentication);
        ReportResponse response = reportService.updateStatus(userId, id, request.getStatus());
        return ResponseEntity.ok(ApiResponse.success("Report status updated", response));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}