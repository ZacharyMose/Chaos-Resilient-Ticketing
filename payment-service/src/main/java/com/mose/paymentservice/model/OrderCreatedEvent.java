package com.mose.paymentservice.model;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID orderId,
        UUID ticketId,
        UUID userId,
        BigDecimal amount
) {}
