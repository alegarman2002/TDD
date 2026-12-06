CREATE TABLE IF NOT EXISTS users (
    id      BIGINT PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    surname VARCHAR(100) NOT NULL
);

CREATE SEQUENCE IF NOT EXISTS order_id_seq;

CREATE TABLE IF NOT EXISTS orders (
    id      BIGINT PRIMARY KEY,
    user_id BIGINT      NOT NULL REFERENCES users (id),
    status  VARCHAR(20) NOT NULL,
    price   NUMERIC     NOT NULL CHECK (price > 0)
);
