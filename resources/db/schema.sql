-- Database creation
CREATE DATABASE IF NOT EXISTS mutual_fund_db;
USE mutual_fund_db;

-- 1. Mutual Funds Table
CREATE TABLE IF NOT EXISTS mutual_funds (
    fund_id INT AUTO_INCREMENT PRIMARY KEY,
    fund_name VARCHAR(100) NOT NULL,
    fund_category VARCHAR(50) NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    nav DECIMAL(10, 2) NOT NULL,
    inception_date DATE NOT NULL,
    fund_manager VARCHAR(100) NOT NULL,
    expense_ratio DECIMAL(5, 2) NOT NULL
);

-- 2. Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(15),
    password_hash VARCHAR(255),
    password_salt VARCHAR(100),
    role VARCHAR(20) DEFAULT 'USER',
    is_active BOOLEAN DEFAULT TRUE,
    last_login TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Investments Table
CREATE TABLE IF NOT EXISTS investments (
    investment_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    fund_id INT NOT NULL,
    units DECIMAL(10, 2) NOT NULL,
    purchase_date DATE NOT NULL,
    purchase_nav DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (fund_id) REFERENCES mutual_funds(fund_id)
);

-- 4. Fund Performance History
CREATE TABLE IF NOT EXISTS fund_performance_history (
    performance_id INT AUTO_INCREMENT PRIMARY KEY,
    fund_id INT NOT NULL,
    date DATE NOT NULL,
    nav DECIMAL(10, 2) NOT NULL,
    one_year_return DECIMAL(5, 2),
    three_year_return DECIMAL(5, 2),
    five_year_return DECIMAL(5, 2),
    FOREIGN KEY (fund_id) REFERENCES mutual_funds(fund_id),
    UNIQUE KEY unique_fund_date (fund_id, date)
);

