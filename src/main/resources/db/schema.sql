-- ArenaDesk schema (MySQL 8 / MariaDB 10.5+). Safe to run on every start.

CREATE TABLE IF NOT EXISTS staff_users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(40)  NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    full_name     VARCHAR(80)  NOT NULL,
    phone         VARCHAR(20)  NOT NULL,
    role          VARCHAR(10)  NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS facilities (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(60)   NOT NULL,
    type        VARCHAR(40)   NOT NULL,
    capacity    INT           NOT NULL CHECK (capacity > 0),
    hourly_rate DECIMAL(10,2) NOT NULL CHECK (hourly_rate > 0),
    active      BOOLEAN       NOT NULL DEFAULT TRUE,
    opens_at    TIME          NOT NULL,
    closes_at   TIME          NOT NULL
);

CREATE TABLE IF NOT EXISTS customers (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(80)  NOT NULL,
    phone     VARCHAR(20)  NOT NULL UNIQUE,
    email     VARCHAR(120),
    tier      VARCHAR(12)  NOT NULL DEFAULT 'STANDARD',
    joined_on DATE         NOT NULL
);

CREATE TABLE IF NOT EXISTS bookings (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference      VARCHAR(20)   NOT NULL UNIQUE,
    facility_id    BIGINT        NOT NULL,
    customer_id    BIGINT        NOT NULL,
    created_by     BIGINT        NOT NULL,
    booking_date   DATE          NOT NULL,
    start_time     TIME          NOT NULL,
    end_time       TIME          NOT NULL,
    base_price     DECIMAL(10,2) NOT NULL,
    discount       DECIMAL(10,2) NOT NULL,
    total          DECIMAL(10,2) NOT NULL,
    status         VARCHAR(12)   NOT NULL,
    payment_status VARCHAR(10)   NOT NULL,
    payment_method VARCHAR(16),
    notes          VARCHAR(255),
    created_at     TIMESTAMP     NOT NULL,
    CONSTRAINT fk_booking_facility FOREIGN KEY (facility_id) REFERENCES facilities(id),
    CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_booking_user     FOREIGN KEY (created_by)  REFERENCES staff_users(id),
    CONSTRAINT chk_booking_time CHECK (end_time > start_time),
    INDEX idx_booking_slot (facility_id, booking_date)
);
