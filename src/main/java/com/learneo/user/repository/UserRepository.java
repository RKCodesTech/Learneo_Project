
package com.learneo.user.repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.learneo.user.dto.PublicProfileResponse;
import com.learneo.user.entity.User;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();

        user.setId(rs.getLong("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setProfilePhoto(rs.getString("profile_photo"));
        user.setBio(rs.getString("bio"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("is_active"));

        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) {
            user.setCreatedAt(createdTs.toLocalDateTime());
        }

        Timestamp updatedTs = rs.getTimestamp("updated_at");
        if (updatedTs != null) {
            user.setUpdatedAt(updatedTs.toLocalDateTime());
        }

        return user;
    };

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        List<User> results = jdbcTemplate.query(sql, userRowMapper, id);

        return results.stream().findFirst();
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        List<User> results = jdbcTemplate.query(sql, userRowMapper, email);

        return results.stream().findFirst();
    }

    public User updateProfile(
            Long id,
            String name,
            String bio,
            String profilePhoto,
            String phone) {

        String sql = """
                UPDATE users
                SET name = ?, bio = ?, profile_photo = ?, phone = ?
                WHERE id = ?
                """;

        jdbcTemplate.update(sql, name, bio, profilePhoto, phone, id);

        return findById(id).orElse(null);
    }

    // ==========================================
    // PUBLIC PROFILE METHODS
    // ==========================================

    /**
     * Fetch user's TEACH / LEARN skills.
     */
    public List<PublicProfileResponse.PublicSkillDto>
            getUserSkillsForProfile(Long userId) {

        String sql = """
                SELECT
                    s.id AS skill_id,
                    s.name AS skill_name,
                    s.category,
                    us.role_type,
                    us.skill_level,
                    us.description,
                    us.hourly_rate,
                    us.preferred_mode
                FROM user_skills us
                JOIN skills s ON us.skill_id = s.id
                WHERE us.user_id = ?
                  AND us.is_active = TRUE
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            PublicProfileResponse.PublicSkillDto dto =
                    new PublicProfileResponse.PublicSkillDto();

            dto.setSkillId(rs.getLong("skill_id"));
            dto.setSkillName(rs.getString("skill_name"));
            dto.setCategory(rs.getString("category"));
            dto.setRoleType(rs.getString("role_type"));
            dto.setSkillLevel(rs.getString("skill_level"));
            dto.setDescription(rs.getString("description"));
            dto.setHourlyRate(rs.getBigDecimal("hourly_rate"));
            dto.setPreferredMode(rs.getString("preferred_mode"));

            return dto;
        }, userId);
    }

    /**
     * Count completed sessions as a teacher.
     */
    public int countCompletedSessionsAsTeacher(Long userId) {

        String sql = """
                SELECT COUNT(DISTINCT s.id)
                FROM sessions s
                JOIN negotiations n ON s.negotiation_id = n.id
                JOIN learning_requests lr
                    ON n.learning_request_id = lr.id
                WHERE lr.teacher_id = ?
                  AND s.status = 'COMPLETED'
                """;

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, userId);

        return count != null ? count : 0;
    }

    /**
     * Count completed sessions as a learner/requester.
     */
    public int countCompletedSessionsAsLearner(Long userId) {

        String sql = """
                SELECT COUNT(DISTINCT s.id)
                FROM sessions s
                JOIN negotiations n ON s.negotiation_id = n.id
                JOIN learning_requests lr
                    ON n.learning_request_id = lr.id
                WHERE lr.requester_id = ?
                  AND s.status = 'COMPLETED'
                """;

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, userId);

        return count != null ? count : 0;
    }

    /**
     * Fetch reviews received by a user.
     */
    public List<PublicProfileResponse.PublicReviewDto>
            getReviewsForUser(Long userId) {

        String sql = """
                SELECT
                    r.rating,
                    r.comment,
                    r.created_at,
                    u.name AS reviewer_name
                FROM reviews r
                JOIN users u ON r.reviewer_id = u.id
                WHERE r.reviewee_id = ?
                ORDER BY r.created_at DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            PublicProfileResponse.PublicReviewDto dto =
                    new PublicProfileResponse.PublicReviewDto();

            dto.setRating(rs.getInt("rating"));
            dto.setComment(rs.getString("comment"));
            dto.setReviewerName(rs.getString("reviewer_name"));

            Timestamp createdTs = rs.getTimestamp("created_at");
            if (createdTs != null) {
                dto.setCreatedAt(createdTs.toLocalDateTime());
            }

            return dto;
        }, userId);
    }

    /**
     * Fetch average rating.
     * Returns null when no reviews exist.
     */
    public Double getAverageRatingForUser(Long userId) {

        String sql = """
                SELECT AVG(rating)
                FROM reviews
                WHERE reviewee_id = ?
                """;

        return jdbcTemplate.queryForObject(
                sql, Double.class, userId);
    }
}
