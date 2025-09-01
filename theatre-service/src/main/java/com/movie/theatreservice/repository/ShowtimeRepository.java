package com.movie.theatreservice.repository;

import com.movie.theatreservice.entity.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    @Query("SELECT s FROM Showtime s " +
            "WHERE s.theatre.city = :city " +
            "AND LOWER(s.movie) = LOWER(:movie) " +
            "AND DATE(s.startTime) = :date")
    List<Showtime> findShowsByCityMovieAndDate(String city, String movie, LocalDate date);
}
