package com.movie.theatreservice.service;

import com.movie.theatreservice.entity.Seat;
import com.movie.theatreservice.entity.Showtime;
import com.movie.theatreservice.repository.SeatRepository;
import com.movie.theatreservice.repository.ShowtimeRepository;
import com.movie.common.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class SeatService {
    private final SeatRepository seatRepository;
    private final ShowtimeRepository showtimeRepository;

    // Allocate seats (example: 50 seats → A1–A50)
    public List<Seat> allocateSeats(Long showId, int totalSeats) {
        Showtime showtime = showtimeRepository.findById(showId)
                .orElseThrow(() -> new ApiException("Showtime not found"));

        // delete existing seats before reallocation
        List<Seat> existing = seatRepository.findByShowtimeId(showId);
        seatRepository.deleteAll(existing);

        List<Seat> newSeats = IntStream.rangeClosed(1, totalSeats)
                .mapToObj(i -> Seat.builder()
                        .seatNo("A" + i)
                        .booked(false)
                        .showtime(showtime)
                        .build())
                .collect(Collectors.toList());

        return seatRepository.saveAll(newSeats);
    }

    // Update seat availability (add/remove seats)
    public List<Seat> updateSeatInventory(Long showId, int newTotalSeats) {
        return allocateSeats(showId, newTotalSeats); // reallocate
    }

    // List seats for a show
    public List<Seat> listSeats(Long showId) {
        return seatRepository.findByShowtimeId(showId);
    }
    public Seat updateSeatStatus(Long showId, String seatNo, boolean booked) {
        Seat seat = seatRepository.findByShowtimeId(showId).stream()
                .filter(s -> s.getSeatNo().equals(seatNo))
                .findFirst()
                .orElseThrow(() -> new ApiException("Seat not found"));
        seat.setBooked(booked);
        return seatRepository.save(seat);
    }

}
