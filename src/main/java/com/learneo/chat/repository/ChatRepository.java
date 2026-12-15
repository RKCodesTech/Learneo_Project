package com.learneo.chat.repository;

import com.learneo.chat.entity.ChatMessage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class ChatRepository {

    private final JdbcTemplate jdbcTemplate;

    public ChatRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<ChatMessage> ROW_MAPPER = (rs, rowNum) -> {
        ChatMessage m = new ChatMessage();
        m.setId(rs.getLong("id"));
        m.setSenderId(rs.getLong("sender_id"));
        m.setReceiverId(rs.getLong("receiver_id"));
        m.setContent(rs.getString("content"));
        m.setRead(rs.getBoolean("is_read"));
        m.setSeen(rs.getBoolean("is_seen"));
        m.setDeleted(rs.getBoolean("is_deleted"));
        m.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return m;
    };

    public Long insert(ChatMessage message) {
        String sql = "INSERT INTO chat_messages (sender_id, receiver_id, content, is_read, is_seen, is_deleted, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW())";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, message.getSenderId());
            ps.setLong(2, message.getReceiverId());
            ps.setString(3, message.getContent());
            ps.setBoolean(4, message.isRead());
            ps.setBoolean(5, message.isSeen());
            ps.setBoolean(6, message.isDeleted());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) throw new IllegalStateException("Failed to get generated id");
        return key.longValue();
    }

    public List<ChatMessage> findConversation(Long userId1, Long userId2) {
        String sql = "SELECT * FROM chat_messages " +
                "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) " +
                "ORDER BY created_at ASC";
        return jdbcTemplate.query(sql, ROW_MAPPER, userId1, userId2, userId2, userId1);
    }

    public void markConversationAsSeen(Long senderId, Long receiverId) {
        String sql = "UPDATE chat_messages SET is_seen = TRUE, is_read = TRUE WHERE sender_id = ? AND receiver_id = ? AND is_seen = FALSE";
        jdbcTemplate.update(sql, senderId, receiverId);
    }

    public boolean editMessage(Long messageId, String newContent, Long senderId) {
        String sql = "UPDATE chat_messages SET content = ? WHERE id = ? AND sender_id = ?";
        return jdbcTemplate.update(sql, newContent, messageId, senderId) > 0;
    }

    public boolean deleteMessage(Long messageId, Long senderId) {
        String sql = "UPDATE chat_messages SET is_deleted = TRUE, content = 'This message was unsent' WHERE id = ? AND sender_id = ?";
        return jdbcTemplate.update(sql, messageId, senderId) > 0;
    }

    public int clearConversation(Long userId1, Long userId2) {
        String sql = "DELETE FROM chat_messages " +
                "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)";
        return jdbcTemplate.update(sql, userId1, userId2, userId2, userId1);
    }
}