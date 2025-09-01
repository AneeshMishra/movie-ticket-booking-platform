package com.movie.paymentservice.controller;

import com.movie.paymentservice.entity.Payment;
import com.movie.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
  private final PaymentRepository paymentRepository;

  @GetMapping
  public ResponseEntity<List<Payment>> all() {
    return ResponseEntity.ok(paymentRepository.findAll());
  }
}
