package com.movie.theatreservice.controller;

import com.movie.theatreservice.entity.Seat;
import com.movie.theatreservice.service.SeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres/shows/{showId}/seats")
@RequiredArgsConstructor
public class SeatController {
    private final SeatService seatService;

        @PostMapping("/allocate")
        public ResponseEntity<List<Seat>> allocateSeats(@PathVariable Long showId,
                                                        @RequestParam int totalSeats) {
            return ResponseEntity.ok(seatService.allocateSeats(showId, totalSeats));
        }

        @PutMapping("/update")
        public ResponseEntity<List<Seat>> updateSeats(@PathVariable Long showId,
                                                      @RequestParam int totalSeats) {
            return ResponseEntity.ok(seatService.updateSeatInventory(showId, totalSeats));
        }

        @GetMapping
        public ResponseEntity<List<Seat>> listSeats(@PathVariable Long showId) {
            return ResponseEntity.ok(seatService.listSeats(showId));
        }
}
