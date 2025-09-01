package com.movie.bookingservice.kafka.consumer;

import com.movie.bookingservice.dto.BookingEvent;
import com.movie.bookingservice.entity.Booking;
import com.movie.bookingservice.entity.BookingStatus;
import com.movie.common.dto.PaymentEvent;
import com.movie.common.exception.ApiException;

@Service
public class PaymentEventHandler {

    @KafkaListener(topics = "payment-events", groupId = "booking-service")
    @Transactional
    public void handlePaymentEvent(PaymentEvent event) {
        Booking booking = bookingRepository.findById(event.getBookingId())
                .orElseThrow(() -> new ApiException("Booking not found"));

        if ("PAID".equals(event.getStatus())) {
            booking.setStatus(BookingStatus.CONFIRMED);
            seatRepository.findByShowIdAndSeatNo(booking.getShowId(), booking.getSeatNo())
                    .ifPresent(seat -> {
                        seat.setBooked(true);
                        seatRepository.save(seat);
                    });
            kafkaTemplate.send("booking-events", new BookingEvent(
                    booking.getId(), booking.getUserId(), booking.getShowId(), booking.getSeatNo(), "CONFIRMED"));
        } else {
            booking.setStatus(BookingStatus.CANCELLED);
            redisTemplate.delete("lock:" + booking.getShowId() + ":" + booking.getSeatNo());
            kafkaTemplate.send("booking-events", new BookingEvent(
                    booking.getId(), booking.getUserId(), booking.getShowId(), booking.getSeatNo(), "CANCELLED"));
        }
        bookingRepository.save(booking);
    }
}
