package com.learneo.resource.repository;

import com.learneo.resource.entity.Resource;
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
public class ResourceRepository {

    private final JdbcTemplate jdbcTemplate;

    public ResourceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Resource> ROW_MAPPER = (rs, rowNum) -> {
        Resource r = new Resource();
        r.setId(rs.getLong("id"));
        r.setSkillId(rs.getLong("skill_id"));
        r.setUploaderId(rs.getLong("uploader_id"));
        r.setTitle(rs.getString("title"));
        r.setDescription(rs.getString("description"));
        r.setFileUrl(rs.getString("file_url"));
        r.setType(rs.getString("type"));
        r.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return r;
    };

    public Long insert(Resource resource) {
        String sql = "INSERT INTO resources (skill_id, uploader_id, title, description, file_url, type, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW())";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, resource.getSkillId());
            ps.setLong(2, resource.getUploaderId());
            ps.setString(3, resource.getTitle());
            ps.setString(4, resource.getDescription());
            ps.setString(5, resource.getFileUrl());
            ps.setString(6, resource.getType());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) throw new IllegalStateException("Failed to get generated id");
        return key.longValue();
    }

    public Optional<Resource> findById(Long id) {
        String sql = "SELECT * FROM resources WHERE id = ?";
        List<Resource> results = jdbcTemplate.query(sql, ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    public List<Resource> findBySkillId(Long skillId) {
        String sql = "SELECT * FROM resources WHERE skill_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER, skillId);
    }

    public boolean delete(Long id) {
        String sql = "DELETE FROM resources WHERE id = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }
}