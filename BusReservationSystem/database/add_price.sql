USE bus_reservation_db;

-- Add price column to bus table if not exists
ALTER TABLE bus ADD COLUMN IF NOT EXISTS price DOUBLE DEFAULT 400.0;

-- Add seatsBooked, totalPrice, seatNumbers to reservation
ALTER TABLE reservation ADD COLUMN IF NOT EXISTS seats_booked INT DEFAULT 1;
ALTER TABLE reservation ADD COLUMN IF NOT EXISTS total_price DOUBLE;
ALTER TABLE reservation ADD COLUMN IF NOT EXISTS seat_numbers VARCHAR(100);

-- Update prices by bus type
UPDATE bus SET price = 850 WHERE bus_type = 'AC Sleeper';
UPDATE bus SET price = 550 WHERE bus_type = 'AC Seater';
UPDATE bus SET price = 300 WHERE bus_type = 'Non-AC Seater';
UPDATE bus SET price = 450 WHERE bus_type = 'Non-AC Sleeper';
UPDATE bus SET price = 400 WHERE price IS NULL OR price = 0;
