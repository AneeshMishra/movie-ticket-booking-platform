package com.movie.bookingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class BookTicketsResponse {
    private Long bookingId;
    private String seatNo;
    private LocalDateTime showTime;
    private String status;
    private double price;
    private double discountedPrice;
}
