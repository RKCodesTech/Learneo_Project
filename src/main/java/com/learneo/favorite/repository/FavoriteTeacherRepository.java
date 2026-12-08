package com.learneo.favorite.repository;

import com.learneo.favorite.entity.FavoriteTeacher;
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
public class FavoriteTeacherRepository {

    private final JdbcTemplate jdbcTemplate;

    public FavoriteTeacherRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<FavoriteTeacher> ROW_MAPPER = (rs, rowNum) -> {
        FavoriteTeacher ft = new FavoriteTeacher();
        ft.setId(rs.getLong("id"));
        ft.setUserId(rs.getLong("user_id"));
        ft.setTeacherId(rs.getLong("teacher_id"));
        ft.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return ft;
    };

    public Long insert(FavoriteTeacher favorite) {
        String sql = "INSERT INTO favorite_teachers (user_id, teacher_id, created_at) VALUES (?, ?, NOW())";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, favorite.getUserId());
            ps.setLong(2, favorite.getTeacherId());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) throw new IllegalStateException("Failed to get generated id");
        return key.longValue();
    }

    public List<FavoriteTeacher> findByUserId(Long userId) {
        String sql = "SELECT * FROM favorite_teachers WHERE user_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER, userId);
    }

    public Optional<FavoriteTeacher> findByUserIdAndTeacherId(Long userId, Long teacherId) {
        String sql = "SELECT * FROM favorite_teachers WHERE user_id = ? AND teacher_id = ?";
        List<FavoriteTeacher> results = jdbcTemplate.query(sql, ROW_MAPPER, userId, teacherId);
        return results.stream().findFirst();
    }

    public boolean delete(Long userId, Long teacherId) {
        String sql = "DELETE FROM favorite_teachers WHERE user_id = ? AND teacher_id = ?";
        return jdbcTemplate.update(sql, userId, teacherId) > 0;
    }
}