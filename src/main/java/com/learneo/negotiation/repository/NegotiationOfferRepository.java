package com.learneo.negotiation.repository;

import com.learneo.negotiation.entity.NegotiationOffer;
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
public class NegotiationOfferRepository {

    private final JdbcTemplate jdbcTemplate;

    public NegotiationOfferRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== RowMapper ====================

    private static final RowMapper<NegotiationOffer> OFFER_ROW_MAPPER = (rs, rowNum) -> {
        NegotiationOffer offer = new NegotiationOffer();
        offer.setId(rs.getLong("id"));
        offer.setNegotiationId(rs.getLong("negotiation_id"));
        offer.setSenderId(rs.getLong("sender_id"));
        offer.setOfferedPrice(rs.getBigDecimal("offered_price"));
        offer.setProposedSchedule(rs.getTimestamp("proposed_schedule") != null
                ? rs.getTimestamp("proposed_schedule").toLocalDateTime()
                : null);
        offer.setMessage(rs.getString("message"));
        offer.setCreatedAt(rs.getTimestamp("created_at") != null
                ? rs.getTimestamp("created_at").toLocalDateTime()
                : null);
        return offer;
    };

    // ==================== Insert ====================

    public Long insert(NegotiationOffer offer) {
        String sql = "INSERT INTO negotiation_offers " +
                "(negotiation_id, sender_id, offered_price, proposed_schedule, message, created_at) " +
                "VALUES (?, ?, ?, ?, ?, NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, offer.getNegotiationId());
            ps.setLong(2, offer.getSenderId());
            ps.setBigDecimal(3, offer.getOfferedPrice());
            ps.setTimestamp(4, java.sql.Timestamp.valueOf(offer.getProposedSchedule()));
            ps.setString(5, offer.getMessage());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Failed to obtain generated id for negotiation_offers insert");
        }
        return key.longValue();
    }

    // ==================== Read ====================

    /**
     * Fetch all offers for a negotiation.
     * Ordered by created_at ASC (oldest first) so it reads like a chat history.
     */
    public List<NegotiationOffer> findByNegotiationId(Long negotiationId) {
        String sql = "SELECT id, negotiation_id, sender_id, offered_price, proposed_schedule, " +
                "message, created_at FROM negotiation_offers " +
                "WHERE negotiation_id = ? ORDER BY created_at ASC";
        return jdbcTemplate.query(sql, OFFER_ROW_MAPPER, negotiationId);
    }

    /**
     * Fetch only the most recent offer for a negotiation.
     * Used to determine the current active offer.
     */
    public Optional<NegotiationOffer> findLatestByNegotiationId(Long negotiationId) {
        String sql = "SELECT id, negotiation_id, sender_id, offered_price, proposed_schedule, " +
                "message, created_at FROM negotiation_offers " +
                "WHERE negotiation_id = ? ORDER BY created_at DESC LIMIT 1";
        List<NegotiationOffer> results = jdbcTemplate.query(sql, OFFER_ROW_MAPPER, negotiationId);
        return results.stream().findFirst();
    }
}