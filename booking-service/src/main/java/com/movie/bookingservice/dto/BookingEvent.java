package com.movie.bookingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BookingEvent {
    private Long bookingId;
    private Long userId;
    private Long showId;
    private String seatNo;
    private String status; // PENDING, CONFIRMED, CANCELLED
}
