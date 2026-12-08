package com.learneo.payment.repository;

import com.learneo.payment.entity.Payment;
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
public class PaymentRepository {

    private final JdbcTemplate jdbcTemplate;

    public PaymentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Payment> PAYMENT_ROW_MAPPER = (rs, rowNum) -> {
        Payment p = new Payment();
        p.setId(rs.getLong("id"));
        p.setNegotiationId(rs.getLong("negotiation_id"));
        p.setPayerId(rs.getLong("payer_id"));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setStatus(rs.getString("status"));
        p.setTransactionReference(rs.getString("transaction_reference"));
        p.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        p.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return p;
    };

    public Long insert(Payment payment) {
        String sql = "INSERT INTO payments (negotiation_id, payer_id, amount, payment_method, status, transaction_reference, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, payment.getNegotiationId());
            ps.setLong(2, payment.getPayerId());
            ps.setBigDecimal(3, payment.getAmount());
            ps.setString(4, payment.getPaymentMethod());
            ps.setString(5, payment.getStatus());
            ps.setString(6, payment.getTransactionReference());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) throw new IllegalStateException("Failed to get generated id for payment");
        return key.longValue();
    }

    public Optional<Payment> findById(Long id) {
        String sql = "SELECT * FROM payments WHERE id = ?";
        List<Payment> results = jdbcTemplate.query(sql, PAYMENT_ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    public Optional<Payment> findByNegotiationId(Long negotiationId) {
        String sql = "SELECT * FROM payments WHERE negotiation_id = ?";
        List<Payment> results = jdbcTemplate.query(sql, PAYMENT_ROW_MAPPER, negotiationId);
        return results.stream().findFirst();
    }

    public boolean updateStatus(Long id, String newStatus) {
        String sql = "UPDATE payments SET status = ?, updated_at = NOW() WHERE id = ? AND status = 'PENDING'";
        return jdbcTemplate.update(sql, newStatus, id) > 0;
    }
}