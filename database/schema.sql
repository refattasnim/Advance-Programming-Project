-- ============================================================================
-- FILE : schema.sql
-- ROLE : Creates the 3 tables of the Travel Agency database and fills the hotels table
--        with 5 hotels for each of the 5 destinations (25 hotels in total).
-- TABLES:
--   hotels        - one row per hotel: its rooms (single / double / family) and its seats (bus / train / plane)
--   bookings      - one row per booking: customer details, trip details and the total price
--   booking_rooms - one row per room type of a booking (a booking can have several room types)
-- RELATIONS (foreign keys):
--   bookings.hotel_id       -> hotels.id
--   booking_rooms.booking_id -> bookings.booking_id  (ON DELETE CASCADE = deleting a booking also deletes its rooms)
-- ============================================================================
-- Use this file with a local MySQL / XAMPP database (it also creates the database).

-- Create the database (only needed on a local MySQL / XAMPP) and select it.
CREATE DATABASE IF NOT EXISTS travel_agency;
USE travel_agency;

-- Table 1: hotels. Every hotel row has its own seat numbers; the program adds the seats of all hotels
-- of a destination together. UNIQUE KEY = the same hotel cannot be inserted twice for a destination.
CREATE TABLE IF NOT EXISTS hotels (
  id INT AUTO_INCREMENT PRIMARY KEY,
  destination VARCHAR(50) NOT NULL,
  hotel VARCHAR(100) NOT NULL,
  single_rooms INT NOT NULL DEFAULT 0,
  double_rooms INT NOT NULL DEFAULT 0,
  family_rooms INT NOT NULL DEFAULT 0,
  bus_seats INT NOT NULL DEFAULT 0,
  train_seats INT NOT NULL DEFAULT 0,
  plane_seats INT NOT NULL DEFAULT 0,
  UNIQUE KEY uq_dest_hotel (destination, hotel)
);

-- Table 2: bookings. booking_id (for example BK12345) is the PRIMARY KEY = it is unique for every booking.
CREATE TABLE IF NOT EXISTS bookings (
  booking_id VARCHAR(20) PRIMARY KEY,
  booking_date DATE NOT NULL,
  name VARCHAR(100) NOT NULL,
  mobile VARCHAR(20) NOT NULL,
  email VARCHAR(100) NOT NULL,
  address VARCHAR(255) NOT NULL,
  destination VARCHAR(50) NOT NULL,
  -- ENUM = only these exact values are allowed in the column.
  vehicle ENUM('Bus','Train','Plane') NOT NULL,
  seats INT NOT NULL,
  hotel_id INT NOT NULL,
  -- total_price is saved in BDT (whole numbers). created_at is filled by MySQL automatically.
  total_price INT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  -- FOREIGN KEY = hotel_id must exist in the hotels table.
  FOREIGN KEY (hotel_id) REFERENCES hotels(id)
);

-- An index makes searching / sorting by created_at faster.
CREATE INDEX idx_created_at ON bookings(created_at);

-- Table 3: booking_rooms. PRIMARY KEY (booking_id, room_type) = one row per room type of each booking;
-- qty = how many rooms of that type.
CREATE TABLE IF NOT EXISTS booking_rooms (
  booking_id VARCHAR(20) NOT NULL,
  room_type ENUM('Single','Double','Family') NOT NULL,
  qty INT NOT NULL,
  PRIMARY KEY (booking_id, room_type),
  FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE
);

-- Sample data: 25 hotels. Each has 50 single rooms, 50 double rooms, 30 family rooms,
-- 50 bus seats, 50 train seats and 30 plane seats. INSERT IGNORE skips rows that already exist.
INSERT IGNORE INTO hotels (destination,hotel,single_rooms,double_rooms,family_rooms,bus_seats,train_seats,plane_seats) VALUES
('Cox Bazar','Sea Pearl Beach Resort & Spa',50,50,30,50,50,30),
('Cox Bazar','Sayeman Beach Resort',50,50,30,50,50,30),
('Cox Bazar','Long Beach Hotel',50,50,30,50,50,30),
('Cox Bazar','Best Western Heritage Hotel',50,50,30,50,50,30),
('Cox Bazar','Praasad Paradise Hotel & Resort',50,50,30,50,50,30),
('Sundarban','Sundarban Royal Eco Resort',50,50,30,50,50,30),
('Sundarban','Sundarban Jungle Mahal',50,50,30,50,50,30),
('Sundarban','Hotel Sonar Bangla Sundarban',50,50,30,50,50,30),
('Sundarban','Sunderban Tiger Camp',50,50,30,50,50,30),
('Sundarban','Sundarban Tiger Roar Resort',50,50,30,50,50,30),
('Saint Martin','Dwipantar Beach Resort',50,50,30,50,50,30),
('Saint Martin','The Beach Camp',50,50,30,50,50,30),
('Saint Martin','Neel Digante Resort',50,50,30,50,50,30),
('Saint Martin','Blue Marine Resort',50,50,30,50,50,30),
('Saint Martin','Coral View Resort',50,50,30,50,50,30),
('Sajek','Shoilo Kuthir Resort',50,50,30,50,50,30),
('Sajek','Toruchaya Eco Resort',50,50,30,50,50,30),
('Sajek','Meghbari Eco Cottage',50,50,30,50,50,30),
('Sajek','Sajek Valley Guest House',50,50,30,50,50,30),
('Sajek','Meghpunji Resort',50,50,30,50,50,30),
('Sylhet','Nazimgarh Tea Garden Resort',50,50,30,50,50,30),
('Sylhet','Nurjahan Grand Hotel',50,50,30,50,50,30),
('Sylhet','Grand Sultan Tea Resort',50,50,30,50,50,30),
('Sylhet','Rose View Hotel',50,50,30,50,50,30),
('Sylhet','Dreamland Resort',50,50,30,50,50,30);