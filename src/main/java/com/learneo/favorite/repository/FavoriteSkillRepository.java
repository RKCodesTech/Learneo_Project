package com.learneo.favorite.repository;

import com.learneo.favorite.entity.FavoriteSkill;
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
public class FavoriteSkillRepository {

    private final JdbcTemplate jdbcTemplate;

    public FavoriteSkillRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<FavoriteSkill> ROW_MAPPER = (rs, rowNum) -> {
        FavoriteSkill fs = new FavoriteSkill();
        fs.setId(rs.getLong("id"));
        fs.setUserId(rs.getLong("user_id"));
        fs.setSkillId(rs.getLong("skill_id"));
        fs.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return fs;
    };

    public Long insert(FavoriteSkill favorite) {
        String sql = "INSERT INTO favorite_skills (user_id, skill_id, created_at) VALUES (?, ?, NOW())";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, favorite.getUserId());
            ps.setLong(2, favorite.getSkillId());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) throw new IllegalStateException("Failed to get generated id");
        return key.longValue();
    }

    public List<FavoriteSkill> findByUserId(Long userId) {
        String sql = "SELECT * FROM favorite_skills WHERE user_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER, userId);
    }

    public Optional<FavoriteSkill> findByUserIdAndSkillId(Long userId, Long skillId) {
        String sql = "SELECT * FROM favorite_skills WHERE user_id = ? AND skill_id = ?";
        List<FavoriteSkill> results = jdbcTemplate.query(sql, ROW_MAPPER, userId, skillId);
        return results.stream().findFirst();
    }

    public boolean delete(Long userId, Long skillId) {
        String sql = "DELETE FROM favorite_skills WHERE user_id = ? AND skill_id = ?";
        return jdbcTemplate.update(sql, userId, skillId) > 0;
    }
}