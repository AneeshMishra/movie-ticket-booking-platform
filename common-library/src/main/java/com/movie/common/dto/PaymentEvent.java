package com.movie.common.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentEvent {
    private Long bookingId;
    private String status;
}
