CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  email VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL
);

-- sample users (password = "password" before BCrypt)
INSERT INTO users (email, password, role) VALUES
('customer1@example.com', '$2a$10$Dow1RnZ8dRQ0g8HcHZmhtOO6uDJePiCHHgzXhEyTKtiwz8cDxI1rS', 'CUSTOMER'),
('partner1@example.com', '$2a$10$Dow1RnZ8dRQ0g8HcHZmhtOO6uDJePiCHHgzXhEyTKtiwz8cDxI1rS', 'PARTNER');
