package com.mose.paymentservice.service;

import com.mose.paymentservice.model.OrderCreatedEvent;
import com.mose.paymentservice.model.PaymentProcessedEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;
import java.util.UUID;

@Service
public class PaymentListener {
    private final JdbcTemplate jdbcTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentListener(JdbcTemplate jdbcTemplate, KafkaTemplate<String, Object> kafkaTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.kafkaTemplate = kafkaTemplate;
    }

    private final Random random = new Random();

    @KafkaListener(topics = "order-created", groupId = "payment-group")
    @Transactional
    public void processPayment(OrderCreatedEvent orderCreatedEvent) {
        System.out.println("Received Order" + orderCreatedEvent.orderId());
        // 1. Simulate latency
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
        }

        // 2. Simulate success/ Failure(80% success rate)
        boolean isSuccess = random.nextInt(100) < 80;
        String status = isSuccess ? "SUCCESS" : "FAILURE";

        // 3. Save to Local DB
        String sql = "INSERT INTO payments (id, order_id, amount, status, transaction_ref) VALUES(?,?,?,?,?)";
        jdbcTemplate.update(sql,
                UUID.randomUUID(),
                orderCreatedEvent.orderId(),
                orderCreatedEvent.amount(),
                status,
                UUID.randomUUID().toString()
        );

        // 4. Respond to Kafka
        PaymentProcessedEvent response = new PaymentProcessedEvent(orderCreatedEvent.orderId(), orderCreatedEvent.ticketId(), status);
        // Topic:payment-processed
        kafkaTemplate.send("payment-processed", orderCreatedEvent.orderId().toString(), response);
        System.out.println("Payment processed:" + status + "for order" + orderCreatedEvent.orderId());

    }
}
