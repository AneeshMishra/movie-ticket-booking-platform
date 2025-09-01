package com.movie.bookingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CancelBookingResponse {
    private Long bookingId;
    private String seatNo;
    private String status;
}
