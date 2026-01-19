package com.mose.inventoryservice.service;

import java.util.UUID;

public record PaymentProcessedEvent(
        UUID orderId,
        UUID ticketId,
        String status
) {
}
