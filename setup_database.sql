-- ============================================================
--  Parking System Database Setup
--  Run this in MySQL Workbench Query tab, then click ⚡ Execute
-- ============================================================

-- 1. Create the database
CREATE DATABASE IF NOT EXISTS parking_system;
USE parking_system;

-- 2. Parking slots table
CREATE TABLE IF NOT EXISTS parking_slots (
    slot_id       INT PRIMARY KEY,
    is_available  BOOLEAN NOT NULL DEFAULT TRUE,
    car_number    VARCHAR(64),
    car_color     VARCHAR(64)
);

-- 3. Insert 10 default empty slots
INSERT IGNORE INTO parking_slots (slot_id, is_available) VALUES
(1, TRUE),(2, TRUE),(3, TRUE),(4, TRUE),(5, TRUE),
(6, TRUE),(7, TRUE),(8, TRUE),(9, TRUE),(10, TRUE);

-- 4. Car queue table
CREATE TABLE IF NOT EXISTS cars_queue (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    car_number  VARCHAR(64) NOT NULL,
    car_color   VARCHAR(64) NOT NULL,
    position    INT NOT NULL
);

-- 5. History / billing log table
CREATE TABLE IF NOT EXISTS car_history (
    log_id        INT AUTO_INCREMENT PRIMARY KEY,
    car_number    VARCHAR(64),
    car_color     VARCHAR(64),
    parked_in_slot INT,
    entry_time    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    exit_time     TIMESTAMP NULL
);

-- ✅ Done! You should see parking_system in your Schemas panel now.
SELECT 'Database setup complete!' AS Status;
