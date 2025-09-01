package com.movie.paymentservice;

import com.movie.common.dto.BookingEvent;
import com.movie.common.dto.PaymentEvent;
import com.movie.paymentservice.entity.Payment;
import com.movie.paymentservice.repository.PaymentRepository;
import com.movie.paymentservice.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.Mockito.*;

public class PaymentServiceTest {
  @Test
  void testConsumeBookingEvent() {
    PaymentRepository repo = mock(PaymentRepository.class);
    KafkaTemplate kafka = mock(KafkaTemplate.class);
    PaymentService svc = new PaymentService(repo, kafka);

    BookingEvent event = new BookingEvent(1L, "CONFIRMED");
    svc.consumeBookingEvent(event);

    verify(repo, times(1)).save(any(Payment.class));
    verify(kafka, times(1)).send(eq("payment-events"), any(PaymentEvent.class));
  }
}
