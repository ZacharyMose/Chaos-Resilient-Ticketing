CREATE TABLE payments(
    id UUID  PRIMARY KEY ,
    order_id UUID NOT NULL ,
    amount DECIMAL(10,2) NOT NULL ,
    status VARCHAR(20) NOT NULL ,
    transaction_ref VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)