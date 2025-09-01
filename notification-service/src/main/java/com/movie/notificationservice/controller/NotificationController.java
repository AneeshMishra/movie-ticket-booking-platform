package com.movie.notificationservice.controller;

import com.movie.notificationservice.entity.Notification;
import com.movie.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
  private final NotificationRepository notificationRepository;

  @GetMapping
  public ResponseEntity<List<Notification>> all() {
    return ResponseEntity.ok(notificationRepository.findAll());
  }
}
