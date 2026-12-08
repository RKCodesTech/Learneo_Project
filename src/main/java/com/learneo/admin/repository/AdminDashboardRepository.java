package com.learneo.admin.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminDashboardRepository {

    private final JdbcTemplate jdbcTemplate;

    public AdminDashboardRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long countTotalUsers() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Long.class);
    }

    public long countActiveUsers() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE is_active = 1", Long.class);
    }

    public long countTotalTeachers() {
        String sql = "SELECT COUNT(DISTINCT user_id) FROM user_skills WHERE role_type = 'TEACH' AND is_active = 1";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    public long countTotalLearners() {
        String sql = "SELECT COUNT(DISTINCT user_id) FROM user_skills WHERE role_type = 'LEARN' AND is_active = 1";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    public long countTotalLearningRequests() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM learning_requests", Long.class);
    }

    public long countTotalSessions() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sessions", Long.class);
    }

    public long countPendingReports() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reports WHERE status = 'PENDING'", Long.class);
    }
}