-- ============================================================
-- ReadyToRide Bus Reservation System - MySQL Schema & Sample Data
-- ============================================================

CREATE DATABASE IF NOT EXISTS bus_reservation_db;
USE bus_reservation_db;

-- Users table
CREATE TABLE IF NOT EXISTS user (
    user_login_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100),
    email         VARCHAR(150) NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    contact       VARCHAR(15)  NOT NULL,
    reservation_reservation_id INT NULL
);

-- Route table
CREATE TABLE IF NOT EXISTS route (
    route_id   INT AUTO_INCREMENT PRIMARY KEY,
    route_from VARCHAR(100) NOT NULL,
    route_to   VARCHAR(100) NOT NULL,
    distance   INT
);

-- Bus table
CREATE TABLE IF NOT EXISTS bus (
    bus_id          INT AUTO_INCREMENT PRIMARY KEY,
    bus_name        VARCHAR(150) NOT NULL,
    driver_name     VARCHAR(100),
    bus_type        VARCHAR(50),
    route_from      VARCHAR(100),
    route_to        VARCHAR(100),
    arrival_time    VARCHAR(20),
    departure_time  VARCHAR(20),
    seats           INT,
    available_seats INT,
    route_route_id  INT,
    FOREIGN KEY (route_route_id) REFERENCES route(route_id)
);

-- Reservation table
CREATE TABLE IF NOT EXISTS reservation (
    reservation_id     INT AUTO_INCREMENT PRIMARY KEY,
    reservation_status VARCHAR(50),
    reservation_type   VARCHAR(50),
    reservation_date   DATE,
    reservation_time   VARCHAR(30),
    source             VARCHAR(100),
    destination        VARCHAR(100),
    bus_bus_id         INT,
    FOREIGN KEY (bus_bus_id) REFERENCES bus(bus_id)
);

-- Session table
CREATE TABLE IF NOT EXISTS cu_session (
    user_id        INT PRIMARY KEY,
    name           VARCHAR(200),
    uuid           VARCHAR(20) UNIQUE,
    local_date_time DATETIME
);

-- Feedback table
CREATE TABLE IF NOT EXISTS feedback (
    feedback_id    INT AUTO_INCREMENT PRIMARY KEY,
    driver_rating  DOUBLE,
    service_rating DOUBLE,
    overall_rating DOUBLE,
    comments       TEXT,
    feedback_date  DATE,
    user_user_login_id INT,
    bus_bus_id     INT,
    FOREIGN KEY (user_user_login_id) REFERENCES user(user_login_id),
    FOREIGN KEY (bus_bus_id) REFERENCES bus(bus_id)
);

