package com.learneo.report.repository;

import com.learneo.report.entity.Report;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ReportRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReportRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Report> ROW_MAPPER = (rs, rowNum) -> {
        Report r = new Report();
        r.setId(rs.getLong("id"));
        r.setReporterId(rs.getLong("reporter_id"));
        r.setReportedEntityType(rs.getString("reported_entity_type"));
        r.setReportedEntityId(rs.getLong("reported_entity_id"));
        r.setReason(rs.getString("reason"));
        r.setStatus(rs.getString("status"));
        r.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return r;
    };

    public Long insert(Report report) {
        String sql = "INSERT INTO reports (reporter_id, reported_entity_type, reported_entity_id, reason, status, created_at) " +
                "VALUES (?, ?, ?, ?, ?, NOW())";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, report.getReporterId());
            ps.setString(2, report.getReportedEntityType());
            ps.setLong(3, report.getReportedEntityId());
            ps.setString(4, report.getReason());
            ps.setString(5, report.getStatus());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) throw new IllegalStateException("Failed to get generated id");
        return key.longValue();
    }

    public Optional<Report> findById(Long id) {
        String sql = "SELECT * FROM reports WHERE id = ?";
        List<Report> results = jdbcTemplate.query(sql, ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    public List<Report> findByReporterId(Long reporterId) {
        String sql = "SELECT * FROM reports WHERE reporter_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER, reporterId);
    }

    public List<Report> findAll(String statusFilter) {
        if (statusFilter != null && !statusFilter.isEmpty()) {
            String sql = "SELECT * FROM reports WHERE status = ? ORDER BY created_at DESC";
            return jdbcTemplate.query(sql, ROW_MAPPER, statusFilter);
        } else {
            String sql = "SELECT * FROM reports ORDER BY created_at DESC";
            return jdbcTemplate.query(sql, ROW_MAPPER);
        }
    }

    public boolean updateStatus(Long id, String newStatus) {
        String sql = "UPDATE reports SET status = ? WHERE id = ? AND status = 'PENDING'";
        return jdbcTemplate.update(sql, newStatus, id) > 0;
    }
}