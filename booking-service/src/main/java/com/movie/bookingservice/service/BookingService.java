package com.movie.bookingservice.service;

import com.movie.bookingservice.client.TheatreClient;
import com.movie.bookingservice.entity.*;
import com.movie.bookingservice.repository.*;
import com.movie.bookingservice.dto.*;
import com.movie.common.dto.BookingEvent;
import com.movie.common.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class BookingService {
  private final BookingRepository bookingRepository;
  private final SeatRepository seatRepository;
  private final PromotionService promotionService;
  private final RedisTemplate<String, String> redisTemplate;
  private final KafkaTemplate<String, BookingEvent> kafkaTemplate;
  private final TheatreClient theatreClient;

    public BookingService(BookingRepository bookingRepository, SeatRepository seatRepository, PromotionService promotionService, RedisTemplate<String, String> redisTemplate, KafkaTemplate<String, BookingEvent> kafkaTemplate, TheatreClient theatreClient) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.promotionService = promotionService;
        this.redisTemplate = redisTemplate;
        this.kafkaTemplate = kafkaTemplate;
        this.theatreClient = theatreClient;
    }

    public Booking holdSeat(HoldSeatRequest req) {
    Seat seat = seatRepository.findByShowIdAndSeatNo(req.getShowId(), req.getSeatNo())
      .orElseThrow(() -> new ApiException("Seat not found"));
    if (seat.isBooked()) {
      throw new ApiException("Seat already booked");
    }
    Booking booking = Booking.builder()
      .userId(req.getUserId())
      .showId(req.getShowId())
      .seatNo(req.getSeatNo())
      .status(BookingStatus.HELD)
      .createdAt(LocalDateTime.now())
      .build();
    booking = bookingRepository.save(booking);

    redisTemplate.opsForValue().set("hold:" + booking.getId(), "HELD", 5, TimeUnit.MINUTES);
    return booking;
  }


  @Transactional
  public List<ConfirmBookingResponse> confirmBooking(ConfirmBookingRequest req) {
    if (!req.isPaymentSuccess()) {
      // rollback manually (delete locks)
      req.getSeatNos().forEach(seatNo ->
              redisTemplate.delete("lock:" + req.getShowId() + ":" + seatNo)
      );
      throw new ApiException("Payment failed. Seats released.");
    }

    List<ConfirmBookingResponse> responses = new ArrayList<>();

    for (String seatNo : req.getSeatNos()) {
      // check availability from theatre-service
      List<SeatResponse> seats = theatreClient.listSeats(req.getShowId());
      SeatResponse seat = seats.stream()
              .filter(s -> s.getSeatNo().equals(seatNo))
              .findFirst()
              .orElseThrow(() -> new ApiException("Seat not found"));

      if (!seat.isAvailable()) {
        throw new ApiException("Seat " + seatNo + " not available");
      }
      String lockKey = "lock:" + req.getShowId() + ":" + seatNo;
      String lockedBy = redisTemplate.opsForValue().get(lockKey);

      if (lockedBy == null || !lockedBy.equals(req.getUserId().toString())) {
        throw new ApiException("Seat " + seatNo + " is not locked by this user");
      }

      Seat seat = seatRepository.findByShowIdAndSeatNo(req.getShowId(), seatNo)
              .orElseThrow(() -> new ApiException("Seat " + seatNo + " not found"));

      if (seat.isBooked()) {
        throw new ApiException("Seat " + seatNo + " already booked");
      }

      Booking booking = Booking.builder()
              .userId(req.getUserId())
              .showId(req.getShowId())
              .seatNo(seatNo)
              .price(200.0)
              .discountedPrice(200.0)
              .status(BookingStatus.CONFIRMED)
              .createdAt(LocalDateTime.now())
              .build();
      // Apply promotions
      double finalPrice = promotionService.applyDiscounts(booking, 1, "theatreName", "city");
      booking.setDiscountedPrice(finalPrice);

      booking = bookingRepository.save(booking);

      seat.setBooked(true);
      seatRepository.save(seat);
      // mark seat booked in theatre-service
      theatreClient.updateSeatStatus(req.getShowId(), seatNo, true);

      kafkaTemplate.send("booking-events", new BookingEvent(booking.getId(), "CONFIRMED"));

      // remove lock
      redisTemplate.delete(lockKey);

      responses.add(new ConfirmBookingResponse(
              booking.getId(),
              seatNo,
              booking.getStatus().name(),
              booking.getDiscountedPrice()
      ));
    }
    return responses;
  }

  public List<BookTicketsResponse> bookTickets(BookTicketsRequest req, String theatreName, String city,LocalDateTime showTime) {
    List<BookTicketsResponse> responses = new ArrayList<>();
    int ticketCount = 0;

    for (String seatNo : req.getSeatNos()) {
      // check availability from theatre-service
      List<SeatResponse> seats = theatreClient.listSeats(req.getShowId());
      SeatResponse seat = seats.stream()
              .filter(s -> s.getSeatNo().equals(seatNo))
              .findFirst()
              .orElseThrow(() -> new ApiException("Seat not found"));

      if (!seat.isAvailable()) {
        throw new ApiException("Seat " + seatNo + " not available");
      }
      ticketCount++;
      Seat seat = seatRepository.findByShowIdAndSeatNo(req.getShowId(), seatNo)
              .orElseThrow(() -> new ApiException("Seat " + seatNo + " not found"));
      if (seat.isBooked()) {
        throw new ApiException("Seat " + seatNo + " already booked");
      }

      Booking booking = Booking.builder()
              .userId(req.getUserId())
              .showId(req.getShowId())
              .seatNo(seatNo)
              .showTime(showTime)
              .status(BookingStatus.CONFIRMED)
              .price(200.0)
              .createdAt(LocalDateTime.now())
              .build();

      double discountedPrice = promotionService.applyDiscounts(booking, ticketCount, theatreName, city);
      booking.setDiscountedPrice(discountedPrice);

      booking = bookingRepository.save(booking);
// mark seat booked in theatre-service
      theatreClient.updateSeatStatus(req.getShowId(), seatNo, true);

      seat.setBooked(true);
      seatRepository.save(seat);

      kafkaTemplate.send("booking-events", new BookingEvent(booking.getId(), "CONFIRMED"));

      responses.add(new BookTicketsResponse(
              booking.getId(),
              seatNo,
              showTime,
              booking.getStatus().name(),
              booking.getPrice(),
              booking.getDiscountedPrice()
      ));
    }
    return responses;
  }

  @Transactional
  public Booking initiateBooking(Long userId, Long showId, String seatNo) {
    String lockKey = "lock:" + showId + ":" + seatNo;
    String lockedBy = redisTemplate.opsForValue().get(lockKey);

    if (lockedBy == null || !lockedBy.equals(userId.toString())) {
      throw new ApiException("Seat not locked by this user");
    }

    Seat seat = seatRepository.findByShowIdAndSeatNo(showId, seatNo)
            .orElseThrow(() -> new ApiException("Seat not found"));

    if (seat.isBooked()) {
      throw new ApiException("Seat already booked");
    }

    Booking booking = Booking.builder()
            .userId(userId)
            .showId(showId)
            .seatNo(seatNo)
            .price(200.0)
            .discountedPrice(200.0)
            .status(BookingStatus.HELD)
            .createdAt(LocalDateTime.now())
            .build();

    booking = bookingRepository.save(booking);

    // publish PENDING booking event
    kafkaTemplate.send("booking-events", new BookingEvent(
            booking.getId(), userId, showId, seatNo, "PENDING"));

    return booking;
  }
  // Runs every 1 minute, cancels expired bookings
  @Scheduled(fixedRate = 60000)
  public void expirePendingBookings() {
    LocalDateTime cutoff = LocalDateTime.now().minusMinutes(5);
    List<Booking> expired = bookingRepository.findAll().stream()
            .filter(b -> b.getStatus() == BookingStatus.HELD && b.getCreatedAt().isBefore(cutoff))
            .toList();

    for (Booking booking : expired) {
      booking.setStatus(BookingStatus.CANCELLED);
      bookingRepository.save(booking);

      seatRepository.findByShowIdAndSeatNo(booking.getShowId(), booking.getSeatNo())
              .ifPresent(seat -> {
                seat.setBooked(false);
                seatRepository.save(seat);
              });

      // clean redis lock if still exists
      redisTemplate.delete("lock:" + booking.getShowId() + ":" + booking.getSeatNo());

      kafkaTemplate.send("booking-events", new BookingEvent(
              booking.getId(), booking.getUserId(), booking.getShowId(), booking.getSeatNo(), "CANCELLED"));
    }
  }
  @Transactional
  public List<CancelBookingResponse> cancelBookings(CancelBookingsRequest req) {
    List<CancelBookingResponse> responses = new ArrayList<>();

    for (Long bookingId : req.getBookingIds()) {
      Booking booking = bookingRepository.findById(bookingId)
              .orElseThrow(() -> new ApiException("Booking not found: " + bookingId));

      if (booking.getStatus() == BookingStatus.CANCELLED) {
        continue; // skip already cancelled
      }

      // mark booking as cancelled
      booking.setStatus(BookingStatus.CANCELLED);
      bookingRepository.save(booking);

      // mark seat free in theatre-service
      theatreClient.updateSeatStatus(booking.getShowId(), booking.getSeatNo(), false);

      // publish cancellation event
      kafkaTemplate.send("booking-events",
              new BookingEvent(booking.getId(), booking.getUserId(),
                      booking.getShowId(), booking.getSeatNo(), "CANCELLED"));

      responses.add(new CancelBookingResponse(
              booking.getId(), booking.getSeatNo(), booking.getStatus().name()
      ));
    }
    return responses;
  }
}
