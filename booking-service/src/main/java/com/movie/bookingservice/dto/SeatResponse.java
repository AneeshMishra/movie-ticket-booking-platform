package com.movie.bookingservice.dto;

import lombok.Data;

@Data
public class SeatResponse {
    private String seatNo;
    private boolean available;
    private boolean locked;
}
