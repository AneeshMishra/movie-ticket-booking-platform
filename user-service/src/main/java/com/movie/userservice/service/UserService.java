package com.movie.userservice.service;

import com.movie.userservice.repository.UserRepository;
import com.movie.userservice.entity.User;
import com.movie.userservice.dto.*;
import com.movie.common.security.JwtTokenProvider;
import com.movie.common.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository userRepository;
  private final JwtTokenProvider jwtTokenProvider;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public User register(RegisterRequest req) {
    if (userRepository.findByEmail(req.getEmail()).isPresent()) {
      throw new ApiException("Email already registered");
    }
    User user = User.builder()
      .email(req.getEmail())
      .password(passwordEncoder.encode(req.getPassword()))
      .role(req.getRole().toUpperCase())
      .build();
    return userRepository.save(user);
  }

  public String login(LoginRequest req) {
    User user = userRepository.findByEmail(req.getEmail())
      .orElseThrow(() -> new ApiException("Invalid credentials"));
    if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
      throw new ApiException("Invalid credentials");
    }
    return jwtTokenProvider.createToken(user.getEmail(), List.of(user.getRole()));
  }
}
