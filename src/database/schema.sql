-- Zomato Clone Database Schema

CREATE DATABASE IF NOT EXISTS zomato_clone;
USE zomato_clone;

-- Drop tables in reverse dependency order
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS offers;
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS addresses;
DROP TABLE IF EXISTS deliveries;
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS coupons;
DROP TABLE IF EXISTS menu_items;
DROP TABLE IF EXISTS restaurants;
DROP TABLE IF EXISTS delivery_partners;
DROP TABLE IF EXISTS restaurant_owners;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS users;

-- 1. Users Table (Core Auth Table for Person entities)
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('CUSTOMER', 'RESTAURANT_OWNER', 'DELIVERY_PARTNER', 'ADMIN') NOT NULL,
    INDEX idx_user_email (email)
);

-- 2. Customers Table
CREATE TABLE customers (
    id INT PRIMARY KEY,
    wallet_balance DECIMAL(10,2) DEFAULT 0.00,
    FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. Restaurant Owners Table
CREATE TABLE restaurant_owners (
    id INT PRIMARY KEY,
    FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

-- 4. Delivery Partners Table
CREATE TABLE delivery_partners (
    id INT PRIMARY KEY,
    rating DECIMAL(3,2) DEFAULT 5.00,
    is_online BOOLEAN DEFAULT FALSE,
    vehicle_number VARCHAR(50) NOT NULL,
    latitude DECIMAL(9,6) DEFAULT 0.000000,
    longitude DECIMAL(9,6) DEFAULT 0.000000,
    FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

-- 5. Restaurants Table
CREATE TABLE restaurants (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    cuisine ENUM('ITALIAN', 'CHINESE', 'INDIAN', 'MEXICAN', 'AMERICAN', 'JAPANESE', 'DESSERTS') NOT NULL,
    rating DECIMAL(3,2) DEFAULT 5.00,
    status ENUM('OPEN', 'CLOSED') DEFAULT 'OPEN',
    owner_id INT NOT NULL,
    latitude DECIMAL(9,6) NOT NULL,
    longitude DECIMAL(9,6) NOT NULL,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_restaurant_name (name)
);

-- 6. Menu Items Table
CREATE TABLE menu_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    food_category ENUM('VEG', 'NON_VEG', 'EGG') NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    restaurant_id INT NOT NULL,
    category_name VARCHAR(50) NOT NULL,
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE,
    INDEX idx_menu_restaurant (restaurant_id)
);

-- 7. Coupons Table
CREATE TABLE coupons (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    discount_percentage DECIMAL(5,2) DEFAULT 0.00,
    flat_discount_amount DECIMAL(10,2) DEFAULT 0.00,
    min_bill_amount DECIMAL(10,2) DEFAULT 0.00,
    max_discount_amount DECIMAL(10,2) DEFAULT 0.00,
    expiry_date DATE NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    INDEX idx_coupon_code (code)
);

-- 8. Orders Table
CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    restaurant_id INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    tax DECIMAL(10,2) NOT NULL,
    delivery_fee DECIMAL(10,2) NOT NULL,
    discount DECIMAL(10,2) NOT NULL,
    grand_total DECIMAL(10,2) NOT NULL,
    status ENUM('PLACED', 'ACCEPTED', 'PREPARING', 'PACKED', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED') NOT NULL,
    address_snapshot VARCHAR(255) NOT NULL,
    coupon_code VARCHAR(50) DEFAULT NULL,
    order_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES users(id),
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
    INDEX idx_order_customer (customer_id),
    INDEX idx_order_restaurant (restaurant_id)
);

-- 9. Order Items Table
CREATE TABLE order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    menu_item_id INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    price_snapshot DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id)
);

-- 10. Payments Table
CREATE TABLE payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    customer_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    method ENUM('CASH', 'UPI', 'CARD', 'WALLET', 'NET_BANKING') NOT NULL,
    status ENUM('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED') NOT NULL,
    transaction_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (customer_id) REFERENCES users(id)
);

