package com.movie.bookingservice;

import com.movie.bookingservice.dto.HoldSeatRequest;
import com.movie.bookingservice.dto.ConfirmBookingRequest;
import com.movie.bookingservice.entity.*;
import com.movie.bookingservice.repository.*;
import com.movie.bookingservice.service.BookingService;
import com.movie.common.dto.BookingEvent;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BookingServiceTest {
  @Test
  void testHoldAndConfirm() {
    BookingRepository brepo = mock(BookingRepository.class);
    SeatRepository srepo = mock(SeatRepository.class);
    RedisTemplate redis = mock(RedisTemplate.class);
    KafkaTemplate kafka = mock(KafkaTemplate.class);
    BookingService svc = new BookingService(brepo, srepo, redis, kafka);

    Seat seat = Seat.builder().id(1L).showId(1L).seatNo("A1").booked(false).build();
    when(srepo.findByShowIdAndSeatNo(1L, "A1")).thenReturn(Optional.of(seat));
    when(brepo.save(Mockito.any())).thenAnswer(i -> i.getArgument(0));

    HoldSeatRequest hold = new HoldSeatRequest();
    hold.setUserId(1L); hold.setShowId(1L); hold.setSeatNo("A1");

    Booking booking = svc.holdSeat(hold);
    assertEquals("A1", booking.getSeatNo());
  }

  @Test
  void testDiscountOnThirdTicketAfternoonShow() {
    BookingRepository brepo = mock(BookingRepository.class);
    SeatRepository srepo = mock(SeatRepository.class);
    RedisTemplate redis = mock(RedisTemplate.class);
    KafkaTemplate kafka = mock(KafkaTemplate.class);
    PromotionService promo = new PromotionService();

    BookingService svc = new BookingService(brepo, srepo, redis, kafka, promo);

    Booking booking = Booking.builder()
            .id(1L).userId(1L).showId(10L).seatNo("A1")
            .status(BookingStatus.HELD).price(200.0).discountedPrice(200.0)
            .createdAt(java.time.LocalDateTime.of(2025, 9, 1, 13, 0)) // afternoon show
            .build();

    when(brepo.findById(1L)).thenReturn(Optional.of(booking));
    when(srepo.findByShowIdAndSeatNo(10L, "A1")).thenReturn(Optional.of(Seat.builder().id(1L).showId(10L).seatNo("A1").booked(false).build()));

    ConfirmBookingRequest req = new ConfirmBookingRequest();
    req.setBookingId(1L);

    Booking confirmed = svc.confirmBooking(req, 3, "PVR Koramangala", "Bangalore");

    assertTrue(confirmed.getDiscountedPrice() < confirmed.getPrice());
    verify(brepo, times(1)).save(Mockito.any());
  }

  @Test
  void testExpirePendingBookings() {
    BookingRepository brepo = mock(BookingRepository.class);
    SeatRepository srepo = mock(SeatRepository.class);
    RedisTemplate<String,String> redis = mock(RedisTemplate.class);
    KafkaTemplate<String, BookingEvent> kafka = mock(KafkaTemplate.class);

    BookingExpiryService svc = new BookingExpiryService(brepo, srepo, redis, kafka);

    Booking oldBooking = Booking.builder()
            .id(1L).userId(1L).showId(10L).seatNo("A1")
            .status(BookingStatus.HELD)
            .createdAt(LocalDateTime.now().minusMinutes(10))
            .build();

    when(brepo.findByStatusAndCreatedAtBefore(eq(BookingStatus.HELD), any())).thenReturn(List.of(oldBooking));
    when(srepo.findByShowIdAndSeatNo(10L, "A1")).thenReturn(java.util.Optional.of(
            Seat.builder().id(1L).showId(10L).seatNo("A1").booked(true).build()
    ));

    svc.expirePendingBookings();

    verify(brepo, times(1)).save(any(Booking.class));
    verify(redis, times(1)).delete("lock:10:A1");
    verify(kafka, times(1)).send(eq("booking-events"), any(BookingEvent.class));
  }

  @Test
  void testBulkCancel() {
    BookingRepository brepo = mock(BookingRepository.class);
    KafkaTemplate kafka = mock(KafkaTemplate.class);
    TheatreClient theatreClient = mock(TheatreClient.class);

    BookingService svc = new BookingService(brepo, kafka, theatreClient);

    Booking b1 = Booking.builder().id(1L).userId(1L).showId(10L)
            .seatNo("A1").status(BookingStatus.CONFIRMED).price(200).build();
    Booking b2 = Booking.builder().id(2L).userId(1L).showId(10L)
            .seatNo("A2").status(BookingStatus.CONFIRMED).price(200).build();

    when(brepo.findById(1L)).thenReturn(Optional.of(b1));
    when(brepo.findById(2L)).thenReturn(Optional.of(b2));

    CancelBookingsRequest req = new CancelBookingsRequest();
    req.setBookingIds(List.of(1L, 2L));

    List<CancelBookingResponse> responses = svc.cancelBookings(req);

    assertEquals(2, responses.size());
    verify(brepo, times(2)).save(Mockito.any());
    verify(theatreClient, times(2)).updateSeatStatus(eq(10L), any(), eq(false));
    verify(kafka, times(2)).send(eq("booking-events"), any(BookingEvent.class));
  }
}

}
