package com.mose.orderservice.service;

import com.mose.orderservice.model.Order;
import com.mose.orderservice.model.OrderCreatedEvent;
import com.mose.orderservice.repository.OrderRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> orderKafkaTemplate;

    public OrderService(OrderRepository orderRepository, KafkaTemplate<String, Object> orderKafkaTemplate) {
        this.orderRepository = orderRepository;
        this.orderKafkaTemplate = orderKafkaTemplate;
    }

    @Transactional
    public UUID createOrder(UUID userId, UUID ticketId){
        UUID orderId = UUID.randomUUID();

        // 1. Save to DB
        Order order = new Order(orderId, userId, ticketId, new BigDecimal("100.00"), "PENDING", Instant.now());
        orderRepository.save(order);

        // Publish the Event to kafka
        OrderCreatedEvent event = new OrderCreatedEvent(orderId,ticketId,userId, new BigDecimal("100.00"));
        orderKafkaTemplate.send("order-created",orderId.toString(), event);

        System.out.println("Order created & Event published" + orderId);
        return orderId;
    }



}
