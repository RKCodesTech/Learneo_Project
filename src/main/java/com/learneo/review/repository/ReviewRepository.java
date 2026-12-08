package com.learneo.review.repository;

import com.learneo.review.entity.Review;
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
public class ReviewRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReviewRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Review> REVIEW_ROW_MAPPER = (rs, rowNum) -> {
        Review r = new Review();
        r.setId(rs.getLong("id"));
        r.setSessionId(rs.getLong("session_id"));
        r.setReviewerId(rs.getLong("reviewer_id"));
        r.setRevieweeId(rs.getLong("reviewee_id"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getString("comment"));
        r.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return r;
    };

    public Long insert(Review review) {
        String sql = "INSERT INTO reviews (session_id, reviewer_id, reviewee_id, rating, comment, created_at) " +
                "VALUES (?, ?, ?, ?, ?, NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, review.getSessionId());
            ps.setLong(2, review.getReviewerId());
            ps.setLong(3, review.getRevieweeId());
            ps.setInt(4, review.getRating());
            ps.setString(5, review.getComment());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) throw new IllegalStateException("Failed to get generated id for review");
        return key.longValue();
    }

    public Optional<Review> findById(Long id) {
        String sql = "SELECT * FROM reviews WHERE id = ?";
        List<Review> results = jdbcTemplate.query(sql, REVIEW_ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    public Optional<Review> findBySessionAndReviewer(Long sessionId, Long reviewerId) {
        String sql = "SELECT * FROM reviews WHERE session_id = ? AND reviewer_id = ?";
        List<Review> results = jdbcTemplate.query(sql, REVIEW_ROW_MAPPER, sessionId, reviewerId);
        return results.stream().findFirst();
    }

    public List<Review> findByRevieweeId(Long revieweeId) {
        String sql = "SELECT * FROM reviews WHERE reviewee_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, REVIEW_ROW_MAPPER, revieweeId);
    }
}