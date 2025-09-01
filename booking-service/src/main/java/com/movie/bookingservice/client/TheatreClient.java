package com.movie.bookingservice.client;

import com.movie.bookingservice.dto.SeatResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "theatre-service", url = "http://theatre-service:8082/api/theatres/shows")
public interface TheatreClient {

    @GetMapping("/{showId}/seats")
    List<SeatResponse> listSeats(@PathVariable Long showId);

    @PutMapping("/{showId}/seats/{seatNo}/status")
    SeatResponse updateSeatStatus(@PathVariable Long showId,
                                  @PathVariable String seatNo,
                                  @RequestParam boolean booked);
}
