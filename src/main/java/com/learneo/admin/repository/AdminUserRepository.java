package com.learneo.admin.repository;

import com.learneo.admin.dto.AdminUserResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AdminUserRepository {

    private final JdbcTemplate jdbcTemplate;

    public AdminUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<AdminUserResponse> USER_ROW_MAPPER = (rs, rowNum) -> {
        AdminUserResponse u = new AdminUserResponse();
        u.setId(rs.getLong("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRole(rs.getString("role"));
        u.setActive(rs.getBoolean("is_active"));
        u.setProfilePhoto(rs.getString("profile_photo"));
        u.setBio(rs.getString("bio"));
        u.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return u;
    };

    public List<AdminUserResponse> findAllUsers() {
        String sql = "SELECT id, name, email, phone, role, is_active, profile_photo, bio, created_at " +
                "FROM users ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, USER_ROW_MAPPER);
    }

    public Optional<AdminUserResponse> findUserById(Long id) {
        String sql = "SELECT id, name, email, phone, role, is_active, profile_photo, bio, created_at " +
                "FROM users WHERE id = ?";
        List<AdminUserResponse> results = jdbcTemplate.query(sql, USER_ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    public boolean updateActiveStatus(Long id, boolean active) {
        String sql = "UPDATE users SET is_active = ?, updated_at = NOW() WHERE id = ?";
        return jdbcTemplate.update(sql, active, id) > 0;
    }
}