-- 11. Transactions Table (Wallet Log)
CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    wallet_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    type VARCHAR(10) NOT NULL, -- CREDIT or DEBIT
    description VARCHAR(255) NOT NULL,
    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 12. Deliveries Table
CREATE TABLE deliveries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    delivery_partner_id INT NOT NULL,
    status ENUM('PENDING', 'ASSIGNED', 'PICKED_UP', 'DELIVERED') NOT NULL,
    current_latitude DECIMAL(9,6) NOT NULL,
    current_longitude DECIMAL(9,6) NOT NULL,
    assigned_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    delivered_time DATETIME DEFAULT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (delivery_partner_id) REFERENCES users(id)
);

-- 13. Addresses Table
CREATE TABLE addresses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    street_address VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    zip_code VARCHAR(20) NOT NULL,
    label VARCHAR(50) NOT NULL, -- Home, Work, etc.
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 14. Reviews Table
CREATE TABLE reviews (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    restaurant_id INT NOT NULL,
    menu_item_id INT DEFAULT NULL, -- Null if reviewing restaurant
    rating DECIMAL(3,2) NOT NULL,
    comment TEXT,
    review_date DATE NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE,
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE CASCADE
);

-- 15. Favorites Table
CREATE TABLE favorites (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    restaurant_id INT DEFAULT NULL,
    menu_item_id INT DEFAULT NULL,
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE,
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE CASCADE
);

-- 16. Offers Table
CREATE TABLE offers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    discount_percentage DECIMAL(5,2) NOT NULL,
    restaurant_id INT DEFAULT NULL, -- Null if platform-wide
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE
);

-- 17. Notifications Table
CREATE TABLE notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('ORDER_STATUS', 'PROMO', 'TRANSACTION', 'ACCOUNT') NOT NULL,
    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_read BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ==========================================
-- INSERT SAMPLE DATA
-- ==========================================

-- Insert Users (Admins, Owners, Partners, Customers)
-- Admin
INSERT INTO users (id, name, email, phone, password, role) VALUES 
(1, 'System Admin', 'admin@zomato.com', '9999999999', 'admin123', 'ADMIN');

-- Restaurant Owners
INSERT INTO users (id, name, email, phone, password, role) VALUES 
(2, 'Mario Rossi', 'mario@pasta.com', '9876543210', 'owner123', 'RESTAURANT_OWNER'),
(3, 'John Chen', 'john@dragon.com', '8765432109', 'owner123', 'RESTAURANT_OWNER');

-- Delivery Partners
INSERT INTO users (id, name, email, phone, password, role) VALUES 
(4, 'Rider Amit', 'amit@rider.com', '7654321098', 'rider123', 'DELIVERY_PARTNER'),
(5, 'Rider Suresh', 'suresh@rider.com', '6543210987', 'rider123', 'DELIVERY_PARTNER');

INSERT INTO delivery_partners (id, rating, is_online, vehicle_number, latitude, longitude) VALUES 
(4, 4.8, TRUE, 'DL-3C-AB-1234', 28.6139, 77.2090),
(5, 4.5, TRUE, 'DL-3C-CD-5678', 28.6150, 77.2150);

-- Customers
INSERT INTO users (id, name, email, phone, password, role) VALUES 
(6, 'Aditya Kumar', 'kumar.adi7987@gmail.com', '9988776655', 'cust123', 'CUSTOMER'),
(7, 'Sarah Jenkins', 'sarah@gmail.com', '8877665544', 'cust123', 'CUSTOMER');

INSERT INTO customers (id, wallet_balance) VALUES 
(6, 1500.00),
(7, 50.00);

-- Insert Restaurants
INSERT INTO restaurants (id, name, address, cuisine, rating, status, owner_id, latitude, longitude) VALUES 
(1, 'Bella Italia', 'Connaught Place, New Delhi', 'ITALIAN', 4.7, 'OPEN', 2, 28.6304, 77.2177),
(2, 'Golden Dragon', 'Khan Market, New Delhi', 'CHINESE', 4.4, 'OPEN', 3, 28.6003, 77.2273),
(3, 'The Sweet Shop', 'Rajouri Garden, New Delhi', 'DESSERTS', 4.9, 'OPEN', 2, 28.6415, 77.1215);

