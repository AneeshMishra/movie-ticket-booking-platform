package com.movie.userservice.controller;

import com.example.ticket.model.User;
import com.example.ticket.repository.UserRepository;
import com.example.ticket.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired private AuthenticationManager authManager;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private UserRepository repo;
    @Autowired private PasswordEncoder encoder;

    @PostMapping("/register")
    public Map<String,String> register(@RequestBody Map<String,String> req) {
        if (repo.findByUsername(req.get("username")).isPresent())
            return Map.of("error","exists");
        User u = User.builder().username(req.get("username"))
                .password(encoder.encode(req.get("password"))).role("ROLE_USER").build();
        repo.save(u);
        return Map.of("accessToken", jwtUtil.generateAccessToken(u.getUsername()));
    }

    @PostMapping("/login")
    public Map<String,String> login(@RequestBody Map<String,String> req) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.get("username"), req.get("password")));
        return Map.of("accessToken", jwtUtil.generateAccessToken(req.get("username")));
    }
}
