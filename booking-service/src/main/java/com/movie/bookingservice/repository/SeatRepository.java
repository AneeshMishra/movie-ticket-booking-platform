package com.movie.bookingservice.repository;

import com.movie.bookingservice.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {
  Optional<Seat> findByShowIdAndSeatNo(Long showId, String seatNo);
}
