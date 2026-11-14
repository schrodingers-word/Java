CREATE TABLE IF NOT EXISTS customers (
                                         customer_id VARCHAR(36) PRIMARY KEY,
    customer_type VARCHAR(20) NOT NULL,
    first_name VARCHAR(100),
    surname VARCHAR(100),
    company_name VARCHAR(150),
    registration_number VARCHAR(50),
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(30),
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(64) NOT NULL
    );

CREATE TABLE IF NOT EXISTS accounts (
                                        account_number VARCHAR(36) PRIMARY KEY,
    customer_id VARCHAR(36) NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    branch VARCHAR(100) NOT NULL,
    balance DOUBLE NOT NULL CHECK (balance >= 0),
    date_opened DATE NOT NULL,
    employer_name VARCHAR(150),
    employer_address VARCHAR(255),
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
    );

CREATE TABLE IF NOT EXISTS transactions (
                                            transaction_id VARCHAR(36) PRIMARY KEY,
    account_number VARCHAR(36) NOT NULL,
    type VARCHAR(20) NOT NULL,
    amount DOUBLE NOT NULL,
    time_stamp TIMESTAMP NOT NULL,
    balance_after DOUBLE NOT NULL,
    description VARCHAR(255),
    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
    );