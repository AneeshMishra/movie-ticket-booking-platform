package com.movie.bookingservice.controller;

import com.movie.bookingservice.service.BookingService;
import com.movie.bookingservice.entity.Booking;
import com.movie.bookingservice.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
  private final BookingService bookingService;

  @PostMapping("/hold")
  public ResponseEntity<Booking> hold(@Valid @RequestBody HoldSeatRequest req) {
    return ResponseEntity.ok(bookingService.holdSeat(req));
  }

  @PostMapping("/confirm")
  public ResponseEntity<List<ConfirmBookingResponse>> confirmBooking(
          @Valid @RequestBody ConfirmBookingRequest req) {
    return ResponseEntity.ok(bookingService.confirmBooking(req));
  }
  @PostMapping("/cancel")
  public ResponseEntity<List<CancelBookingResponse>> cancelBookings(
          @Valid @RequestBody CancelBookingsRequest req) {
    return ResponseEntity.ok(bookingService.cancelBookings(req));
  }

  @PostMapping("/book")
  public ResponseEntity<List<BookTicketsResponse>> bookTickets(
          @Valid @RequestBody BookTicketsRequest req,
          @RequestParam String theatreName,
          @RequestParam String city,
          @RequestParam String showTime
  ) {
    return ResponseEntity.ok(bookingService.bookTickets(req, theatreName, city, LocalDateTime.parse(showTime)));
  }

  @PostMapping("/initiate")
  public ResponseEntity<Booking> initiateBooking(
          @RequestParam Long userId,
          @RequestParam Long showId,
          @RequestParam String seatNo) {
    return ResponseEntity.ok(bookingService.initiateBooking(userId, showId, seatNo));
  }



}
