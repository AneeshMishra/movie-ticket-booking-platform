package com.movie.userservice.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {
  @Email @NotBlank
  private String email;

  @NotBlank
  private String password;

  @NotBlank
  private String role;
}
