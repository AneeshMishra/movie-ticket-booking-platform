package com.movie.common.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class UserDTO {
    private Long id;
    @Email
    private String email;
    @NotBlank
    private String role;
}
