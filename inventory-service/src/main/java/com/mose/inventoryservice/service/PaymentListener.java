package com.mose.inventoryservice.service;

import org.flywaydb.core.internal.jdbc.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;

public class PaymentListener {
    private final JdbcTemplate jdbcTemplate;

    public PaymentListener(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @KafkaListener(topics = "payment-processed", groupId = "payment-group")
    @Transactional
    public void handlePaymentResult(PaymentProcessedEvent event) throws SQLException {
        if ("SUCCESS".equals(event.status()))  {

            // Confirm the sale
            String sql = "UPDATE tickets SET status = 'SOLD' WHERE id = ? ";
            jdbcTemplate.update(sql, event.ticketId());
            System.out.println("Ticket sold:" + event.ticketId());

        } else {
            String sql = "UPDATE tickets SET status = 'AVAILABLE', user_id = NULL WHERE id = ? ";
            jdbcTemplate.update(sql, event.ticketId());
            System.out.println("Ticket RELEASED: " + event.ticketId());
        }
    }
}
