package com.movie.bookingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ConfirmBookingResponse {
    private Long bookingId;
    private String seatNo;
    private String status;
    private double price;
}
