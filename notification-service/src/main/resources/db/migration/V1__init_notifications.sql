CREATE TABLE notification (
  id BIGSERIAL PRIMARY KEY,
  booking_id BIGINT,
  message VARCHAR(255),
  created_at TIMESTAMP
);
