
package com.learneo.skill.repository;

import com.learneo.skill.entity.Skill;
import com.learneo.skill.entity.UserSkill;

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
public class SkillRepository {

    private final JdbcTemplate jdbcTemplate;

    public SkillRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== RowMappers ====================

    private static final RowMapper<Skill> SKILL_ROW_MAPPER = (rs, rowNum) -> {
        Skill skill = new Skill();
        skill.setId(rs.getLong("id"));
        skill.setName(rs.getString("name"));
        skill.setCategory(rs.getString("category"));
        skill.setCreatedAt(rs.getTimestamp("created_at") != null
                ? rs.getTimestamp("created_at").toLocalDateTime()
                : null);
        return skill;
    };

    private static final RowMapper<UserSkill> USER_SKILL_ROW_MAPPER = (rs, rowNum) -> {
        UserSkill userSkill = new UserSkill();
        userSkill.setId(rs.getLong("id"));
        userSkill.setUserId(rs.getLong("user_id"));
        userSkill.setSkillId(rs.getLong("skill_id"));
        userSkill.setRoleType(rs.getString("role_type"));
        userSkill.setSkillLevel(rs.getString("skill_level"));
        userSkill.setDescription(rs.getString("description"));
        userSkill.setExperienceYears(rs.getString("experience_years"));
        userSkill.setPreferredMode(rs.getString("preferred_mode"));
        userSkill.setHourlyRate(rs.getBigDecimal("hourly_rate"));
        userSkill.setOffersFreeDemo(rs.getBoolean("offers_free_demo"));
        userSkill.setActive(rs.getBoolean("is_active"));
        userSkill.setCreatedAt(rs.getTimestamp("created_at") != null
                ? rs.getTimestamp("created_at").toLocalDateTime()
                : null);
        userSkill.setUpdatedAt(rs.getTimestamp("updated_at") != null
                ? rs.getTimestamp("updated_at").toLocalDateTime()
                : null);
        return userSkill;
    };

    // ==================== Skill catalog ====================

    public Optional<Skill> findSkillById(Long id) {
        String sql = "SELECT id, name, category, created_at FROM skills WHERE id = ?";
        List<Skill> results = jdbcTemplate.query(sql, SKILL_ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    public Optional<Skill> findSkillByName(String name) {
        String sql = "SELECT id, name, category, created_at FROM skills WHERE name = ?";
        List<Skill> results = jdbcTemplate.query(sql, SKILL_ROW_MAPPER, name);
        return results.stream().findFirst();
    }

    /**
     * Atomically insert a skill if it does not exist, or return the existing one.
     * Uses ON DUPLICATE KEY UPDATE + LAST_INSERT_ID(id).
     */
    public Skill insertSkillIfNotExists(String name, String category) {
        String sql = "INSERT INTO skills (name, category, created_at) " +
                "VALUES (?, ?, NOW()) " +
                "ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, category);
            return ps;
        }, keyHolder);

        Long skillId = keyHolder.getKey() != null
                ? keyHolder.getKey().longValue()
                : null;

        if (skillId == null) {
            return findSkillByName(name)
                    .orElseThrow(() -> new IllegalStateException(
                            "Failed to insert or retrieve skill: " + name));
        }

        return findSkillById(skillId)
                .orElseThrow(() -> new IllegalStateException(
                        "Skill row not found after insert/reuse: id=" + skillId));
    }

    // ==================== User skills ====================

    
    /**
     * Find a user-skill row by primary key.
     * Note: does NOT filter by is_active — caller (Service) decides how to
     * treat inactive rows (e.g. 404 vs already-deactivated).
     */
    public Optional<UserSkill> findUserSkillById(Long id) {
        String sql = "SELECT id, user_id, skill_id, role_type, skill_level, description, " +
                "experience_years, preferred_mode, hourly_rate, offers_free_demo, " +
                "is_active, created_at, updated_at " +
                "FROM user_skills WHERE id = ?";
        List<UserSkill> results = jdbcTemplate.query(sql, USER_SKILL_ROW_MAPPER, id);
        return results.stream().findFirst();
    }
    public Long insertUserSkill(UserSkill userSkill) {
        String sql = "INSERT INTO user_skills " +
                "(user_id, skill_id, role_type, skill_level, description, " +
                "experience_years, preferred_mode, hourly_rate, offers_free_demo, " +
                "is_active, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            ps.setLong(1, userSkill.getUserId());
            ps.setLong(2, userSkill.getSkillId());
            ps.setString(3, userSkill.getRoleType());
            ps.setString(4, userSkill.getSkillLevel());
            ps.setString(5, userSkill.getDescription());
            ps.setString(6, userSkill.getExperienceYears());
            ps.setString(7, userSkill.getPreferredMode());
            ps.setBigDecimal(8, userSkill.getHourlyRate());
            ps.setBoolean(9, userSkill.isOffersFreeDemo());
            ps.setBoolean(10, userSkill.isActive());

            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();

        if (key == null) {
            throw new IllegalStateException(
                    "Failed to obtain generated id for user_skills insert");
        }

        return key.longValue();
    }

    public List<UserSkill> findUserSkillsByUserId(Long userId) {
        String sql = "SELECT id, user_id, skill_id, role_type, skill_level, description, " +
                "experience_years, preferred_mode, hourly_rate, offers_free_demo, " +
                "is_active, created_at, updated_at " +
                "FROM user_skills WHERE user_id = ? AND is_active = 1";

        return jdbcTemplate.query(sql, USER_SKILL_ROW_MAPPER, userId);
    }

    public List<UserSkill> findUserSkillsBySkillIdAndRole(
            Long skillId, String roleType) {

        String sql = "SELECT id, user_id, skill_id, role_type, skill_level, description, " +
                "experience_years, preferred_mode, hourly_rate, offers_free_demo, " +
                "is_active, created_at, updated_at " +
                "FROM user_skills WHERE skill_id = ? AND role_type = ? AND is_active = 1";

        return jdbcTemplate.query(sql, USER_SKILL_ROW_MAPPER, skillId, roleType);
    }

    public boolean updateUserSkill(UserSkill userSkill) {
        String sql = "UPDATE user_skills SET " +
                "skill_level = ?, description = ?, experience_years = ?, " +
                "preferred_mode = ?, hourly_rate = ?, offers_free_demo = ?, " +
                "updated_at = NOW() " +
                "WHERE id = ?";

        int rows = jdbcTemplate.update(sql,
                userSkill.getSkillLevel(),
                userSkill.getDescription(),
                userSkill.getExperienceYears(),
                userSkill.getPreferredMode(),
                userSkill.getHourlyRate(),
                userSkill.isOffersFreeDemo(),
                userSkill.getId());

        return rows > 0;
    }

    public boolean deactivateUserSkill(Long id) {
        String sql = "UPDATE user_skills SET is_active = 0, updated_at = NOW() WHERE id = ?";

        int rows = jdbcTemplate.update(sql, id);

        return rows > 0;
    }

    public boolean existsByUserIdAndSkillIdAndRoleType(
            Long userId, Long skillId, String roleType) {

        String sql = "SELECT COUNT(*) FROM user_skills " +
                "WHERE user_id = ? AND skill_id = ? AND role_type = ?";

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, userId, skillId, roleType);

        return count != null && count > 0;
    }
}
