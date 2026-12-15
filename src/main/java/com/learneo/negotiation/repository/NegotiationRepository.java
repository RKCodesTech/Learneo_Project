package com.learneo.negotiation.repository;

import com.learneo.negotiation.entity.Negotiation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class NegotiationRepository {

    private final JdbcTemplate jdbcTemplate;

    public NegotiationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== RowMapper ====================

    private static final RowMapper<Negotiation> NEGOTIATION_ROW_MAPPER = (rs, rowNum) -> {
        Negotiation neg = new Negotiation();
        neg.setId(rs.getLong("id"));
        neg.setLearningRequestId(rs.getLong("learning_request_id"));
        neg.setStatus(rs.getString("status"));
        neg.setAgreedPrice(rs.getBigDecimal("agreed_price"));

        Timestamp agreedScheduleTs = rs.getTimestamp("agreed_schedule");
        if (agreedScheduleTs != null) {
            neg.setAgreedSchedule(agreedScheduleTs.toLocalDateTime());
        } else {
            String agreedScheduleStr = rs.getString("agreed_schedule");
            if (agreedScheduleStr != null && !agreedScheduleStr.isBlank()) {
                neg.setAgreedSchedule(parseFlexibleDateTime(agreedScheduleStr));
            }
        }

        neg.setCreatedAt(rs.getTimestamp("created_at") != null
                ? rs.getTimestamp("created_at").toLocalDateTime()
                : null);
        neg.setUpdatedAt(rs.getTimestamp("updated_at") != null
                ? rs.getTimestamp("updated_at").toLocalDateTime()
                : null);
        return neg;
    };

    private static LocalDateTime parseFlexibleDateTime(String value) {
        try {
            return LocalDateTime.parse(value);
        } catch (Exception ignored) {
            return Timestamp.valueOf(value).toLocalDateTime();
        }
    }

    // ==================== Insert ====================

    public Long insert(Negotiation negotiation) {
        String sql = "INSERT INTO negotiations " +
                "(learning_request_id, status, agreed_price, agreed_schedule, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, negotiation.getLearningRequestId());
            ps.setString(2, negotiation.getStatus());

            if (negotiation.getAgreedPrice() != null) {
                ps.setBigDecimal(3, negotiation.getAgreedPrice());
            } else {
                ps.setNull(3, java.sql.Types.DECIMAL);
            }

            if (negotiation.getAgreedSchedule() != null) {
                ps.setTimestamp(4, Timestamp.valueOf(negotiation.getAgreedSchedule()));
            } else {
                ps.setNull(4, java.sql.Types.TIMESTAMP);
            }

            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Failed to obtain generated id for negotiations insert");
        }
        return key.longValue();
    }

    // ==================== Read ====================

    public Optional<Negotiation> findById(Long id) {
        String sql = "SELECT id, learning_request_id, status, agreed_price, agreed_schedule, " +
                "created_at, updated_at FROM negotiations WHERE id = ?";
        List<Negotiation> results = jdbcTemplate.query(sql, NEGOTIATION_ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    public Optional<Negotiation> findActiveByLearningRequestId(Long learningRequestId) {
        String sql = "SELECT id, learning_request_id, status, agreed_price, agreed_schedule, " +
                "created_at, updated_at FROM negotiations " +
                "WHERE learning_request_id = ? AND status = 'IN_PROGRESS'";
        List<Negotiation> results = jdbcTemplate.query(sql, NEGOTIATION_ROW_MAPPER, learningRequestId);
        return results.stream().findFirst();
    }

    // ==================== Update ====================

    public boolean updateStatusAndAgreedTerms(Long id, String newStatus,
                                              BigDecimal agreedPrice,
                                              LocalDateTime agreedSchedule) {
        String sql = "UPDATE negotiations SET status = ?, agreed_price = ?, agreed_schedule = ?, " +
                "updated_at = NOW() WHERE id = ? AND status = 'IN_PROGRESS'";

        int rows = jdbcTemplate.update(sql,
                newStatus,
                agreedPrice,
                agreedSchedule != null ? Timestamp.valueOf(agreedSchedule) : null,
                id);

        return rows > 0;
    }
}