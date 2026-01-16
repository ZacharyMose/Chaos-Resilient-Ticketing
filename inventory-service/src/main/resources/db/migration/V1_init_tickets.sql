CREATE TABLE tickets(
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL ,
    seat_number VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL ,
    user_id UUID,
    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    locked_at TIMESTAMP
);

CREATE UNIQUE INDEX idx_unique_seat ON tickets(event_id, seat_number);
CREATE INDEX idx_tickets_status_locked ON tickets(status) WHERE status = 'LOCKED';
