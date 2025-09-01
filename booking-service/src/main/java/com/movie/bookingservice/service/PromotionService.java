package com.movie.bookingservice.service;

import com.movie.bookingservice.entity.Booking;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
public class PromotionService {

    // Example: Apply city/theatre-based offers (extend later via config or DB)
    private final List<String> eligibleCities = List.of("Bangalore", "Mumbai");
    private final List<String> eligibleTheatres = List.of("PVR Koramangala", "INOX Phoenix");

    public double applyDiscounts(Booking booking, int ticketCount, String theatreName, String city) {
        double finalPrice = booking.getPrice();

        // 50% off on 3rd ticket
        if (ticketCount == 3) {
            finalPrice = finalPrice * 0.5;
        }

        // 20% discount on afternoon shows (12–16)
        LocalTime showTime = booking.getCreatedAt().toLocalTime();
        if (showTime.isAfter(LocalTime.NOON) && showTime.isBefore(LocalTime.of(16, 0))) {
            finalPrice = finalPrice * 0.8;
        }

        // City/Theatre eligibility check
        if (!eligibleCities.contains(city) || !eligibleTheatres.contains(theatreName)) {
            return booking.getPrice(); // no discount
        }

        return finalPrice;
    }
}
