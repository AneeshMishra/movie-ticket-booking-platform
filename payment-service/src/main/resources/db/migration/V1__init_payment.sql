CREATE TABLE payment (
  id BIGSERIAL PRIMARY KEY,
  booking_id BIGINT,
  amount DECIMAL(10,2),
  status VARCHAR(50),
  created_at TIMESTAMP
);
