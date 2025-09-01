package com.movie.theatreservice;

import com.movie.theatreservice.entity.Seat;
import com.movie.theatreservice.entity.Showtime;
import com.movie.theatreservice.repository.SeatRepository;
import com.movie.theatreservice.repository.ShowtimeRepository;
import com.movie.theatreservice.service.SeatService;
import com.movie.common.exception.ApiException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class SeatServiceTest {

    @Test
    void testAllocateSeats() {
        SeatRepository srepo = mock(SeatRepository.class);
        ShowtimeRepository shrepo = mock(ShowtimeRepository.class);

        SeatService svc = new SeatService(srepo, shrepo);

        Showtime showtime = Showtime.builder().id(1L).movie("Inception")
                .startTime(LocalDateTime.now()).build();

        when(shrepo.findById(1L)).thenReturn(Optional.of(showtime));
        when(srepo.saveAll(any())).thenAnswer(i -> i.getArgument(0));

        List<Seat> seats = svc.allocateSeats(1L, 3);
        assertEquals(3, seats.size());
        assertEquals("A1", seats.get(0).getSeatNo());
    }

    @Test
    void testAllocateSeatsShowNotFound() {
        SeatRepository srepo = mock(SeatRepository.class);
        ShowtimeRepository shrepo = mock(ShowtimeRepository.class);
        SeatService svc = new SeatService(srepo, shrepo);

        when(shrepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ApiException.class, () -> svc.allocateSeats(99L, 5));
    }
}
