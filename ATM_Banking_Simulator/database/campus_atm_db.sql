-- Campus Bank ATM Banking Simulator
-- Database setup script

CREATE DATABASE IF NOT EXISTS campus_atm_db;

USE campus_atm_db;

-- =====================================
-- Accounts Table
-- =====================================

CREATE TABLE IF NOT EXISTS accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    pin_hash VARCHAR(255) NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================
-- Transactions Table
-- =====================================

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (account_id)
        REFERENCES accounts(account_id)
) ENGINE=InnoDB;

-- =====================================
-- Sample Accounts
-- PINs are hashed using SHA-256
-- =====================================

INSERT INTO accounts
(account_number, customer_name, pin_hash, balance)
SELECT
    '10010001',
    'Rahim Ahmed',
    SHA2('1234', 256),
    1000.00
WHERE NOT EXISTS (
    SELECT 1
    FROM accounts
    WHERE account_number = '10010001'
);

INSERT INTO accounts
(account_number, customer_name, pin_hash, balance)
SELECT
    '10010002',
    'Karim Hasan',
    SHA2('5678', 256),
    500.00
WHERE NOT EXISTS (
    SELECT 1
    FROM accounts
    WHERE account_number = '10010002'
);

-- =====================================
-- End of Database Setup
-- =====================================