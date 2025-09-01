package com.movie.paymentservice.service;

import com.movie.paymentservice.entity.Payment;
import com.movie.paymentservice.repository.PaymentRepository;
import com.movie.common.dto.BookingEvent;
import com.movie.common.dto.PaymentEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {
  private final PaymentRepository paymentRepository;
  private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;


  @KafkaListener(topics = "booking-events", groupId = "payment-service")
  public void handleBookingEvent(BookingEvent event) {
    if (!"PENDING".equals(event.getStatus())) return;

    // simulate payment
    boolean success = Math.random() > 0.3; // 70% chance success

    Payment payment = Payment.builder()
            .bookingId(event.getBookingId())
            .amount(200.0)
            .status(success ? "SUCCESS" : "FAILED")
            .createdAt(LocalDateTime.now())
            .build();
    paymentRepository.save(payment);

    kafkaTemplate.send("payment-events", new PaymentEvent(
            event.getBookingId(), success ? "PAID" : "FAILED"));
  }
}
