package com.mose.inventoryservice.repository;

import com.mose.inventoryservice.model.Ticket;
import com.mose.inventoryservice.model.TicketStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TicketRepository {
    private final JdbcTemplate jdbcTemplate;
    public TicketRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // RowMapper to convert SQL result to java Record
    private final RowMapper<Ticket> ticketRowMapper = (rs, rowNum) -> new Ticket(
            UUID.fromString(rs.getString("id")),
            UUID.fromString(rs.getString("event_id")),
            rs.getString("seat_Number"),
            TicketStatus.valueOf(rs.getString("status")),
            rs.getString("user_id") != null ? UUID.fromString(rs.getString("user_id")) : null,
            rs.getInt("version")
    );

    public List<Ticket> findByEventId(UUID eventId) {
        String sql = "SELECT * FROM ticket WHERE event_id = ?";
        return jdbcTemplate.query(sql, ticketRowMapper, eventId);
    }

    public Optional<Ticket> findById(UUID id) {
        String sql = "SELECT * FROM ticket WHERE id = ?";
        List<Ticket> results = jdbcTemplate.query(sql, ticketRowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public boolean updateStatus(UUID ticketId, TicketStatus ticketStatus, UUID userId, int currentVersion) {
        String sql = """
                UPDATE tickets
                SET status = ?, user_id = ?, version = version + 1
                WHERE id = ? and version = ?;
                """;

        // This returns the number of rows affected, if not any it means someone else modified the record
        int rowsAffedted = jdbcTemplate.update(
                sql, ticketStatus.name(), userId, ticketId, currentVersion
        );

        return rowsAffedted > 0;
    }

    public boolean lockTicket(UUID ticketId, UUID userId, int currentVersion) {
        String sql = """
                UPDATE tickets
                SET status = 'LOCKED', user_id = ?, version = version + 1, locked_at = NOW()
                WHERE id = ? and version = ? and status = 'AVAILABLE';
        """;
        return jdbcTemplate.update(sql, userId, currentVersion, ticketId) > 0;
    }

    // Initial helper to seed data
    public void save(Ticket ticket){
        String sql = "INSERT INTO tickets (id, event_id, seat_Number, user_id, version) VALUES (?, ?, ?, ?, ?);)";
        jdbcTemplate.update(sql, ticket.id(), ticket.eventId(), ticket.seatNumber(), ticket.status().name(),0);
    }
}
