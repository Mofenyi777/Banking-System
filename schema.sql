-- Banking System schema (H2). Matches the class diagram:
-- Customer 1 --- * Account 1 --- * Transaction

CREATE TABLE IF NOT EXISTS customers (
    customer_id   VARCHAR(10)  PRIMARY KEY,
    first_name    VARCHAR(50)  NOT NULL,
    surname       VARCHAR(50)  NOT NULL,
    address       VARCHAR(200),
    password_hash VARCHAR(64)  NOT NULL
);

CREATE TABLE IF NOT EXISTS accounts (
    account_number   VARCHAR(12)   PRIMARY KEY,
    customer_id      VARCHAR(10)   NOT NULL,
    account_type     VARCHAR(12)   NOT NULL,
    branch           VARCHAR(50)   NOT NULL,
    balance          DECIMAL(15,2) NOT NULL,
    employer_name    VARCHAR(100),
    employer_address VARCHAR(200),
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS transactions (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(12)   NOT NULL,
    txn_type       VARCHAR(12)   NOT NULL,
    amount         DECIMAL(15,2) NOT NULL,
    balance_after  DECIMAL(15,2) NOT NULL,
    description    VARCHAR(100),
    created_at     TIMESTAMP     NOT NULL,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE
);
