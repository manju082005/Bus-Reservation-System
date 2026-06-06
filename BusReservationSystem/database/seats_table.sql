USE bus_reservation_db;

-- Bus seats table — tracks individual seat status per bus
CREATE TABLE IF NOT EXISTS bus_seats (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    bus_id         INT NOT NULL,
    seat_number    VARCHAR(5) NOT NULL,
    status         ENUM('AVAILABLE','BOOKED') NOT NULL DEFAULT 'AVAILABLE',
    reservation_id INT NULL,
    UNIQUE KEY uq_bus_seat (bus_id, seat_number),
    FOREIGN KEY (bus_id) REFERENCES bus(bus_id) ON DELETE CASCADE
);

-- Index for fast lookup
CREATE INDEX IF NOT EXISTS idx_bus_seats_bus_id ON bus_seats(bus_id);
CREATE INDEX IF NOT EXISTS idx_bus_seats_status ON bus_seats(bus_id, status);
