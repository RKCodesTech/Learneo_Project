package com.learneo.payment.repository;

import com.learneo.payment.entity.TutorPaymentDetail;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TutorPaymentDetailRepository {

    private final JdbcTemplate jdbcTemplate;

    public TutorPaymentDetailRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<TutorPaymentDetail> ROW_MAPPER = (rs, rowNum) -> {
        TutorPaymentDetail d = new TutorPaymentDetail();
        d.setUserId(rs.getLong("user_id"));
        d.setUpiId(rs.getString("upi_id"));
        d.setAccountHolderName(rs.getString("account_holder_name"));
        d.setQrCodeUrl(rs.getString("qr_code_url"));
        d.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return d;
    };

    public void saveOrUpdate(TutorPaymentDetail detail) {
        String sql = "INSERT INTO tutor_payment_details (user_id, upi_id, account_holder_name, qr_code_url, updated_at) " +
                "VALUES (?, ?, ?, ?, NOW()) " +
                "ON DUPLICATE KEY UPDATE upi_id = ?, account_holder_name = ?, qr_code_url = ?, updated_at = NOW()";
        jdbcTemplate.update(
                sql,
                detail.getUserId(),
                detail.getUpiId(),
                detail.getAccountHolderName(),
                detail.getQrCodeUrl(),
                detail.getUpiId(),
                detail.getAccountHolderName(),
                detail.getQrCodeUrl()
        );
    }

    public Optional<TutorPaymentDetail> findByUserId(Long userId) {
        String sql = "SELECT * FROM tutor_payment_details WHERE user_id = ?";
        List<TutorPaymentDetail> results = jdbcTemplate.query(sql, ROW_MAPPER, userId);
        return results.stream().findFirst();
    }
}