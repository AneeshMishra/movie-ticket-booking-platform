CREATE TABLE seat (
  id BIGSERIAL PRIMARY KEY,
  seat_no VARCHAR(10),
  booked BOOLEAN DEFAULT false,
  showtime_id BIGINT REFERENCES showtime(id)
);
