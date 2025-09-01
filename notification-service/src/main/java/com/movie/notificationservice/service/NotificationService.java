package com.movie.notificationservice.service;

import com.movie.notificationservice.entity.Notification;
import com.movie.notificationservice.repository.NotificationRepository;
import com.movie.common.dto.PaymentEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationService {
  private final NotificationRepository notificationRepository;

  @KafkaListener(topics = "payment-events", groupId = "notification-group")
  public void consumePaymentEvent(PaymentEvent event) {
    String msg = "Booking " + event.getBookingId() + " has been " + event.getStatus();
    Notification notif = Notification.builder()
      .bookingId(event.getBookingId())
      .message(msg)
      .createdAt(LocalDateTime.now())
      .build();
    notificationRepository.save(notif);
    System.out.println("📧 Sent notification: " + msg);
  }
}