-- 5. User Portfolio
CREATE TABLE IF NOT EXISTS user_portfolio (
    portfolio_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total_investment DECIMAL(15, 2) NOT NULL,
    total_current_value DECIMAL(15, 2) NOT NULL,
    total_returns DECIMAL(10, 2) NOT NULL,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- 6. Transaction History
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    fund_id INT NOT NULL,
    transaction_type ENUM('BUY', 'SELL', 'SWITCH', 'SIP') NOT NULL,
    units DECIMAL(10, 2) NOT NULL,
    nav DECIMAL(10, 2) NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(15, 2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (fund_id) REFERENCES mutual_funds(fund_id)
);

-- 7. Fund Sector Allocation
CREATE TABLE IF NOT EXISTS fund_sector_allocation (
    allocation_id INT AUTO_INCREMENT PRIMARY KEY,
    fund_id INT NOT NULL,
    sector_name VARCHAR(50) NOT NULL,
    allocation_percentage DECIMAL(5, 2) NOT NULL,
    FOREIGN KEY (fund_id) REFERENCES mutual_funds(fund_id),
    UNIQUE KEY unique_fund_sector (fund_id, sector_name)
);

-- 8. Systematic Investment Plan (SIP)
CREATE TABLE IF NOT EXISTS systematic_investment_plans (
    sip_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    fund_id INT NOT NULL,
    sip_amount DECIMAL(10, 2) NOT NULL,
    frequency ENUM('MONTHLY', 'QUARTERLY', 'YEARLY') NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    status ENUM('ACTIVE', 'PAUSED', 'COMPLETED', 'CANCELLED') NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (fund_id) REFERENCES mutual_funds(fund_id)
);

-- 9. Fund Rating
CREATE TABLE IF NOT EXISTS fund_ratings (
    rating_id INT AUTO_INCREMENT PRIMARY KEY,
    fund_id INT NOT NULL,
    rating_agency VARCHAR(50) NOT NULL,
    rating VARCHAR(10) NOT NULL,
    rating_date DATE NOT NULL,
    FOREIGN KEY (fund_id) REFERENCES mutual_funds(fund_id)
);

-- 10. User Risk Profile
CREATE TABLE IF NOT EXISTS user_risk_profiles (
    profile_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    risk_tolerance ENUM('LOW', 'MEDIUM', 'HIGH', 'VERY_HIGH') NOT NULL,
    investment_horizon INT NOT NULL,
    income_range DECIMAL(15, 2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- 11. Fund Benchmark
CREATE TABLE IF NOT EXISTS fund_benchmarks (
    benchmark_id INT AUTO_INCREMENT PRIMARY KEY,
    fund_id INT NOT NULL,
    benchmark_name VARCHAR(100) NOT NULL,
    benchmark_return DECIMAL(5, 2) NOT NULL,
    comparison_date DATE NOT NULL,
    FOREIGN KEY (fund_id) REFERENCES mutual_funds(fund_id)
);

-- 12. Dividend History
CREATE TABLE IF NOT EXISTS dividend_history (
    dividend_id INT AUTO_INCREMENT PRIMARY KEY,
    fund_id INT NOT NULL,
    dividend_date DATE NOT NULL,
    dividend_per_unit DECIMAL(10, 2) NOT NULL,
    total_dividend_amount DECIMAL(15, 2) NOT NULL,
    FOREIGN KEY (fund_id) REFERENCES mutual_funds(fund_id)
);

-- 13. User Authentication
CREATE TABLE IF NOT EXISTS user_authentication (
    auth_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    password_salt VARCHAR(100) NOT NULL,
    last_login TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    failed_attempts INT DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- 14. Notification Preferences
CREATE TABLE IF NOT EXISTS notification_preferences (
    preference_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    notification_type ENUM('EMAIL', 'SMS', 'APP') NOT NULL,
    is_enabled BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    UNIQUE KEY unique_user_notification (user_id, notification_type)
);

-- 15. Redeem Request
CREATE TABLE IF NOT EXISTS redeem_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    fund_id INT NOT NULL,
    units DECIMAL(10, 2) NOT NULL,
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('PENDING', 'PROCESSED', 'REJECTED') NOT NULL,
    processed_date TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (fund_id) REFERENCES mutual_funds(fund_id)
);

-- Additional Indexes for Performance
CREATE INDEX idx_fund_performance ON fund_performance_history(fund_id, date);
CREATE INDEX idx_user_transactions ON transactions(user_id, transaction_date);
CREATE INDEX idx_investment_user ON investments(user_id);

-- Sample Data Insertion
-- Mutual Funds Sample Data
INSERT INTO mutual_funds (fund_name, fund_category, risk_level, nav, inception_date, fund_manager, expense_ratio)
VALUES
('Growth Fund', 'Equity', 'High', 45.67, '2018-05-15', 'John Smith', 1.25),
('Balanced Fund', 'Hybrid', 'Medium', 32.45, '2019-01-23', 'Emily Johnson', 0.95),
('Debt Fund', 'Debt', 'Low', 25.30, '2017-11-08', 'Robert Williams', 0.75),
('Technology Sector Fund', 'Equity', 'High', 55.20, '2020-03-10', 'Michael Chen', 1.50),
('Blue Chip Fund', 'Equity', 'Medium', 40.75, '2016-11-20', 'Sarah Rodriguez', 1.10);

-- Users Sample Data
INSERT INTO users (name, email, phone)
VALUES
('Arun Kumar', 'arun@example.com', '9876543210'),
('Priya Singh', 'priya@example.com', '8765432109'),
('Rahul Mehta', 'rahul@example.com', '7654321098'),
('Shreya Patel', 'shreya@example.com', '6543210987'),
('Vikram Sharma', 'vikram@example.com', '5432109876');

-- Sample Investments
INSERT INTO investments (user_id, fund_id, units, purchase_date, purchase_nav)
VALUES
(1, 1, 100.50, '2022-01-15', 45.50),
(2, 2, 75.25, '2022-02-20', 32.25),
(3, 3, 50.75, '2022-03-10', 25.10),
(4, 4, 60.40, '2022-04-05', 55.00),
(5, 5, 80.60, '2022-05-12', 40.50);

-- Sample Fund Performance History
INSERT INTO fund_performance_history (fund_id, date, nav, one_year_return, three_year_return, five_year_return)
VALUES
(1, '2023-01-15', 50.25, 15.5, 45.2, 85.7),
(2, '2023-01-15', 35.60, 10.2, 30.5, 55.3),
(3, '2023-01-15', 26.45, 5.5, 15.8, 35.6),
(4, '2023-01-15', 58.75, 18.3, 50.1, 90.5),
(5, '2023-01-15', 42.90, 12.7, 35.6, 65.4);

-- Sample User Authentication
INSERT INTO user_authentication (user_id, password_hash, password_salt, last_login, is_active)
VALUES
(1, 'hashedpassword1', 'salt1', '2024-05-03 10:30:00', TRUE),
(2, 'hashedpassword2', 'salt2', '2024-05-02 15:45:00', TRUE),
(3, 'hashedpassword3', 'salt3', '2024-04-30 09:15:00', TRUE),
(4, 'hashedpassword4', 'salt4', '2024-05-01 14:20:00', TRUE),
(5, 'hashedpassword5', 'salt5', '2024-04-29 11:00:00', TRUE);