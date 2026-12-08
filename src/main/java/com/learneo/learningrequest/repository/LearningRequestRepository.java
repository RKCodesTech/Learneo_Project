package com.learneo.learningrequest.repository;

import com.learneo.learningrequest.entity.LearningRequest;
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
public class LearningRequestRepository {

    private final JdbcTemplate jdbcTemplate;

    public LearningRequestRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== RowMapper ====================

    private static final RowMapper<LearningRequest> LEARNING_REQUEST_ROW_MAPPER = (rs, rowNum) -> {
        LearningRequest lr = new LearningRequest();
        lr.setId(rs.getLong("id"));
        lr.setRequesterId(rs.getLong("requester_id"));
        lr.setTeacherId(rs.getLong("teacher_id"));
        lr.setSkillId(rs.getLong("skill_id"));
        lr.setStatus(rs.getString("status"));
        lr.setMessage(rs.getString("message"));
        lr.setCreatedAt(rs.getTimestamp("created_at") != null
                ? rs.getTimestamp("created_at").toLocalDateTime()
                : null);
        lr.setUpdatedAt(rs.getTimestamp("updated_at") != null
                ? rs.getTimestamp("updated_at").toLocalDateTime()
                : null);
        return lr;
    };

    // ==================== Insert ====================

    public Long insert(LearningRequest learningRequest) {
        String sql = "INSERT INTO learning_requests " +
                "(requester_id, teacher_id, skill_id, status, message, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, learningRequest.getRequesterId());
            ps.setLong(2, learningRequest.getTeacherId());
            ps.setLong(3, learningRequest.getSkillId());
            ps.setString(4, learningRequest.getStatus());
            ps.setString(5, learningRequest.getMessage());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Failed to obtain generated id for learning_requests insert");
        }
        return key.longValue();
    }

    // ==================== Read — single ====================

    public Optional<LearningRequest> findById(Long id) {
        String sql = "SELECT id, requester_id, teacher_id, skill_id, status, message, " +
                "created_at, updated_at FROM learning_requests WHERE id = ?";
        List<LearningRequest> results = jdbcTemplate.query(sql, LEARNING_REQUEST_ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    // ==================== Read — lists ====================

    public List<LearningRequest> findByRequesterId(Long requesterId) {
        String sql = "SELECT id, requester_id, teacher_id, skill_id, status, message, " +
                "created_at, updated_at FROM learning_requests " +
                "WHERE requester_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, LEARNING_REQUEST_ROW_MAPPER, requesterId);
    }

    public List<LearningRequest> findByTeacherId(Long teacherId) {
        String sql = "SELECT id, requester_id, teacher_id, skill_id, status, message, " +
                "created_at, updated_at FROM learning_requests " +
                "WHERE teacher_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, LEARNING_REQUEST_ROW_MAPPER, teacherId);
    }

    // ==================== Update — status transition ====================

    /**
     * Race-safe status transition. Only updates rows currently in PENDING.
     * Returns true if exactly one row was updated.
     */
    public boolean updateStatus(Long id, String newStatus) {
        String sql = "UPDATE learning_requests SET status = ?, updated_at = NOW() " +
                "WHERE id = ? AND status = 'PENDING'";
        int rows = jdbcTemplate.update(sql, newStatus, id);
        return rows > 0;
    }

    // ==================== Duplicate check ====================

    public boolean existsPending(Long requesterId, Long teacherId, Long skillId) {
        String sql = "SELECT COUNT(*) FROM learning_requests " +
                "WHERE requester_id = ? AND teacher_id = ? AND skill_id = ? AND status = 'PENDING'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class,
                requesterId, teacherId, skillId);
        return count != null && count > 0;
    }
}