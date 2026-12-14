-- ====================================================================
-- SeatSync – Smart Movie & Event Booking System
-- Database Schema & Sample Records
-- Database: seat_booking
-- Chitkara University - 3rd Sem B.E. Computer Science Project
-- ====================================================================

-- 1. Create the database if it doesn't exist
CREATE DATABASE IF NOT EXISTS seat_booking;
USE seat_booking;

-- Disable foreign key checks for clean drop if resetting tables
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS booking_seats;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS shows;
SET FOREIGN_KEY_CHECKS = 1;

-- 2. Table: shows
-- Stores details about movies and live events
CREATE TABLE shows (
    show_id INT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    show_type VARCHAR(50) NOT NULL,           -- 'Movie' or 'Live Event'
    date VARCHAR(20) NOT NULL,                -- YYYY-MM-DD
    time VARCHAR(20) NOT NULL,                -- HH:MM
    venue VARCHAR(100) NOT NULL,
    ticket_price DOUBLE NOT NULL,
    rows_count INT NOT NULL,
    cols_count INT NOT NULL,
    extra_info VARCHAR(150),                  -- Language/Genre or Performer/Category
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Table: customers
-- Stores registered customer details
CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. Table: bookings
-- Stores customer ticket booking transactions
CREATE TABLE bookings (
    booking_id VARCHAR(50) PRIMARY KEY,       -- e.g. 'BK-1001'
    show_id INT NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_phone VARCHAR(20) NOT NULL,
    total_amount DOUBLE NOT NULL,
    booking_date VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED', -- 'CONFIRMED' or 'CANCELLED'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_booking_show 
        FOREIGN KEY (show_id) REFERENCES shows(show_id) 
        ON DELETE CASCADE
);

-- 5. Table: booking_seats
-- Stores the specific seats reserved for each booking ID (1-to-many relationship)
CREATE TABLE booking_seats (
    id INT PRIMARY KEY AUTO_INCREMENT,
    booking_id VARCHAR(50) NOT NULL,
    seat_number VARCHAR(10) NOT NULL,         -- e.g. 'A1', 'B3'
    CONSTRAINT fk_seat_booking 
        FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) 
        ON DELETE CASCADE
);

-- ====================================================================
-- SAMPLE DATA INSERTION (For testing and viva demonstration)
-- ====================================================================

-- Insert sample shows
INSERT INTO shows (show_id, title, show_type, date, time, venue, ticket_price, rows_count, cols_count, extra_info) VALUES
(101, 'Interstellar', 'Movie', '2026-11-28', '19:00', 'Audi 1 (IMAX)', 280.00, 5, 6, 'English | Sci-Fi'),
(102, 'Pushpa 2: The Rule', 'Movie', '2026-11-28', '21:30', 'Audi 2 (Dolby)', 220.00, 5, 6, 'Hindi | Action'),
(201, 'Zakir Khan Live', 'Live Event', '2026-11-29', '20:00', 'Main Auditorium', 500.00, 6, 8, 'Stand-up Comedy | Zakir Khan');

-- Insert sample customers
INSERT INTO customers (customer_id, name, phone, email) VALUES
(1, 'Rahul Sharma', '9876543210', 'rahul@chitkara.edu.in'),
(2, 'Priya Singh', '9812345678', 'priya@chitkara.edu.in'),
(3, 'Amit Verma', '9988776655', 'amit@chitkara.edu.in');

-- Insert sample bookings
INSERT INTO bookings (booking_id, show_id, customer_name, customer_phone, total_amount, booking_date, status) VALUES
('BK-1001', 101, 'Rahul Sharma', '9876543210', 560.00, '2026-11-24 18:30:00', 'CONFIRMED'),
('BK-1002', 102, 'Priya Singh', '9812345678', 220.00, '2026-11-24 18:45:00', 'CONFIRMED'),
('BK-1003', 201, 'Amit Verma', '9988776655', 500.00, '2026-11-24 19:00:00', 'CANCELLED');

-- Insert booked seats for sample bookings
INSERT INTO booking_seats (booking_id, seat_number) VALUES
('BK-1001', 'A1'),
('BK-1001', 'A2'),
('BK-1002', 'B3'),
('BK-1003', 'C4');

-- ====================================================================
-- USEFUL QUERIES FOR VIVA & DEMONSTRATION
-- ====================================================================

-- 1. View all active bookings with show details (JOIN)
-- SELECT b.booking_id, s.title, s.venue, b.customer_name, b.total_amount, b.status
-- FROM bookings b
-- JOIN shows s ON b.show_id = s.show_id
-- WHERE b.status = 'CONFIRMED';

-- 2. Calculate total revenue per show (GROUP BY and AGGREGATION)
-- SELECT s.title, COUNT(b.booking_id) AS total_orders, SUM(b.total_amount) AS revenue
-- FROM shows s
-- LEFT JOIN bookings b ON s.show_id = b.show_id AND b.status = 'CONFIRMED'
-- GROUP BY s.show_id, s.title;

-- 3. Find all seats booked for a specific booking ID
-- SELECT seat_number FROM booking_seats WHERE booking_id = 'BK-1001';
