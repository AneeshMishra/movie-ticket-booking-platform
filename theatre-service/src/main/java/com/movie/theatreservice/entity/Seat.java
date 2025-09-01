package com.movie.theatreservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String seatNo;
    private boolean booked;

    @ManyToOne
    @JoinColumn(name = "showtime_id")
    private Showtime showtime;
}
