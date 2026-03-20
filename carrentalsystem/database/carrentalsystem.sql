CREATE DATABASE IF NOT EXISTS carrentalsystem;
USE carrentalsystem;

DROP TABLE IF EXISTS system_settings;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS reservations;
DROP TABLE IF EXISTS vehicles;
DROP TABLE IF EXISTS pricing_plans;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS staff;
DROP TABLE IF EXISTS admins;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'STAFF', 'CUSTOMER') NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE admins (
    admin_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL UNIQUE,
    access_level VARCHAR(50) NOT NULL DEFAULT 'SUPER_ADMIN',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE staff (
    staff_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL UNIQUE,
    position VARCHAR(80) NOT NULL,
    hire_date DATE NOT NULL,
    notes TEXT,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL UNIQUE,
    address VARCHAR(255) NOT NULL,
    license_number VARCHAR(60) NULL UNIQUE,
    date_of_birth DATE NULL,
    loyalty_points INT NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE pricing_plans (
    pricing_plan_id INT PRIMARY KEY AUTO_INCREMENT,
    plan_name VARCHAR(120) NOT NULL UNIQUE,
    daily_rate DECIMAL(10, 2) NOT NULL,
    weekly_discount DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    monthly_discount DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    security_deposit DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    late_fee_per_day DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    description VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE vehicles (
    vehicle_id INT PRIMARY KEY AUTO_INCREMENT,
    pricing_plan_id INT NOT NULL,
    registration_number VARCHAR(30) NOT NULL UNIQUE,
    brand VARCHAR(80) NOT NULL,
    model VARCHAR(80) NOT NULL,
    category VARCHAR(80) NOT NULL,
    model_year INT NOT NULL,
    transmission VARCHAR(40) NOT NULL,
    fuel_type VARCHAR(40) NOT NULL,
    seating_capacity INT NOT NULL,
    mileage INT NOT NULL DEFAULT 0,
    color VARCHAR(40) NOT NULL,
    availability_status ENUM('AVAILABLE', 'RESERVED', 'RENTED', 'MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
    condition_status VARCHAR(120) NOT NULL DEFAULT 'Ready for rental',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (pricing_plan_id) REFERENCES pricing_plans(pricing_plan_id)
);

CREATE TABLE reservations (
    reservation_id INT PRIMARY KEY AUTO_INCREMENT,
    reservation_code VARCHAR(30) NOT NULL UNIQUE,
    customer_id INT NOT NULL,
    vehicle_id INT NOT NULL,
    pricing_plan_id INT NOT NULL,
    pickup_date DATE NOT NULL,
    return_date DATE NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'CANCELLED', 'CHECKED_OUT', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
    documents_verified BOOLEAN NOT NULL DEFAULT FALSE,
    reservation_notes TEXT,
    vehicle_condition_out VARCHAR(255),
    vehicle_condition_in VARCHAR(255),
    checkout_notes TEXT,
    checkin_notes TEXT,
    checked_out_by INT NULL,
    checked_in_by INT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id),
    FOREIGN KEY (pricing_plan_id) REFERENCES pricing_plans(pricing_plan_id),
    FOREIGN KEY (checked_out_by) REFERENCES staff(staff_id) ON DELETE SET NULL,
    FOREIGN KEY (checked_in_by) REFERENCES staff(staff_id) ON DELETE SET NULL
);

CREATE TABLE payments (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    reservation_id INT NOT NULL UNIQUE,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(40) NOT NULL DEFAULT 'UNPAID',
    transaction_reference VARCHAR(120),
    payment_date DATETIME NULL,
    status ENUM('PENDING', 'COMPLETED', 'FAILED') NOT NULL DEFAULT 'PENDING',
    verified_by INT NULL,
    remarks VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id) ON DELETE CASCADE,
    FOREIGN KEY (verified_by) REFERENCES admins(admin_id) ON DELETE SET NULL
);

CREATE TABLE system_settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(255) NOT NULL,
    description VARCHAR(255)
);

INSERT INTO users (username, password_hash, role, full_name, email, phone, active) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', 'System Administrator', 'admin@carrental.local', '+1-555-0000', TRUE),
('staff1', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'STAFF', 'Front Desk Staff', 'staff1@carrental.local', '+1-555-0001', TRUE),
('customer1', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'CUSTOMER', 'Sample Customer', 'customer1@carrental.local', '+1-555-0002', TRUE);

INSERT INTO admins (user_id, access_level)
SELECT user_id, 'SUPER_ADMIN' FROM users WHERE username = 'admin';

INSERT INTO staff (user_id, position, hire_date, notes)
SELECT user_id, 'Rental Executive', '2025-01-10', 'Default staff account for testing.' FROM users WHERE username = 'staff1';

INSERT INTO customers (user_id, address, license_number, date_of_birth, loyalty_points)
SELECT user_id, '24 Market Street, Springfield', 'CUST-987654', '1997-04-11', 15 FROM users WHERE username = 'customer1';

INSERT INTO pricing_plans (plan_name, daily_rate, weekly_discount, monthly_discount, security_deposit, late_fee_per_day, description, active) VALUES
('Economy Saver', 45.00, 8.00, 15.00, 150.00, 20.00, 'Affordable plan for compact city cars.', TRUE),
('Business Flex', 85.00, 10.00, 18.00, 250.00, 35.00, 'Balanced plan for sedan and executive rentals.', TRUE),
('SUV Adventure', 120.00, 12.00, 20.00, 300.00, 45.00, 'Premium plan for SUVs and family vehicles.', TRUE);

INSERT INTO vehicles (pricing_plan_id, registration_number, brand, model, category, model_year, transmission, fuel_type, seating_capacity, mileage, color, availability_status, condition_status, active) VALUES
(1, 'CRS-101', 'Toyota', 'Yaris', 'Economy', 2023, 'Automatic', 'Petrol', 5, 18200, 'White', 'AVAILABLE', 'Clean and ready', TRUE),
(2, 'CRS-202', 'Honda', 'Accord', 'Sedan', 2024, 'Automatic', 'Hybrid', 5, 9300, 'Black', 'AVAILABLE', 'Showroom condition', TRUE),
(3, 'CRS-303', 'Hyundai', 'Santa Fe', 'SUV', 2024, 'Automatic', 'Diesel', 7, 11800, 'Blue', 'AVAILABLE', 'Ready for long trips', TRUE);

INSERT INTO reservations (reservation_code, customer_id, vehicle_id, pricing_plan_id, pickup_date, return_date, total_amount, status, documents_verified, reservation_notes)
VALUES ('RSV-1001',
    (SELECT customer_id FROM customers WHERE license_number = 'CUST-987654'),
    (SELECT vehicle_id FROM vehicles WHERE registration_number = 'CRS-101'),
    1,
    CURDATE() + INTERVAL 2 DAY,
    CURDATE() + INTERVAL 5 DAY,
    285.00,
    'PENDING',
    FALSE,
    'Need a car for a short business trip.');

INSERT INTO payments (reservation_id, amount, payment_method, status, remarks)
SELECT reservation_id, total_amount, 'UNPAID', 'PENDING', 'Awaiting customer payment.'
FROM reservations WHERE reservation_code = 'RSV-1001';

INSERT INTO system_settings (setting_key, setting_value, description) VALUES
('company_name', 'Prime Drive Rentals', 'Business name shown in the application header.'),
('support_email', 'support@primedrive.local', 'Customer support email address.'),
('support_phone', '+1-555-0100', 'Customer support hotline.'),
('default_currency', 'USD', 'Display currency for pricing and reports.'),
('cancellation_window_hours', '24', 'Free cancellation window before pickup.'),
('bank_name', 'Global Trust Bank', 'Primary bank name shown to customers for payments.'),
('bank_account_name', 'Prime Drive Rentals LLC', 'Account holder name for customer payments.'),
('bank_account_number', '001234567890', 'Account number customers should pay into.'),
('bank_branch', 'Downtown Branch', 'Preferred bank branch for deposits and transfers.'),
('bank_swift_code', 'GTBKUS33', 'SWIFT code used for bank transfers when needed.'),
('bank_payment_instructions', 'Use your reservation code as the transfer reference and submit the receipt after payment.', 'Extra payment instructions shown to customers during payment submission.');