-- ============================================================
-- Clear existing data
-- ============================================================
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE feedback;
TRUNCATE TABLE reservation;
TRUNCATE TABLE bus;
TRUNCATE TABLE route;
TRUNCATE TABLE user;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- ROUTES — Tamil Nadu + Pan India
-- ============================================================
INSERT INTO route (route_from, route_to, distance) VALUES
-- Tamil Nadu Internal Routes
('Chennai',     'Coimbatore',    500),
('Chennai',     'Madurai',       460),
('Chennai',     'Trichy',        330),
('Chennai',     'Salem',         340),
('Chennai',     'Tirunelveli',   630),
('Chennai',     'Vellore',       145),
('Chennai',     'Kanyakumari',   700),
('Chennai',     'Ooty',          550),
('Chennai',     'Thanjavur',     350),
('Chennai',     'Pondicherry',    160),
('Chennai',     'Kumbakonam',    290),
('Chennai',     'Nagercoil',     680),
('Chennai',     'Dindigul',      430),
('Chennai',     'Erode',         400),
('Chennai',     'Tiruppur',      460),
('Coimbatore',  'Madurai',       210),
('Coimbatore',  'Ooty',           90),
('Coimbatore',  'Salem',         160),
('Coimbatore',  'Trichy',        220),
('Coimbatore',  'Tirunelveli',   320),
('Coimbatore',  'Kanyakumari',   410),
('Coimbatore',  'Erode',          80),
('Coimbatore',  'Tiruppur',       50),
('Madurai',     'Trichy',        130),
('Madurai',     'Tirunelveli',   170),
('Madurai',     'Kanyakumari',   250),
('Madurai',     'Dindigul',       65),
('Madurai',     'Rameswaram',    170),
('Trichy',      'Thanjavur',      60),
('Trichy',      'Salem',         150),
('Trichy',      'Kumbakonam',     90),
('Salem',       'Erode',          60),
('Salem',       'Dharmapuri',     60),
('Tirunelveli', 'Kanyakumari',    80),
('Tirunelveli', 'Nagercoil',      30),
('Pondicherry', 'Cuddalore',      30),
('Pondicherry', 'Villupuram',     40),
-- Pan India Routes
('Mumbai',      'Pune',          150),
('Delhi',       'Agra',          200),
('Bangalore',   'Chennai',       350),
('Hyderabad',   'Vijayawada',    275),
('Mumbai',      'Goa',           600),
('Delhi',       'Jaipur',        280),
('Bangalore',   'Mysore',        150),
('Hyderabad',   'Chennai',       630);

-- ============================================================
-- BUSES — Tamil Nadu Routes
-- ============================================================
INSERT INTO bus (bus_name, driver_name, bus_type, route_from, route_to, arrival_time, departure_time, seats, available_seats, route_route_id) VALUES

-- Chennai → Coimbatore
('TNSTC Ultra Deluxe',    'Murugan R',      'AC Sleeper',    'Chennai', 'Coimbatore', '05:30', '22:00', 40, 40, 1),
('KPN Travels',           'Selvam K',       'AC Seater',     'Chennai', 'Coimbatore', '06:00', '22:30', 45, 45, 1),
('SRS Travels',           'Rajan P',        'Non-AC Seater', 'Chennai', 'Coimbatore', '07:00', '23:00', 55, 55, 1),
('Parveen Travels',       'Anbu S',         'AC Sleeper',    'Chennai', 'Coimbatore', '05:00', '21:30', 40, 40, 1),
('Orange Travels',        'Vijay M',        'AC Seater',     'Chennai', 'Coimbatore', '08:00', '00:30', 45, 45, 1),

-- Chennai → Madurai
('SETC Super Express',    'Kannan T',       'AC Sleeper',    'Chennai', 'Madurai',    '05:00', '21:00', 40, 40, 2),
('Kallada Travels',       'Suresh B',       'AC Seater',     'Chennai', 'Madurai',    '06:30', '22:30', 45, 45, 2),
('TNSTC Deluxe',          'Mani G',         'Non-AC Seater', 'Chennai', 'Madurai',    '07:00', '23:00', 55, 55, 2),
('Raj Travels',           'Balu N',         'AC Sleeper',    'Chennai', 'Madurai',    '04:30', '20:30', 36, 36, 2),

-- Chennai → Trichy
('TNSTC Express',         'Senthil K',      'AC Seater',     'Chennai', 'Trichy',     '05:00', '21:30', 45, 45, 3),
('Cholan Roadways',       'Arjun V',        'Non-AC Seater', 'Chennai', 'Trichy',     '06:00', '22:30', 55, 55, 3),
('KPN AC Bus',            'Praveen S',      'AC Sleeper',    'Chennai', 'Trichy',     '04:00', '20:30', 40, 40, 3),

-- Chennai → Salem
('TNSTC Salem Express',   'Dinesh R',       'AC Seater',     'Chennai', 'Salem',      '05:30', '22:00', 45, 45, 4),
('Sugam Travels',         'Karthik M',      'Non-AC Seater', 'Chennai', 'Salem',      '06:00', '22:30', 55, 55, 4),
('VRL Travels',           'Ramesh A',       'AC Sleeper',    'Chennai', 'Salem',      '04:30', '21:00', 40, 40, 4),

