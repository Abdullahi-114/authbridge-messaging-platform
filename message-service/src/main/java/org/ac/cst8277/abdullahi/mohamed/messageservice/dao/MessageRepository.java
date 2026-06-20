package org.ac.cst8277.abdullahi.mohamed.messageservice.dao;

import org.ac.cst8277.abdullahi.mohamed.messageservice.dtos.Message;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MessageRepository {

    private static final String BASE_SELECT = """
            SELECT id, producer_id, content, created_at
            FROM messages
            """;

    private static final String ORDER_BY_CREATED_AT_DESC = " ORDER BY created_at DESC";

    private static final RowMapper<Message> MESSAGE_ROW_MAPPER = (rs, rowNum) -> new Message(
            rs.getString("id"),
            rs.getString("producer_id"),
            rs.getString("content"),
            rs.getLong("created_at")
    );

    private final JdbcTemplate jdbcTemplate;

    public MessageRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Message> findAllMessages() {
        return jdbcTemplate.query(BASE_SELECT + ORDER_BY_CREATED_AT_DESC, MESSAGE_ROW_MAPPER);
    }

    public List<Message> findMessagesByProducer(String producerId) {
        String sql = BASE_SELECT + """
                WHERE producer_id = ?
                """ + ORDER_BY_CREATED_AT_DESC;

        return jdbcTemplate.query(sql, MESSAGE_ROW_MAPPER, producerId);
    }

    public List<Message> findMessagesBySubscriber(String subscriberId) {
        String sql = """
                SELECT m.id, m.producer_id, m.content, m.created_at
                FROM messages m
                JOIN subscriptions s ON m.producer_id = s.producer_id
                WHERE s.subscriber_id = ?
                ORDER BY m.created_at DESC
                """;

        return jdbcTemplate.query(sql, MESSAGE_ROW_MAPPER, subscriberId);
    }
}
