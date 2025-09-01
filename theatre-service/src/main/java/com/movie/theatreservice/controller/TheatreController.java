package com.movie.theatreservice.controller;

import com.movie.theatreservice.entity.Showtime;
import com.movie.theatreservice.entity.Theatre;
import com.movie.theatreservice.service.TheatreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres")
@RequiredArgsConstructor
public class TheatreController {
    private final TheatreService theatreService;

    public TheatreController(TheatreService theatreService) {
        this.theatreService = theatreService;
    }

    @GetMapping
    public ResponseEntity<List<Theatre>> all() {
        return ResponseEntity.ok(theatreService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Theatre> get(@PathVariable Long id) {
        return ResponseEntity.ok(theatreService.getById(id));
    }

    @PostMapping
    public ResponseEntity<Theatre> create(@RequestBody Theatre theatre) {
        return ResponseEntity.ok(theatreService.save(theatre));
    }

    @PostMapping("/{id}/shows")
    public ResponseEntity<Showtime> addShow(@PathVariable Long id, @RequestBody Showtime showtime) {
        return ResponseEntity.ok(theatreService.addShow(id, showtime));
    }
    @GetMapping("/browse")
    public ResponseEntity<List<Showtime>> browseShows(
            @RequestParam String city,
            @RequestParam String movie,
            @RequestParam String date) {
        LocalDate localDate = LocalDate.parse(date); // expects yyyy-MM-dd
        return ResponseEntity.ok(showtimeService.getShows(city, movie, localDate));
    }
    @PostMapping
    public ResponseEntity<Showtime> createShow(@PathVariable Long theatreId, @RequestBody Showtime showtime) {
        return ResponseEntity.ok(showtimeService.createShow(theatreId, showtime));
    }

    @PutMapping("/{showId}")
    public ResponseEntity<Showtime> updateShow(@PathVariable Long theatreId, @PathVariable Long showId,
                                               @RequestBody Showtime showtime) {
        return ResponseEntity.ok(showtimeService.updateShow(showId, showtime));
    }

    @DeleteMapping("/{showId}")
    public ResponseEntity<Void> deleteShow(@PathVariable Long theatreId, @PathVariable Long showId) {
        showtimeService.deleteShow(showId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<Showtime>> listShows(@PathVariable Long theatreId) {
        return ResponseEntity.ok(showtimeService.listShows(theatreId));
    }
    @PutMapping("/{seatNo}/status")
    public ResponseEntity<Seat> updateSeatStatus(@PathVariable Long showId,
                                                 @PathVariable String seatNo,
                                                 @RequestParam boolean booked) {
        return ResponseEntity.ok(seatService.updateSeatStatus(showId, seatNo, booked));
    }
}
