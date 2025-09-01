package com.movie.bookingservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private Long userId;
  private Long showId;
  private LocalDateTime shoTime;
  private String seatNo;
  private double price;
  private double discountedPrice;
  @Enumerated(EnumType.STRING)
  private BookingStatus status;
  private LocalDateTime createdAt;
}
