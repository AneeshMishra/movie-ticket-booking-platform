package com.movie.bookingservice.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CancelBookingsRequest {
    @NotEmpty
    private List<Long> bookingIds;
}
