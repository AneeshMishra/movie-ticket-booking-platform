package com.movie.notificationservice;

import com.movie.common.dto.PaymentEvent;
import com.movie.notificationservice.repository.NotificationRepository;
import com.movie.notificationservice.service.NotificationService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

public class NotificationServiceTest {
  @Test
  void testConsumePaymentEvent() {
    NotificationRepository repo = mock(NotificationRepository.class);
    NotificationService svc = new NotificationService(repo);

    PaymentEvent event = new PaymentEvent(1L, "PAID");
    svc.consumePaymentEvent(event);

    verify(repo, times(1)).save(any());
  }
}
