package com.movie.theatreservice.service;

import com.movie.common.exception.ApiException;
import com.movie.theatreservice.entity.Showtime;
import com.movie.theatreservice.entity.Theatre;
import com.movie.theatreservice.repository.ShowtimeRepository;
import com.movie.theatreservice.repository.TheatreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TheatreService {
    private final TheatreRepository theatreRepository;
    private final ShowtimeRepository showtimeRepository;

    public TheatreService(TheatreRepository theatreRepository, ShowtimeRepository showtimeRepository) {
        this.theatreRepository = theatreRepository;
        this.showtimeRepository = showtimeRepository;
    }

    public List<Theatre> getAll() {
        return theatreRepository.findAll();
    }

    public Theatre getById(Long id) {
        return theatreRepository.findById(id).orElseThrow(() -> new ApiException("Theatre not found"));
    }

    public Theatre save(Theatre theatre) {
        return theatreRepository.save(theatre);
    }

    public Showtime addShow(Long theatreId, Showtime showtime) {
        Theatre theatre = getById(theatreId);
        showtime.setTheatre(theatre);
        return showtimeRepository.save(showtime);
    }
    public List<Showtime> getShows(String city, String movie, LocalDate date) {
        return showtimeRepository.findShowsByCityMovieAndDate(city, movie, date);
    }
    public Showtime createShow(Long theatreId, Showtime showtime) {
        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new ApiException("Theatre not found"));

        if (!showtime.getStartTime().toLocalDate().equals(LocalDate.now())) {
            throw new ApiException("Only today's shows can be created");
        }

        showtime.setTheatre(theatre);
        return showtimeRepository.save(showtime);
    }

    public Showtime updateShow(Long showId, Showtime updatedShow) {
        Showtime existing = showtimeRepository.findById(showId)
                .orElseThrow(() -> new ApiException("Show not found"));

        if (!existing.getStartTime().toLocalDate().equals(LocalDate.now())) {
            throw new ApiException("Only today's shows can be updated");
        }

        existing.setMovie(updatedShow.getMovie());
        existing.setStartTime(updatedShow.getStartTime());
        return showtimeRepository.save(existing);
    }

    public void deleteShow(Long showId) {
        Showtime existing = showtimeRepository.findById(showId)
                .orElseThrow(() -> new ApiException("Show not found"));

        if (!existing.getStartTime().toLocalDate().equals(LocalDate.now())) {
            throw new ApiException("Only today's shows can be deleted");
        }

        showtimeRepository.delete(existing);
    }

    public List<Showtime> listShows(Long theatreId) {
        return showtimeRepository.findAll().stream()
                .filter(s -> s.getTheatre().getId().equals(theatreId))
                .toList();
    }
}
