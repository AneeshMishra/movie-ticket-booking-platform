CREATE TABLE booking (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT,
  show_id BIGINT,
  seat_no VARCHAR(10),
  status VARCHAR(50),
  created_at TIMESTAMP
);

CREATE TABLE seat (
  id BIGSERIAL PRIMARY KEY,
  show_id BIGINT,
  seat_no VARCHAR(10),
  booked BOOLEAN DEFAULT false
);

INSERT INTO seat (show_id, seat_no, booked) VALUES
(1, 'A1', false),
(1, 'A2', false),
(2, 'B1', false),
(2, 'B2', false);