-- Chennai → Tirunelveli
('SETC Night Express',    'Pandian S',      'AC Sleeper',    'Chennai', 'Tirunelveli','05:00', '20:00', 40, 40, 5),
('Nellai Travels',        'Murugesan P',    'AC Seater',     'Chennai', 'Tirunelveli','06:00', '21:00', 45, 45, 5),
('TNSTC Tirunelveli',     'Chellapandi R',  'Non-AC Seater', 'Chennai', 'Tirunelveli','07:00', '22:00', 55, 55, 5),

-- Chennai → Vellore
('TNSTC Vellore Fast',    'Gopal K',        'Non-AC Seater', 'Chennai', 'Vellore',    '10:00', '08:00', 55, 55, 6),
('CMC Express',           'Siva R',         'AC Seater',     'Chennai', 'Vellore',    '11:00', '09:00', 45, 45, 6),

-- Chennai → Kanyakumari
('Cape Express',          'Sundaram V',     'AC Sleeper',    'Chennai', 'Kanyakumari','06:00', '19:00', 40, 40, 7),
('SETC Cape Travels',     'Manikandan S',   'Non-AC Seater', 'Chennai', 'Kanyakumari','07:00', '20:00', 55, 55, 7),

-- Chennai → Ooty
('Nilgiris Express',      'Ravi K',         'AC Seater',     'Chennai', 'Ooty',       '06:00', '21:00', 45, 45, 8),
('TNSTC Ooty Special',    'Balamurugan T',  'Non-AC Seater', 'Chennai', 'Ooty',       '07:00', '22:00', 55, 55, 8),

-- Chennai → Thanjavur
('Chola Express',         'Saravanan M',    'AC Seater',     'Chennai', 'Thanjavur',  '05:00', '22:00', 45, 45, 9),
('TNSTC Thanjavur',       'Natarajan P',    'Non-AC Seater', 'Chennai', 'Thanjavur',  '06:00', '23:00', 55, 55, 9),

-- Chennai → Pondicherry
('Pondy Express',         'Annamalai R',    'AC Seater',     'Chennai', 'Pondicherry','10:00', '08:00', 45, 45, 10),
('TNSTC Pondy Fast',      'Chandran S',     'Non-AC Seater', 'Chennai', 'Pondicherry','11:00', '09:00', 55, 55, 10),
('Volvo Pondy',           'Elango K',       'AC Sleeper',    'Chennai', 'Pondicherry','09:30', '07:30', 40, 40, 10),

-- Chennai → Kumbakonam
('Kumbakonam Express',    'Thirunavukkarasu','AC Seater',    'Chennai', 'Kumbakonam', '05:30', '22:30', 45, 45, 11),
('TNSTC Kumbakonam',      'Venkatesan R',   'Non-AC Seater', 'Chennai', 'Kumbakonam', '06:30', '23:30', 55, 55, 11),

-- Chennai → Nagercoil
('Nagercoil Express',     'Jeyaraj P',      'AC Sleeper',    'Chennai', 'Nagercoil',  '05:30', '19:30', 40, 40, 12),
('SETC Nagercoil',        'Arockiaraj S',   'Non-AC Seater', 'Chennai', 'Nagercoil',  '06:30', '20:30', 55, 55, 12),

-- Chennai → Dindigul
('Dindigul Express',      'Palaniswamy K',  'AC Seater',     'Chennai', 'Dindigul',   '05:00', '22:00', 45, 45, 13),
('TNSTC Dindigul',        'Subramanian V',  'Non-AC Seater', 'Chennai', 'Dindigul',   '06:00', '23:00', 55, 55, 13),

-- Chennai → Erode
('Erode Express',         'Periyasamy R',   'AC Seater',     'Chennai', 'Erode',      '05:30', '22:00', 45, 45, 14),
('TNSTC Erode Fast',      'Krishnamurthy S','Non-AC Seater', 'Chennai', 'Erode',      '06:30', '23:00', 55, 55, 14),

