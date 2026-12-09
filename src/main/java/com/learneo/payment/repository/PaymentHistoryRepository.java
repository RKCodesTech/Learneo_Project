package com.learneo.payment.repository;

import com.learneo.payment.entity.PaymentHistory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentHistoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public PaymentHistoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insert(PaymentHistory history) {
        String sql = "INSERT INTO payment_history (payment_id, action_by_id, action_type, old_status, new_status, notes, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW())";
        jdbcTemplate.update(sql, 
            history.getPaymentId(), 
            history.getActionById(), 
            history.getActionType(), 
            history.getOldStatus(), 
            history.getNewStatus(), 
            history.getNotes()
        );
    }
}