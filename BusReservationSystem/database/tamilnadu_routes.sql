USE bus_reservation_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE feedback;
TRUNCATE TABLE reservation;
TRUNCATE TABLE bus;
TRUNCATE TABLE route;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- ALL TAMIL NADU ROUTES (Every city to every city)
-- ============================================================
INSERT INTO route (route_from, route_to, distance) VALUES
-- FROM CHENNAI
('Chennai','Coimbatore',500),('Chennai','Madurai',460),('Chennai','Trichy',330),
('Chennai','Salem',340),('Chennai','Tirunelveli',630),('Chennai','Vellore',145),
('Chennai','Kanyakumari',700),('Chennai','Ooty',550),('Chennai','Thanjavur',350),
('Chennai','Pondicherry',160),('Chennai','Kumbakonam',290),('Chennai','Nagercoil',680),
('Chennai','Dindigul',430),('Chennai','Erode',400),('Chennai','Tiruppur',460),
('Chennai','Rameswaram',570),('Chennai','Cuddalore',180),('Chennai','Villupuram',160),
('Chennai','Dharmapuri',350),('Chennai','Krishnagiri',320),('Chennai','Hosur',40),
('Chennai','Kanchipuram',75),('Chennai','Chengalpattu',55),('Chennai','Tiruvannamalai',185),
('Chennai','Nagapattinam',320),('Chennai','Thoothukudi',630),('Chennai','Virudhunagar',530),
-- FROM COIMBATORE
('Coimbatore','Madurai',210),('Coimbatore','Ooty',90),('Coimbatore','Salem',160),
('Coimbatore','Trichy',220),('Coimbatore','Tirunelveli',320),('Coimbatore','Kanyakumari',410),
('Coimbatore','Erode',80),('Coimbatore','Tiruppur',50),('Coimbatore','Dindigul',150),
('Coimbatore','Thanjavur',280),('Coimbatore','Nagercoil',400),('Coimbatore','Kumbakonam',320),
('Coimbatore','Dharmapuri',220),('Coimbatore','Thoothukudi',420),('Coimbatore','Virudhunagar',280),
('Coimbatore','Nagapattinam',380),('Coimbatore','Rameswaram',380),
-- FROM MADURAI
('Madurai','Trichy',130),('Madurai','Tirunelveli',170),('Madurai','Kanyakumari',250),
('Madurai','Dindigul',65),('Madurai','Rameswaram',170),('Madurai','Nagercoil',230),
('Madurai','Thoothukudi',160),('Madurai','Virudhunagar',75),('Madurai','Salem',230),
('Madurai','Erode',250),('Madurai','Thanjavur',200),('Madurai','Kumbakonam',240),
('Madurai','Nagapattinam',280),('Madurai','Ooty',300),
-- FROM TRICHY
('Trichy','Thanjavur',60),('Trichy','Salem',150),('Trichy','Kumbakonam',90),
('Trichy','Tirunelveli',300),('Trichy','Madurai',130),('Trichy','Nagapattinam',160),
('Trichy','Dindigul',195),('Trichy','Erode',200),('Trichy','Ooty',290),
('Trichy','Thoothukudi',290),('Trichy','Nagercoil',360),
-- FROM SALEM
('Salem','Erode',60),('Salem','Dharmapuri',60),('Salem','Krishnagiri',90),
('Salem','Ooty',160),('Salem','Trichy',150),('Salem','Coimbatore',160),
('Salem','Tiruppur',120),('Salem','Hosur',150),
-- FROM TIRUNELVELI
('Tirunelveli','Kanyakumari',80),('Tirunelveli','Nagercoil',30),
('Tirunelveli','Thoothukudi',60),('Tirunelveli','Madurai',170),
('Tirunelveli','Virudhunagar',100),
-- FROM VELLORE
('Vellore','Tiruvannamalai',90),('Vellore','Krishnagiri',120),
('Vellore','Dharmapuri',150),('Vellore','Salem',160),
-- FROM PONDICHERRY
('Pondicherry','Cuddalore',30),('Pondicherry','Villupuram',40),
('Pondicherry','Trichy',170),('Pondicherry','Madurai',300),
-- FROM THANJAVUR
('Thanjavur','Kumbakonam',40),('Thanjavur','Nagapattinam',100),
('Thanjavur','Trichy',60),('Thanjavur','Madurai',200),
-- FROM ERODE
('Erode','Tiruppur',30),('Erode','Salem',60),('Erode','Coimbatore',80),
('Erode','Ooty',120),('Erode','Dharmapuri',130),
-- FROM OOTY
('Ooty','Coimbatore',90),('Ooty','Mysore',120),('Ooty','Bangalore',270),
-- FROM THOOTHUKUDI
('Thoothukudi','Tirunelveli',60),('Thoothukudi','Nagercoil',90),
('Thoothukudi','Madurai',160),('Thoothukudi','Rameswaram',200),
-- FROM NAGAPATTINAM
('Nagapattinam','Kumbakonam',60),('Nagapattinam','Thanjavur',100),
('Nagapattinam','Trichy',160),
-- FROM KANYAKUMARI
('Kanyakumari','Nagercoil',20),('Kanyakumari','Tirunelveli',80),
('Kanyakumari','Madurai',250),
-- FROM RAMESWARAM
('Rameswaram','Madurai',170),('Rameswaram','Trichy',300),
('Rameswaram','Thoothukudi',200);