-- Chennai → Tiruppur
('Tiruppur Express',      'Soundararajan M','AC Seater',     'Chennai', 'Tiruppur',   '05:00', '22:00', 45, 45, 15),
('KPN Tiruppur',          'Loganathan P',   'AC Sleeper',    'Chennai', 'Tiruppur',   '04:30', '21:30', 40, 40, 15),

-- Coimbatore → Madurai
('Coimbatore Madurai Exp','Murugesan K',    'AC Seater',     'Coimbatore','Madurai',  '08:00', '05:00', 45, 45, 16),
('TNSTC CBE-MDU',         'Rajendran S',    'Non-AC Seater', 'Coimbatore','Madurai',  '09:00', '06:00', 55, 55, 16),

-- Coimbatore → Ooty
('Nilgiris Hill Express', 'Ganesan R',      'AC Seater',     'Coimbatore','Ooty',     '10:00', '08:00', 40, 40, 17),
('TNSTC Ooty Local',      'Shanmugam P',    'Non-AC Seater', 'Coimbatore','Ooty',     '11:00', '09:00', 45, 45, 17),

-- Coimbatore → Salem
('Salem Fast Passenger',  'Durai K',        'Non-AC Seater', 'Coimbatore','Salem',    '09:00', '07:00', 55, 55, 18),
('CBE Salem Express',     'Thangavel R',    'AC Seater',     'Coimbatore','Salem',    '10:00', '08:00', 45, 45, 18),

-- Coimbatore → Trichy
('CBE Trichy Express',    'Palanivel S',    'AC Seater',     'Coimbatore','Trichy',   '08:00', '05:00', 45, 45, 19),
('TNSTC CBE-TRY',         'Muthusamy K',    'Non-AC Seater', 'Coimbatore','Trichy',   '09:00', '06:00', 55, 55, 19),

-- Coimbatore → Tirunelveli
('CBE Nellai Express',    'Arumugam P',     'AC Sleeper',    'Coimbatore','Tirunelveli','05:00','22:00', 40, 40, 20),

-- Coimbatore → Kanyakumari
('CBE Cape Express',      'Velmurugan S',   'AC Sleeper',    'Coimbatore','Kanyakumari','06:00','22:00', 40, 40, 21),

-- Coimbatore → Erode
('CBE Erode Local',       'Sivakumar R',    'Non-AC Seater', 'Coimbatore','Erode',    '08:00', '07:00', 55, 55, 22),

-- Coimbatore → Tiruppur
('CBE Tiruppur Local',    'Marimuthu K',    'Non-AC Seater', 'Coimbatore','Tiruppur', '08:00', '07:00', 55, 55, 23),

-- Madurai → Trichy
('Madurai Trichy Express','Sugumar P',      'AC Seater',     'Madurai',  'Trichy',    '10:00', '08:00', 45, 45, 24),
('TNSTC MDU-TRY',         'Ilayaraja K',    'Non-AC Seater', 'Madurai',  'Trichy',    '11:00', '09:00', 55, 55, 24),

-- Madurai → Tirunelveli
('MDU Nellai Express',    'Tamilarasan S',  'AC Seater',     'Madurai',  'Tirunelveli','10:00','08:00', 45, 45, 25),

-- Madurai → Kanyakumari
('MDU Cape Express',      'Karunanidhi P',  'AC Sleeper',    'Madurai',  'Kanyakumari','06:00','22:00', 40, 40, 26),

-- Madurai → Dindigul
('MDU Dindigul Local',    'Anbarasan K',    'Non-AC Seater', 'Madurai',  'Dindigul',  '09:00', '08:00', 55, 55, 27),

