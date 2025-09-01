CREATE TABLE theatre (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(255),
  city VARCHAR(255)
);

CREATE TABLE showtime (
  id BIGSERIAL PRIMARY KEY,
  theatre_id BIGINT REFERENCES theatre(id),
  movie VARCHAR(255),
  start_time TIMESTAMP
);

INSERT INTO theatre (name, city) VALUES
('PVR Koramangala', 'Bangalore'),
('INOX Phoenix', 'Mumbai');

INSERT INTO showtime (theatre_id, movie, start_time) VALUES
(1, 'Inception', '2025-09-01 19:00:00'),
(2, 'Interstellar', '2025-09-01 21:00:00');
