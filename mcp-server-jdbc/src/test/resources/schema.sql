CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    email VARCHAR(200),
    phone VARCHAR(20),
    age INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10,2),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO users (username, email, phone, age) VALUES
('alice', 'alice@example.com', '13812345678', 30),
('bob', 'bob@example.com', '13900001111', 25),
('charlie', 'charlie@example.com', '13700002222', 35);

INSERT INTO orders (user_id, amount, status) VALUES
(1, 99.99, 'completed'),
(2, 199.50, 'pending'),
(1, 49.00, 'completed');
