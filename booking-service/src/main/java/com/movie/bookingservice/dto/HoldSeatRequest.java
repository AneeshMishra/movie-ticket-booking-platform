package com.movie.bookingservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HoldSeatRequest {
  @NotNull private Long userId;
  @NotNull private Long showId;
  @NotNull private String seatNo;
}
