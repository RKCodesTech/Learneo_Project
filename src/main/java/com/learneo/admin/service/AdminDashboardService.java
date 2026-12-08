package com.learneo.admin.service;

import com.learneo.admin.dto.AdminDashboardResponse;
import com.learneo.admin.repository.AdminDashboardRepository;
import org.springframework.stereotype.Service;

@Service
public class AdminDashboardService {

    private final AdminDashboardRepository dashboardRepository;

    public AdminDashboardService(AdminDashboardRepository dashboardRepository) {
        this.dashboardRepository = dashboardRepository;
    }

    public AdminDashboardResponse getDashboardStats() {
        AdminDashboardResponse res = new AdminDashboardResponse();
        res.setTotalUsers(dashboardRepository.countTotalUsers());
        res.setActiveUsers(dashboardRepository.countActiveUsers());
        res.setTotalTeachers(dashboardRepository.countTotalTeachers());
        res.setTotalLearners(dashboardRepository.countTotalLearners());
        res.setTotalLearningRequests(dashboardRepository.countTotalLearningRequests());
        res.setTotalSessions(dashboardRepository.countTotalSessions());
        res.setPendingReports(dashboardRepository.countPendingReports());
        return res;
    }
}