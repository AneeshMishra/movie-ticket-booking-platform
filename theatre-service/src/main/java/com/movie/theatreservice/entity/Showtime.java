package com.movie.theatreservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Showtime {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String movie;
    private LocalDateTime startTime;

    @ManyToOne
    @JoinColumn(name = "theatre_id")
    private Theatre theatre;
}
