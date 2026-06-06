USE bus_reservation_db;

CREATE TABLE IF NOT EXISTS payments (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    booking_id      VARCHAR(20) NOT NULL UNIQUE,   -- RTR-XXXXXX
    reservation_id  INT NULL,
    user_id         INT NOT NULL,
    bus_id          INT NOT NULL,
    seat_numbers    VARCHAR(100),
    amount          DOUBLE NOT NULL,
    payment_method  VARCHAR(30),                   -- UPI / CARD / NETBANKING
    payment_status  ENUM('PENDING','SUCCESS','FAILED') DEFAULT 'PENDING',
    transaction_id  VARCHAR(50),
    payment_date    DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bus_id) REFERENCES bus(bus_id)
);

CREATE INDEX IF NOT EXISTS idx_payments_user ON payments(user_id);
CREATE INDEX IF NOT EXISTS idx_payments_status ON payments(payment_status);