-- ============================================================
-- ALL BUSES FOR EVERY ROUTE
-- ============================================================
INSERT INTO bus (bus_name, driver_name, bus_type, route_from, route_to, arrival_time, departure_time, seats, available_seats, route_route_id) VALUES
-- Chennai → Coimbatore (route 1)
('TNSTC Ultra Deluxe','Murugan R','AC Sleeper','Chennai','Coimbatore','05:30','22:00',40,40,1),
('KPN Travels','Selvam K','AC Seater','Chennai','Coimbatore','06:00','22:30',45,45,1),
('SRS Travels','Rajan P','Non-AC Seater','Chennai','Coimbatore','07:00','23:00',55,55,1),
('Parveen Travels','Anbu S','AC Sleeper','Chennai','Coimbatore','05:00','21:30',40,40,1),
('Orange Travels','Vijay M','AC Seater','Chennai','Coimbatore','08:00','00:30',45,45,1),
-- Chennai → Madurai (route 2)
('SETC Super Express','Kannan T','AC Sleeper','Chennai','Madurai','05:00','21:00',40,40,2),
('Kallada Travels','Suresh B','AC Seater','Chennai','Madurai','06:30','22:30',45,45,2),
('TNSTC Deluxe','Mani G','Non-AC Seater','Chennai','Madurai','07:00','23:00',55,55,2),
('Raj Travels','Balu N','AC Sleeper','Chennai','Madurai','04:30','20:30',36,36,2),
-- Chennai → Trichy (route 3)
('TNSTC Express','Senthil K','AC Seater','Chennai','Trichy','05:00','21:30',45,45,3),
('Cholan Roadways','Arjun V','Non-AC Seater','Chennai','Trichy','06:00','22:30',55,55,3),
('KPN AC Bus','Praveen S','AC Sleeper','Chennai','Trichy','04:00','20:30',40,40,3),
-- Chennai → Salem (route 4)
('TNSTC Salem Express','Dinesh R','AC Seater','Chennai','Salem','05:30','22:00',45,45,4),
('Sugam Travels','Karthik M','Non-AC Seater','Chennai','Salem','06:00','22:30',55,55,4),
('VRL Travels','Ramesh A','AC Sleeper','Chennai','Salem','04:30','21:00',40,40,4),
-- Chennai → Tirunelveli (route 5)
('SETC Night Express','Pandian S','AC Sleeper','Chennai','Tirunelveli','05:00','20:00',40,40,5),
('Nellai Travels','Murugesan P','AC Seater','Chennai','Tirunelveli','06:00','21:00',45,45,5),
('TNSTC Tirunelveli','Chellapandi R','Non-AC Seater','Chennai','Tirunelveli','07:00','22:00',55,55,5),
-- Chennai → Vellore (route 6)
('TNSTC Vellore Fast','Gopal K','Non-AC Seater','Chennai','Vellore','10:00','08:00',55,55,6),
('CMC Express','Siva R','AC Seater','Chennai','Vellore','11:00','09:00',45,45,6),
('Vellore Volvo','Rajan S','AC Sleeper','Chennai','Vellore','09:00','07:00',40,40,6),
-- Chennai → Kanyakumari (route 7)
('Cape Express','Sundaram V','AC Sleeper','Chennai','Kanyakumari','06:00','19:00',40,40,7),
('SETC Cape Travels','Manikandan S','Non-AC Seater','Chennai','Kanyakumari','07:00','20:00',55,55,7),
-- Chennai → Ooty (route 8)
('Nilgiris Express','Ravi K','AC Seater','Chennai','Ooty','06:00','21:00',45,45,8),
('TNSTC Ooty Special','Balamurugan T','Non-AC Seater','Chennai','Ooty','07:00','22:00',55,55,8),
-- Chennai → Thanjavur (route 9)
('Chola Express','Saravanan M','AC Seater','Chennai','Thanjavur','05:00','22:00',45,45,9),
('TNSTC Thanjavur','Natarajan P','Non-AC Seater','Chennai','Thanjavur','06:00','23:00',55,55,9),
-- Chennai → Pondicherry (route 10)
('Pondy Express','Annamalai R','AC Seater','Chennai','Pondicherry','10:00','08:00',45,45,10),
('TNSTC Pondy Fast','Chandran S','Non-AC Seater','Chennai','Pondicherry','11:00','09:00',55,55,10),
('Volvo Pondy','Elango K','AC Sleeper','Chennai','Pondicherry','09:30','07:30',40,40,10),
-- Chennai → Kumbakonam (route 11)
('Kumbakonam Express','Thirunavukkarasu','AC Seater','Chennai','Kumbakonam','05:30','22:30',45,45,11),
('TNSTC Kumbakonam','Venkatesan R','Non-AC Seater','Chennai','Kumbakonam','06:30','23:30',55,55,11),
-- Chennai → Nagercoil (route 12)
('Nagercoil Express','Jeyaraj P','AC Sleeper','Chennai','Nagercoil','05:30','19:30',40,40,12),
('SETC Nagercoil','Arockiaraj S','Non-AC Seater','Chennai','Nagercoil','06:30','20:30',55,55,12),
-- Chennai → Dindigul (route 13)
('Dindigul Express','Palaniswamy K','AC Seater','Chennai','Dindigul','05:00','22:00',45,45,13),
('TNSTC Dindigul','Subramanian V','Non-AC Seater','Chennai','Dindigul','06:00','23:00',55,55,13),
-- Chennai → Erode (route 14)
('Erode Express','Periyasamy R','AC Seater','Chennai','Erode','05:30','22:00',45,45,14),
('TNSTC Erode Fast','Krishnamurthy S','Non-AC Seater','Chennai','Erode','06:30','23:00',55,55,14),
-- Chennai → Tiruppur (route 15)
('Tiruppur Express','Soundararajan M','AC Seater','Chennai','Tiruppur','05:00','22:00',45,45,15),
('KPN Tiruppur','Loganathan P','AC Sleeper','Chennai','Tiruppur','04:30','21:30',40,40,15),
-- Chennai → Rameswaram (route 16)
('Rameswaram Express','Sekar R','AC Seater','Chennai','Rameswaram','06:00','20:00',45,45,16),
('SETC Rameswaram','Pandiyarajan S','Non-AC Seater','Chennai','Rameswaram','07:00','21:00',55,55,16),
-- Chennai → Cuddalore (route 17)
('Cuddalore Fast','Elumalai R','Non-AC Seater','Chennai','Cuddalore','10:00','08:00',55,55,17),
-- Chennai → Villupuram (route 18)
('Villupuram Express','Chelladurai S','Non-AC Seater','Chennai','Villupuram','10:00','08:00',55,55,18),
-- Chennai → Dharmapuri (route 19)
('Dharmapuri Express','Anbarasan K','Non-AC Seater','Chennai','Dharmapuri','06:00','22:00',55,55,19),
-- Chennai → Krishnagiri (route 20)
('Krishnagiri Fast','Murugesan T','Non-AC Seater','Chennai','Krishnagiri','06:00','22:00',55,55,20),
-- Chennai → Hosur (route 21)
('Hosur Express','Rajkumar S','Non-AC Seater','Chennai','Hosur','08:00','06:00',55,55,21),
('Hosur Volvo','Sathish K','AC Seater','Chennai','Hosur','09:00','07:00',45,45,21),
-- Chennai → Kanchipuram (route 22)
('Kanchi Express','Venkatesh R','Non-AC Seater','Chennai','Kanchipuram','09:00','07:30',55,55,22),
-- Chennai → Chengalpattu (route 23)
('Chengalpattu Local','Suresh M','Non-AC Seater','Chennai','Chengalpattu','09:00','08:00',55,55,23),
-- Chennai → Tiruvannamalai (route 24)
('Tiruvannamalai Exp','Balaji P','AC Seater','Chennai','Tiruvannamalai','06:00','22:00',45,45,24),
-- Chennai → Nagapattinam (route 25)
('Nagapattinam Express','Arumugam S','AC Seater','Chennai','Nagapattinam','05:00','21:00',45,45,25),
-- Chennai → Thoothukudi (route 26)
('Thoothukudi Express','Rajasekar P','AC Sleeper','Chennai','Thoothukudi','05:00','19:00',40,40,26),
('SETC Thoothukudi','Marimuthu K','Non-AC Seater','Chennai','Thoothukudi','06:00','20:00',55,55,26),
-- Chennai → Virudhunagar (route 27)
('Virudhunagar Express','Selvakumar R','AC Seater','Chennai','Virudhunagar','05:00','21:00',45,45,27),
-- Coimbatore → Madurai (route 28)
('CBE Madurai Express','Murugesan K','AC Seater','Coimbatore','Madurai','08:00','05:00',45,45,28),
('TNSTC CBE-MDU','Rajendran S','Non-AC Seater','Coimbatore','Madurai','09:00','06:00',55,55,28),
-- Coimbatore → Ooty (route 29)
('Nilgiris Hill Express','Ganesan R','AC Seater','Coimbatore','Ooty','10:00','08:00',40,40,29),
('TNSTC Ooty Local','Shanmugam P','Non-AC Seater','Coimbatore','Ooty','11:00','09:00',45,45,29),
-- Coimbatore → Salem (route 30)
('CBE Salem Express','Thangavel R','AC Seater','Coimbatore','Salem','10:00','08:00',45,45,30),
('Salem Fast Passenger','Durai K','Non-AC Seater','Coimbatore','Salem','09:00','07:00',55,55,30),
-- Coimbatore → Trichy (route 31)
('CBE Trichy Express','Palanivel S','AC Seater','Coimbatore','Trichy','08:00','05:00',45,45,31),
('TNSTC CBE-TRY','Muthusamy K','Non-AC Seater','Coimbatore','Trichy','09:00','06:00',55,55,31),
-- Coimbatore → Tirunelveli (route 32)
('CBE Nellai Express','Arumugam P','AC Sleeper','Coimbatore','Tirunelveli','05:00','22:00',40,40,32),
('TNSTC CBE-Nellai','Velmurugan S','Non-AC Seater','Coimbatore','Tirunelveli','06:00','23:00',55,55,32),
-- Coimbatore → Kanyakumari (route 33)
('CBE Cape Express','Velmurugan S','AC Sleeper','Coimbatore','Kanyakumari','06:00','22:00',40,40,33),
-- Coimbatore → Erode (route 34)
('CBE Erode Local','Sivakumar R','Non-AC Seater','Coimbatore','Erode','08:00','07:00',55,55,34),
-- Coimbatore → Tiruppur (route 35)
('CBE Tiruppur Local','Marimuthu K','Non-AC Seater','Coimbatore','Tiruppur','08:00','07:00',55,55,35),
-- Coimbatore → Dindigul (route 36)
('CBE Dindigul Express','Rajan P','AC Seater','Coimbatore','Dindigul','09:00','07:00',45,45,36),
-- Coimbatore → Thanjavur (route 37)
('CBE Thanjavur Express','Saravanan K','AC Seater','Coimbatore','Thanjavur','06:00','22:00',45,45,37),
-- Coimbatore → Nagercoil (route 38)
('CBE Nagercoil Express','Sundaram R','AC Sleeper','Coimbatore','Nagercoil','05:00','21:00',40,40,38),
-- Coimbatore → Thoothukudi (route 40)
('CBE Thoothukudi Exp','Anbu K','AC Seater','Coimbatore','Thoothukudi','06:00','22:00',45,45,40),
-- Coimbatore → Virudhunagar (route 41)
('CBE Virudhunagar Exp','Murugan P','Non-AC Seater','Coimbatore','Virudhunagar','07:00','23:00',55,55,41),
-- Coimbatore → Rameswaram (route 44)
('CBE Rameswaram Exp','Selvam T','AC Sleeper','Coimbatore','Rameswaram','05:00','21:00',40,40,44),
-- Madurai → Trichy (route 45)
('MDU Trichy Express','Sugumar P','AC Seater','Madurai','Trichy','10:00','08:00',45,45,45),
('TNSTC MDU-TRY','Ilayaraja K','Non-AC Seater','Madurai','Trichy','11:00','09:00',55,55,45),
-- Madurai → Tirunelveli (route 46)
('MDU Nellai Express','Tamilarasan S','AC Seater','Madurai','Tirunelveli','10:00','08:00',45,45,46),
-- Madurai → Kanyakumari (route 47)
('MDU Cape Express','Karunanidhi P','AC Sleeper','Madurai','Kanyakumari','06:00','22:00',40,40,47),
-- Madurai → Dindigul (route 48)
('MDU Dindigul Local','Anbarasan K','Non-AC Seater','Madurai','Dindigul','09:00','08:00',55,55,48),
-- Madurai → Rameswaram (route 49)
('Rameswaram Express','Sekar R','AC Seater','Madurai','Rameswaram','10:00','08:00',45,45,49),
('TNSTC Rameswaram','Pandiyarajan S','Non-AC Seater','Madurai','Rameswaram','11:00','09:00',55,55,49),
-- Madurai → Nagercoil (route 50)
('MDU Nagercoil Exp','Rajasekar S','AC Sleeper','Madurai','Nagercoil','05:00','21:00',40,40,50),
-- Madurai → Thoothukudi (route 51)
('MDU Thoothukudi Exp','Arockiaraj P','AC Seater','Madurai','Thoothukudi','09:00','07:00',45,45,51),
-- Madurai → Virudhunagar (route 52)
('MDU Virudhunagar Local','Selvam K','Non-AC Seater','Madurai','Virudhunagar','09:00','08:00',55,55,52),
-- Madurai → Salem (route 53)
('MDU Salem Express','Periyasamy R','AC Seater','Madurai','Salem','06:00','22:00',45,45,53),
-- Madurai → Thanjavur (route 55)
('MDU Thanjavur Express','Saravanan M','AC Seater','Madurai','Thanjavur','07:00','23:00',45,45,55),
-- Trichy → Thanjavur (route 62)
('TRY Thanjavur Express','Balakrishnan S','AC Seater','Trichy','Thanjavur','11:00','10:00',45,45,62),
('Trichy Thanjavur Local','Kumaresan P','Non-AC Seater','Trichy','Thanjavur','10:00','09:00',55,55,62),
-- Trichy → Salem (route 63)
('TRY Salem Express','Ramasamy K','AC Seater','Trichy','Salem','10:00','08:00',45,45,63),
-- Trichy → Kumbakonam (route 64)
('TRY Kumbakonam Local','Sathyamurthy P','Non-AC Seater','Trichy','Kumbakonam','10:00','09:00',55,55,64),
-- Trichy → Tirunelveli (route 65)
('TRY Nellai Express','Pandian K','AC Seater','Trichy','Tirunelveli','06:00','22:00',45,45,65),
-- Trichy → Nagapattinam (route 67)
('TRY Nagapattinam Exp','Murugesan S','Non-AC Seater','Trichy','Nagapattinam','09:00','07:00',55,55,67),
-- Trichy → Erode (route 69)
('TRY Erode Express','Krishnan P','AC Seater','Trichy','Erode','08:00','06:00',45,45,69),
-- Trichy → Thoothukudi (route 71)
('TRY Thoothukudi Exp','Annamalai K','AC Seater','Trichy','Thoothukudi','07:00','23:00',45,45,71),
-- Salem → Erode (route 73)
('Salem Erode Local','Durai R','Non-AC Seater','Salem','Erode','09:00','08:00',55,55,73),
-- Salem → Dharmapuri (route 74)
('Salem Dharmapuri Local','Thangavel S','Non-AC Seater','Salem','Dharmapuri','09:00','08:00',55,55,74),
-- Salem → Ooty (route 76)
('Salem Ooty Express','Ganesan K','AC Seater','Salem','Ooty','08:00','06:00',45,45,76),
-- Tirunelveli → Kanyakumari (route 80)
('Nellai Cape Express','Rajasekar S','Non-AC Seater','Tirunelveli','Kanyakumari','10:00','09:00',55,55,80),
-- Tirunelveli → Nagercoil (route 81)
('Nellai Nagercoil Local','Thamizharasan K','Non-AC Seater','Tirunelveli','Nagercoil','10:00','09:00',55,55,81),
-- Tirunelveli → Thoothukudi (route 82)
('Nellai Thoothukudi Exp','Arumugam R','Non-AC Seater','Tirunelveli','Thoothukudi','09:00','08:00',55,55,82),
-- Tirunelveli → Madurai (route 83)
('Nellai Madurai Express','Pandian S','AC Seater','Tirunelveli','Madurai','10:00','08:00',45,45,83),
-- Vellore → Tiruvannamalai (route 85)
('Vellore Tiruvannamalai','Gopal R','Non-AC Seater','Vellore','Tiruvannamalai','10:00','09:00',55,55,85),
-- Pondicherry → Cuddalore (route 89)
('Pondy Cuddalore Local','Elumalai R','Non-AC Seater','Pondicherry','Cuddalore','10:00','09:00',55,55,89),
-- Pondicherry → Villupuram (route 90)
('Pondy Villupuram Local','Chelladurai S','Non-AC Seater','Pondicherry','Villupuram','10:00','09:00',55,55,90),
-- Pondicherry → Trichy (route 91)
('Pondy Trichy Express','Annamalai P','AC Seater','Pondicherry','Trichy','06:00','22:00',45,45,91),
-- Thanjavur → Kumbakonam (route 93)
('Thanjavur Kumbakonam','Natarajan K','Non-AC Seater','Thanjavur','Kumbakonam','09:00','08:00',55,55,93),
-- Thanjavur → Nagapattinam (route 94)
('Thanjavur Nagapattinam','Saravanan P','Non-AC Seater','Thanjavur','Nagapattinam','09:00','08:00',55,55,94),
-- Erode → Tiruppur (route 97)
('Erode Tiruppur Local','Sivakumar K','Non-AC Seater','Erode','Tiruppur','09:00','08:00',55,55,97),
-- Thoothukudi → Tirunelveli (route 101)
('Thoothukudi Nellai Exp','Rajkumar P','Non-AC Seater','Thoothukudi','Tirunelveli','09:00','08:00',55,55,101),
-- Thoothukudi → Nagercoil (route 102)
('Thoothukudi Nagercoil','Murugan K','Non-AC Seater','Thoothukudi','Nagercoil','10:00','09:00',55,55,102),
-- Kanyakumari → Nagercoil (route 107)
('Kanyakumari Nagercoil','Sundaram K','Non-AC Seater','Kanyakumari','Nagercoil','09:00','08:30',55,55,107),
-- Kanyakumari → Tirunelveli (route 108)
('Kanyakumari Nellai Exp','Velmurugan R','Non-AC Seater','Kanyakumari','Tirunelveli','10:00','09:00',55,55,108),
-- Rameswaram → Madurai (route 110)
('Rameswaram Madurai Exp','Sekar P','AC Seater','Rameswaram','Madurai','10:00','08:00',45,45,110),
-- Nagapattinam → Kumbakonam (route 113)
('Nagapattinam Kumbakonam','Arumugam K','Non-AC Seater','Nagapattinam','Kumbakonam','09:00','08:00',55,55,113);
