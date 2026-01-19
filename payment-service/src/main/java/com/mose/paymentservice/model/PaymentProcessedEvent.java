package com.mose.paymentservice.model;

import java.util.UUID;

public record PaymentProcessedEvent(
        UUID orderId,
        UUID ticketId,
        String status
) {}
