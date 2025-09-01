package com.movie.bookingservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seat {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private Long showId;
  private String seatNo;
  private boolean booked;
}
