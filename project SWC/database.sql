-- Dear Daughter Café
-- POS & Product-Based Inventory Management System
-- Run this script in MySQL Workbench or the MySQL command line.

CREATE DATABASE IF NOT EXISTS dear_daughter_cafe
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dear_daughter_cafe;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS transaction_items;
DROP TABLE IF EXISTS inventory_movements;
DROP TABLE IF EXISTS stock_in;
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS suppliers;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL,
    role ENUM('ADMIN', 'MANAGER', 'CASHIER') NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    category_id INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    minimum_stock INT NOT NULL DEFAULT 0,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT chk_products_price CHECK (price >= 0),
    CONSTRAINT chk_products_stock CHECK (stock_quantity >= 0),
    CONSTRAINT chk_products_min_stock CHECK (minimum_stock >= 0)
);

CREATE TABLE suppliers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    phone VARCHAR(40),
    email VARCHAR(120),
    address VARCHAR(255),
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    transaction_number VARCHAR(20) NOT NULL UNIQUE,
    user_id INT NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    discount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total DECIMAL(10, 2) NOT NULL,
    payment_method ENUM('CASH', 'CARD', 'E_WALLET') NOT NULL,
    status ENUM('COMPLETED', 'VOIDED') NOT NULL DEFAULT 'COMPLETED',
    transaction_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transactions_user
        FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE transaction_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    transaction_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_items_transaction
        FOREIGN KEY (transaction_id) REFERENCES transactions(id),
    CONSTRAINT fk_items_product
        FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE inventory_movements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    movement_type ENUM('SALE', 'STOCK_IN', 'ADJUSTMENT') NOT NULL,
    quantity INT NOT NULL,
    previous_stock INT NOT NULL,
    new_stock INT NOT NULL,
    reference_id INT NULL,
    user_id INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_movements_product
        FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_movements_user
        FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE stock_in (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    purchase_cost DECIMAL(10, 2) NULL,
    supplier_id INT NULL,
    notes VARCHAR(255),
    user_id INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_stockin_product
        FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_stockin_supplier
        FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    CONSTRAINT fk_stockin_user
        FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Demo credentials (SHA-256 with application pepper). Passwords are NOT stored in plaintext.
-- admin / admin123
-- manager / manager123
-- cashier / cashier123
INSERT INTO users (name, username, password, role, status) VALUES
('Aina Rahman', 'admin', '84e60ddf9592d994231672280c9eb2b6ceeeb78eb3bdc02b099846e3a9372333', 'ADMIN', 'ACTIVE'),
('Maya Lim', 'manager', '5fddbef048e29ad3a5bd13f12797fc89dfec70fdd63bd4a25e2cce0ff9618c17', 'MANAGER', 'ACTIVE'),
('Sarah Tan', 'cashier', '9d4f2388d8e5f48b8d44fe0bb4e45a6250c0a489037aa00a149ee617b94d22cf', 'CASHIER', 'ACTIVE');

INSERT INTO categories (name, status) VALUES
('Coffee', 'ACTIVE'),
('Tea', 'ACTIVE'),
('Cold Drinks', 'ACTIVE'),
('Food', 'ACTIVE'),
('Dessert', 'ACTIVE'),
('Snacks', 'ACTIVE');

INSERT INTO products (name, category_id, price, stock_quantity, minimum_stock, status) VALUES
('Cappuccino', 1, 8.00, 5, 3, 'ACTIVE'),
('Latte', 1, 8.50, 18, 5, 'ACTIVE'),
('Americano', 1, 6.00, 22, 5, 'ACTIVE'),
('Mocha', 1, 9.00, 12, 4, 'ACTIVE'),
('Green Tea', 2, 6.00, 15, 4, 'ACTIVE'),
('English Breakfast', 2, 6.00, 10, 4, 'ACTIVE'),
('Matcha Latte', 2, 9.50, 7, 3, 'ACTIVE'),
('Iced Latte', 3, 9.00, 2, 5, 'ACTIVE'),
('Iced Americano', 3, 7.00, 14, 4, 'ACTIVE'),
('Strawberry Soda', 3, 8.00, 9, 4, 'ACTIVE'),
('Chicken Sandwich', 4, 12.00, 11, 4, 'ACTIVE'),
('Tuna Sandwich', 4, 11.00, 8, 4, 'ACTIVE'),
('Croissant', 4, 7.00, 8, 3, 'ACTIVE'),
('Chocolate Cake', 5, 10.00, 0, 3, 'ACTIVE'),
('Cheesecake', 5, 11.00, 6, 3, 'ACTIVE'),
('Brownie', 5, 7.00, 2, 3, 'ACTIVE'),
('Cookies', 6, 4.00, 20, 6, 'ACTIVE'),
('Potato Chips', 6, 5.00, 16, 5, 'ACTIVE');

INSERT INTO suppliers (name, phone, email, address, status) VALUES
('Bloom Bakery Supply', '03-2123-4455', 'orders@bloombakery.my', '12 Jalan Melur, Kuala Lumpur', 'ACTIVE'),
('Rosebean Coffee Traders', '03-7788-9900', 'hello@rosebean.my', '88 Jalan Ampang, Kuala Lumpur', 'ACTIVE'),
('Petit Dairy & Goods', '012-345-6789', 'petit@goods.my', '5 Persiaran Tropicana, Petaling Jaya', 'ACTIVE');

INSERT INTO transactions (transaction_number, user_id, subtotal, discount, total, payment_method, status, transaction_date) VALUES
('TXN00001', 3, 25.00, 0.00, 25.00, 'CASH', 'COMPLETED', DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 10 HOUR + INTERVAL 35 MINUTE),
('TXN00002', 3, 19.50, 0.00, 19.50, 'E_WALLET', 'COMPLETED', DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 14 HOUR + INTERVAL 12 MINUTE),
('TXN00003', 2, 32.00, 2.00, 30.00, 'CARD', 'COMPLETED', NOW() - INTERVAL 3 HOUR),
('TXN00004', 3, 16.00, 0.00, 16.00, 'CASH', 'COMPLETED', NOW() - INTERVAL 90 MINUTE),
('TXN00005', 3, 27.00, 0.00, 27.00, 'E_WALLET', 'COMPLETED', NOW() - INTERVAL 40 MINUTE);

INSERT INTO transaction_items (transaction_id, product_id, quantity, unit_price, subtotal) VALUES
(1, 1, 2, 8.00, 16.00),
(1, 8, 1, 9.00, 9.00),
(2, 7, 1, 9.50, 9.50),
(2, 16, 1, 7.00, 7.00),
(2, 17, 1, 4.00, 4.00),
(3, 11, 1, 12.00, 12.00),
(3, 13, 1, 7.00, 7.00),
(3, 15, 1, 11.00, 11.00),
(4, 1, 2, 8.00, 16.00),
(5, 2, 2, 8.50, 17.00),
(5, 10, 1, 8.00, 8.00),
(5, 17, 1, 4.00, 4.00);

INSERT INTO inventory_movements (product_id, movement_type, quantity, previous_stock, new_stock, reference_id, user_id, created_at) VALUES
(1, 'SALE', 2, 7, 5, 1, 3, DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 10 HOUR + INTERVAL 35 MINUTE),
(8, 'SALE', 1, 3, 2, 1, 3, DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 10 HOUR + INTERVAL 35 MINUTE),
(2, 'STOCK_IN', 10, 8, 18, 1, 2, DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO stock_in (product_id, quantity, purchase_cost, supplier_id, notes, user_id, created_at) VALUES
(2, 10, 35.00, 2, 'Weekly coffee restock', 2, DATE_SUB(NOW(), INTERVAL 3 DAY));
