package com.mose.orderservice.repository;

import com.mose.orderservice.model.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {
    private final JdbcTemplate jdbcTemplate;
    public OrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(Order order){
        String sql = "INSERT INTO orders(id,user_id,ticket_id, amount, status, created_at values(?,?,?,?,?,?)";
        jdbcTemplate.update(sql,order.id(),order.userId(),order.ticketId(),order.amount(),order.status(),order.createdAt());
    }
}
