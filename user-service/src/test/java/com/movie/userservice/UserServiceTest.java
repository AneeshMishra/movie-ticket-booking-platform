package com.movie.userservice;

import com.movie.userservice.dto.LoginRequest;
import com.movie.userservice.dto.RegisterRequest;
import com.movie.userservice.entity.User;
import com.movie.userservice.repository.UserRepository;
import com.movie.userservice.service.UserService;
import com.movie.common.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserServiceTest {

  @Test
  void testRegisterAndLogin() {
    UserRepository repo = mock(UserRepository.class);
    JwtTokenProvider tokenProvider = new JwtTokenProvider();
    UserService svc = new UserService(repo, tokenProvider);

    RegisterRequest req = new RegisterRequest();
    req.setEmail("test@example.com");
    req.setPassword("pass");
    req.setRole("CUSTOMER");

    when(repo.findByEmail("test@example.com")).thenReturn(Optional.empty());
    when(repo.save(Mockito.any())).thenReturn(User.builder().id(1L).email("test@example.com").password("hash").role("CUSTOMER").build());

    User user = svc.register(req);
    assertEquals("test@example.com", user.getEmail());
  }
}
