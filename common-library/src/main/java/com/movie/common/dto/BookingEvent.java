package com.movie.common.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingEvent {
    private Long bookingId;
    private String status;
}
