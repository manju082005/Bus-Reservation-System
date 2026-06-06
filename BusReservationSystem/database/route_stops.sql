USE bus_reservation_db;

CREATE TABLE IF NOT EXISTS route_stops (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    bus_id              INT NOT NULL,
    stop_order          INT NOT NULL,
    stop_name           VARCHAR(100) NOT NULL,
    latitude            DOUBLE NOT NULL,
    longitude           DOUBLE NOT NULL,
    scheduled_time      VARCHAR(10) NOT NULL,
    distance_from_prev  INT DEFAULT 0,
    UNIQUE KEY uq_bus_stop (bus_id, stop_order)
);

SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM route_stops;
SET FOREIGN_KEY_CHECKS = 1;

-- Bus 1: Chennai → Coimbatore
INSERT INTO route_stops VALUES
(NULL,1,1,'Koyambedu Bus Stand',13.0694,80.1948,'06:00 AM',0),
(NULL,1,2,'Tambaram',12.9249,80.1000,'06:30 AM',25),
(NULL,1,3,'Chengalpattu',12.6921,79.9764,'07:10 AM',45),
(NULL,1,4,'Tindivanam',12.2340,79.6530,'08:00 AM',65),
(NULL,1,5,'Villupuram',11.9401,79.4861,'08:40 AM',40),
(NULL,1,6,'Salem',11.6643,78.1460,'10:30 AM',120),
(NULL,1,7,'Namakkal',11.2195,78.1673,'11:15 AM',50),
(NULL,1,8,'Erode',11.3410,77.7172,'12:00 PM',55),
(NULL,1,9,'Tiruppur',11.1085,77.3411,'12:45 PM',45),
(NULL,1,10,'Coimbatore',11.0168,76.9558,'01:30 PM',50);

-- Bus 2: Chennai → Madurai
INSERT INTO route_stops VALUES
(NULL,2,1,'Chennai CMBT',13.0694,80.1948,'09:00 PM',0),
(NULL,2,2,'Tambaram',12.9249,80.1000,'09:30 PM',25),
(NULL,2,3,'Chengalpattu',12.6921,79.9764,'10:10 PM',45),
(NULL,2,4,'Villupuram',11.9401,79.4861,'11:30 PM',90),
(NULL,2,5,'Trichy',10.7905,78.7047,'01:30 AM',120),
(NULL,2,6,'Dindigul',10.3624,77.9695,'02:30 AM',65),
(NULL,2,7,'Madurai',9.9252,78.1198,'03:30 AM',65);

-- Bus 3: Delhi → Agra
INSERT INTO route_stops VALUES
(NULL,3,1,'Delhi ISBT',28.6692,77.2289,'07:00 AM',0),
(NULL,3,2,'Faridabad',28.4089,77.3178,'07:45 AM',30),
(NULL,3,3,'Palwal',28.1487,77.3320,'08:30 AM',35),
(NULL,3,4,'Mathura',27.4924,77.6737,'09:30 AM',60),
(NULL,3,5,'Agra',27.1767,78.0081,'10:30 AM',55);

-- Bus 4: Mumbai → Pune
INSERT INTO route_stops VALUES
(NULL,4,1,'Mumbai Dadar',19.0178,72.8478,'08:00 AM',0),
(NULL,4,2,'Thane',19.2183,72.9781,'08:45 AM',20),
(NULL,4,3,'Khopoli',18.7878,73.3412,'09:45 AM',60),
(NULL,4,4,'Lonavala',18.7481,73.4072,'10:15 AM',25),
(NULL,4,5,'Khandala',18.7600,73.3800,'10:30 AM',10),
(NULL,4,6,'Pune Swargate',18.5018,73.8636,'11:30 AM',65);
