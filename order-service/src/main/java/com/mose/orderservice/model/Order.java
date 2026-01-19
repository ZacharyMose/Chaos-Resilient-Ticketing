package com.mose.orderservice.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Order(
        UUID id,
        UUID userId,
        UUID ticketId,
        BigDecimal amount,
        String status,
        Instant createdAt

) {}
