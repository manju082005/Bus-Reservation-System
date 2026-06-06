USE bus_reservation_db;

-- Add reservation_id index for fast release queries
ALTER TABLE bus_seats ADD INDEX IF NOT EXISTS idx_reservation_id (reservation_id);

-- Clear any orphaned seat records so initSeats runs fresh
-- (only run this if you want to reset seat data)
-- DELETE FROM bus_seats;
