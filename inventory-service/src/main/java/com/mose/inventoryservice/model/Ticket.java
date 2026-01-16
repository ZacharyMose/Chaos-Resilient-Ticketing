package com.mose.inventoryservice.model;

import java.util.UUID;

public record Ticket(
        UUID id,
        UUID eventId,
        String seatNumber,
        TicketStatus status,
        UUID userId,
        int version
) {}
