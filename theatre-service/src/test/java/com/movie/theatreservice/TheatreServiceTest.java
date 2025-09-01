package com.movie.theatreservice;

import com.movie.theatreservice.entity.Theatre;
import com.movie.theatreservice.repository.TheatreRepository;
import com.movie.theatreservice.repository.ShowtimeRepository;
import com.movie.theatreservice.service.TheatreService;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class TheatreServiceTest {
  @Test
  void testGetAll() {
    TheatreRepository repo = mock(TheatreRepository.class);
    ShowtimeRepository srepo = mock(ShowtimeRepository.class);
    TheatreService svc = new TheatreService(repo, srepo);

    when(repo.findAll()).thenReturn(List.of(new Theatre(1L, "PVR", "Bangalore", null)));
    List<Theatre> theatres = svc.getAll();
    assertEquals(1, theatres.size());
    assertEquals("PVR", theatres.get(0).getName());
  }

  @Test
  void testGetShowsByCityMovieAndDate() {
    ShowtimeRepository repo = mock(ShowtimeRepository.class);
    ShowtimeService svc = new ShowtimeService(repo);

    Theatre theatre = Theatre.builder().id(1L).name("PVR Koramangala").city("Bangalore").build();
    Showtime show = Showtime.builder().id(1L).movie("Inception")
            .startTime(LocalDateTime.of(2025, 9, 1, 19, 0))
            .theatre(theatre).build();

    when(repo.findShowsByCityMovieAndDate("Bangalore", "Inception", LocalDate.of(2025, 9, 1)))
            .thenReturn(List.of(show));

    List<Showtime> result = svc.getShows("Bangalore", "Inception", LocalDate.of(2025, 9, 1));

    assertEquals(1, result.size());
    assertEquals("Inception", result.get(0).getMovie());
    assertEquals("Bangalore", result.get(0).getTheatre().getCity());
  }

  @Test
  void testCreateShowToday() {
    TheatreRepository trepo = mock(TheatreRepository.class);
    ShowtimeRepository srepo = mock(ShowtimeRepository.class);

    ShowtimeService svc = new ShowtimeService(srepo, trepo);
    Theatre theatre = Theatre.builder().id(1L).name("PVR").city("Bangalore").build();
    Showtime show = Showtime.builder().movie("Inception").startTime(LocalDateTime.now()).build();

    when(trepo.findById(1L)).thenReturn(Optional.of(theatre));
    when(srepo.save(any())).thenReturn(show);

    Showtime saved = svc.createShow(1L, show);
    assertEquals("Inception", saved.getMovie());
  }

  @Test
  void testCreateShowInvalidDate() {
    TheatreRepository trepo = mock(TheatreRepository.class);
    ShowtimeRepository srepo = mock(ShowtimeRepository.class);

    ShowtimeService svc = new ShowtimeService(srepo, trepo);
    Theatre theatre = Theatre.builder().id(1L).name("PVR").city("Bangalore").build();
    Showtime show = Showtime.builder().movie("Inception")
            .startTime(LocalDateTime.now().plusDays(1)).build();

    when(trepo.findById(1L)).thenReturn(Optional.of(theatre));

    assertThrows(ApiException.class, () -> svc.createShow(1L, show));
  }
}
