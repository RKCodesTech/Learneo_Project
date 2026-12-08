package com.learneo.report.service;

import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.ResourceNotFoundException;
import com.learneo.common.exception.UnauthorizedException;
import com.learneo.report.dto.ReportCreateRequest;
import com.learneo.report.dto.ReportResponse;
import com.learneo.report.entity.Report;
import com.learneo.report.repository.ReportRepository;
import com.learneo.skill.repository.SkillRepository;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reportRepo;
    private final UserService userService;
    private final SkillRepository skillRepository;
    private final JdbcTemplate jdbcTemplate;

    public ReportService(ReportRepository reportRepo,
                         UserService userService,
                         SkillRepository skillRepository,
                         JdbcTemplate jdbcTemplate) {
        this.reportRepo = reportRepo;
        this.userService = userService;
        this.skillRepository = skillRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public ReportResponse createReport(Long currentUserId, ReportCreateRequest request) {
        String type = request.getReportedEntityType().toUpperCase();
        if (!type.equals("USER") && !type.equals("SKILL") && !type.equals("RESOURCE")) {
            throw new BadRequestException("Invalid entity type. Allowed: USER, SKILL, RESOURCE");
        }

        // Validate existence
        if (type.equals("USER")) {
            if (request.getReportedEntityId().equals(currentUserId)) {
                throw new BadRequestException("You cannot report yourself");
            }
            userService.findEntityById(request.getReportedEntityId()); // throws if not found
        } else if (type.equals("SKILL")) {
            skillRepository.findSkillById(request.getReportedEntityId())
                    .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));
        } else { // RESOURCE
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM resources WHERE id = ?", Integer.class, request.getReportedEntityId());
            if (count == null || count == 0) {
                throw new ResourceNotFoundException("Resource not found");
            }
        }

        Report report = new Report();
        report.setReporterId(currentUserId);
        report.setReportedEntityType(type);
        report.setReportedEntityId(request.getReportedEntityId());
        report.setReason(request.getReason());
        report.setStatus("PENDING");

        Long id = reportRepo.insert(report);
        report.setId(id);

        return toResponse(report);
    }

    public List<ReportResponse> getMyReports(Long currentUserId) {
        List<Report> list = reportRepo.findByReporterId(currentUserId);
        return mapList(list);
    }

    public List<ReportResponse> getAllReports(Long currentUserId, String status) {
        validateAdmin(currentUserId);
        List<Report> list = reportRepo.findAll(status);
        return mapList(list);
    }

    @Transactional
    public ReportResponse updateStatus(Long currentUserId, Long reportId, String newStatus) {
        validateAdmin(currentUserId);

        if (!newStatus.equals("RESOLVED") && !newStatus.equals("DISMISSED")) {
            throw new BadRequestException("Invalid status. Allowed: RESOLVED, DISMISSED");
        }

        Report report = reportRepo.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));

        if (!report.getStatus().equals("PENDING")) {
            throw new BadRequestException("Only PENDING reports can be updated");
        }

        boolean updated = reportRepo.updateStatus(reportId, newStatus);
        if (!updated) {
            throw new BadRequestException("Report is no longer PENDING (concurrent update)");
        }

        report.setStatus(newStatus);
        return toResponse(report);
    }

    private void validateAdmin(Long userId) {
        User user = userService.findEntityById(userId);
        if (!"ADMIN".equals(user.getRole())) {
            throw new UnauthorizedException("Admin access required");
        }
    }

    private List<ReportResponse> mapList(List<Report> list) {
        List<ReportResponse> out = new ArrayList<>(list.size());
        for (Report r : list) {
            out.add(toResponse(r));
        }
        return out;
    }

    private ReportResponse toResponse(Report r) {
        ReportResponse res = new ReportResponse();
        res.setId(r.getId());
        res.setReporterId(r.getReporterId());
        res.setReportedEntityType(r.getReportedEntityType());
        res.setReportedEntityId(r.getReportedEntityId());
        res.setReason(r.getReason());
        res.setStatus(r.getStatus());
        res.setCreatedAt(r.getCreatedAt());

        User reporter = userService.findEntityById(r.getReporterId());
        res.setReporterName(reporter.getName());

        return res;
    }
}