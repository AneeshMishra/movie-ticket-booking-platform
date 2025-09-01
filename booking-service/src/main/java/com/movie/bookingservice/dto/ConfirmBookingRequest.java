package com.movie.bookingservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ConfirmBookingRequest {
  @NotNull private Long bookingId;
  @NotNull private Long userId;
  @NotNull private Long showId;
  @NotNull private List<String> seatNos;// supports bulk booking
  @NotNull private boolean paymentSuccess;

}
