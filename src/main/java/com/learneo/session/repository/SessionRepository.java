package com.learneo.session.repository;

import com.learneo.session.entity.Session;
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
public class SessionRepository {

    private final JdbcTemplate jdbcTemplate;

    public SessionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Session> SESSION_ROW_MAPPER = (rs, rowNum) -> {
        Session s = new Session();
        s.setId(rs.getLong("id"));
        s.setNegotiationId(rs.getLong("negotiation_id"));
        s.setPaymentId(rs.getLong("payment_id"));
        s.setScheduledAt(rs.getTimestamp("scheduled_at") != null ? rs.getTimestamp("scheduled_at").toLocalDateTime() : null);
        s.setStatus(rs.getString("status"));
        
        // Map Naye Columns
        s.setDurationMinutes(rs.getInt("duration_minutes"));
        s.setCancelledBy(rs.getObject("cancelled_by") != null ? rs.getLong("cancelled_by") : null);
        s.setCancelReason(rs.getString("cancel_reason"));
        s.setTutorAttendance(rs.getString("tutor_attendance"));
        s.setLearnerAttendance(rs.getString("learner_attendance"));
        s.setCompletedAt(rs.getTimestamp("completed_at") != null ? rs.getTimestamp("completed_at").toLocalDateTime() : null);

        s.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        s.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return s;
    };

    public Long insert(Session session) {
        String sql = "INSERT INTO sessions (negotiation_id, payment_id, scheduled_at, status, duration_minutes, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, session.getNegotiationId());
            ps.setLong(2, session.getPaymentId());
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(session.getScheduledAt()));
            ps.setString(4, session.getStatus());
            ps.setInt(5, session.getDurationMinutes() != null ? session.getDurationMinutes() : 60);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) throw new IllegalStateException("Failed to get generated id for session");
        return key.longValue();
    }

    public Optional<Session> findById(Long id) {
        String sql = "SELECT * FROM sessions WHERE id = ?";
        List<Session> results = jdbcTemplate.query(sql, SESSION_ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    public Optional<Session> findByNegotiationId(Long negotiationId) {
        String sql = "SELECT * FROM sessions WHERE negotiation_id = ?";
        List<Session> results = jdbcTemplate.query(sql, SESSION_ROW_MAPPER, negotiationId);
        return results.stream().findFirst();
    }

    public List<Session> findByUserId(Long userId) {
        String sql = "SELECT s.* FROM sessions s " +
                "JOIN negotiations n ON s.negotiation_id = n.id " +
                "JOIN learning_requests lr ON n.learning_request_id = lr.id " +
                "WHERE lr.requester_id = ? OR lr.teacher_id = ? " +
                "ORDER BY s.scheduled_at DESC";
        return jdbcTemplate.query(sql, SESSION_ROW_MAPPER, userId, userId);
    }

    public boolean updateStatus(Long id, String newStatus) {
        String sql = "UPDATE sessions SET status = ?, updated_at = NOW() WHERE id = ? AND status = 'SCHEDULED'";
        return jdbcTemplate.update(sql, newStatus, id) > 0;
    }
}