-- Insert Menu Items
-- Bella Italia Menu
INSERT INTO menu_items (id, name, description, price, food_category, is_available, restaurant_id, category_name) VALUES 
(1, 'Margherita Pizza', 'Classic cheese and tomato pizza with basil', 299.00, 'VEG', TRUE, 1, 'Main Course'),
(2, 'Pasta Carbonara', 'Creamy pasta with egg yolk and bacon shreds', 349.00, 'NON_VEG', TRUE, 1, 'Main Course'),
(3, 'Garlic Bread', 'Toasted bread with herb garlic butter', 129.00, 'VEG', TRUE, 1, 'Starters'),
(4, 'Tiramisu', 'Classic Italian coffee-flavoured dessert', 199.00, 'EGG', TRUE, 1, 'Desserts');

-- Golden Dragon Menu
INSERT INTO menu_items (id, name, description, price, food_category, is_available, restaurant_id, category_name) VALUES 
(5, 'Veg Manchurian', 'Deep fried vegetable balls in hot and sour soya gravy', 249.00, 'VEG', TRUE, 2, 'Main Course'),
(6, 'Chicken Fried Rice', 'Stir-fried rice with egg, chicken shreds, and veggies', 289.00, 'NON_VEG', TRUE, 2, 'Main Course'),
(7, 'Spring Rolls', 'Crispy wrapper rolls stuffed with minced vegetables', 149.00, 'VEG', TRUE, 2, 'Starters');

-- Sweet Shop Menu
INSERT INTO menu_items (id, name, description, price, food_category, is_available, restaurant_id, category_name) VALUES 
(8, 'Chocolate Fudge Brownie', 'Decadent chocolate warm brownie with syrup', 159.00, 'EGG', TRUE, 3, 'Desserts'),
(9, 'Gulab Jamun', 'Traditional milk-solid spheres in cardamom syrup', 89.00, 'VEG', TRUE, 3, 'Desserts');

-- Insert Coupons
INSERT INTO coupons (id, code, discount_percentage, flat_discount_amount, min_bill_amount, max_discount_amount, expiry_date, is_active) VALUES 
(1, 'ZOMATO50', 50.00, 0.00, 300.00, 150.00, '2027-12-31', TRUE),
(2, 'FLAT100', 0.00, 100.00, 400.00, 100.00, '2027-12-31', TRUE),
(3, 'FREE50', 10.00, 0.00, 100.00, 50.00, '2027-12-31', TRUE);

-- Insert Addresses
INSERT INTO addresses (id, customer_id, street_address, city, zip_code, label) VALUES 
(1, 6, 'A-12, Sector 62', 'Noida', '201301', 'Home'),
(2, 6, 'Building 10, DLF Cyber City', 'Gurugram', '122002', 'Work'),
(3, 7, '22/B, Connaught Circus', 'New Delhi', '110001', 'Home');

-- Insert Offers
INSERT INTO offers (id, title, description, discount_percentage, restaurant_id, start_date, end_date) VALUES 
(1, 'Flat 50% Off at Bella Italia', 'Enjoy 50% off on all pizzas', 50.00, 1, '2026-01-01', '2026-12-31'),
(2, 'Chinese Feasts 20% Off', 'Order the best mains from Golden Dragon', 20.00, 2, '2026-01-01', '2026-12-31');

-- Insert Reviews
INSERT INTO reviews (id, customer_id, customer_name, restaurant_id, menu_item_id, rating, comment, review_date) VALUES 
(1, 6, 'Aditya Kumar', 1, 1, 5.0, 'Best Margherita in town! Super fresh crust.', '2026-07-20'),
(2, 7, 'Sarah Jenkins', 1, NULL, 4.0, 'Great hospitality and nice Italian vibe.', '2026-07-22'),
(3, 6, 'Aditya Kumar', 2, 6, 4.0, 'Fried rice was loaded with chicken, loved it.', '2026-07-21');