-- Madurai → Rameswaram
('Rameswaram Express',    'Sekar R',        'AC Seater',     'Madurai',  'Rameswaram','10:00', '08:00', 45, 45, 28),
('TNSTC Rameswaram',      'Pandiyarajan S', 'Non-AC Seater', 'Madurai',  'Rameswaram','11:00', '09:00', 55, 55, 28),

-- Trichy → Thanjavur
('Trichy Thanjavur Local','Kumaresan P',    'Non-AC Seater', 'Trichy',   'Thanjavur', '10:00', '09:00', 55, 55, 29),
('TRY Thanjavur Express', 'Balakrishnan S', 'AC Seater',     'Trichy',   'Thanjavur', '11:00', '10:00', 45, 45, 29),

-- Trichy → Salem
('TRY Salem Express',     'Ramasamy K',     'AC Seater',     'Trichy',   'Salem',     '10:00', '08:00', 45, 45, 30),

-- Trichy → Kumbakonam
('TRY Kumbakonam Local',  'Sathyamurthy P', 'Non-AC Seater', 'Trichy',   'Kumbakonam','10:00', '09:00', 55, 55, 31),

-- Tirunelveli → Kanyakumari
('Nellai Cape Express',   'Rajasekar S',    'Non-AC Seater', 'Tirunelveli','Kanyakumari','10:00','09:00',55,55,33),

-- Tirunelveli → Nagercoil
('Nellai Nagercoil Local','Thamizharasan K','Non-AC Seater', 'Tirunelveli','Nagercoil','10:00', '09:00', 55, 55, 34),

-- Pondicherry → Cuddalore
('Pondy Cuddalore Local', 'Elumalai R',     'Non-AC Seater', 'Pondicherry','Cuddalore','10:00', '09:00', 55, 55, 35),

-- Pondicherry → Villupuram
('Pondy Villupuram Local','Chelladurai S',  'Non-AC Seater', 'Pondicherry','Villupuram','10:00', '09:00', 55, 55, 36),

-- Pan India Buses
('Shivneri Express',      'Ramesh Kumar',   'AC Sleeper',    'Mumbai',    'Pune',       '08:30', '06:00', 40, 40, 37),
('Volvo Deluxe',          'Suresh Patil',   'Non-AC Seater', 'Mumbai',    'Pune',       '10:00', '07:30', 50, 50, 37),
('Rajdhani Travels',      'Anil Sharma',    'AC Seater',     'Delhi',     'Agra',       '11:00', '08:00', 45, 45, 38),
('KPN Bangalore Chennai', 'Murugan S',      'AC Sleeper',    'Bangalore', 'Chennai',    '06:00', '22:00', 40, 40, 39),
('Orange Travels HYD',    'Prasad Rao',     'AC Seater',     'Hyderabad', 'Vijayawada', '10:30', '07:00', 45, 45, 40),
('Paulo Travels',         'Santosh Naik',   'AC Sleeper',    'Mumbai',    'Goa',        '07:00', '22:00', 36, 36, 41),
('RSRTC Deluxe',          'Mahesh Gupta',   'Non-AC Seater', 'Delhi',     'Jaipur',     '12:00', '08:00', 55, 55, 42),
('Bangalore Mysore Exp',  'Ravi Kumar',     'AC Seater',     'Bangalore', 'Mysore',     '10:00', '08:00', 45, 45, 43),
('HYD Chennai Express',   'Naresh Babu',    'AC Sleeper',    'Hyderabad', 'Chennai',    '06:00', '20:00', 40, 40, 44);

-- ============================================================
-- Sample Users
-- ============================================================
INSERT INTO user (first_name, last_name, email, password, contact) VALUES
('John',   'Doe',     'john@example.com',  'pass123', '9876543210'),
('Jane',   'Smith',   'jane@example.com',  'pass456', '9123456789'),
('Ravi',   'Kumar',   'ravi@example.com',  'pass789', '9988776655'),
('Priya',  'Sharma',  'priya@example.com', 'pass321', '9876501234');

