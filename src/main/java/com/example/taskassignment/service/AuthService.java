package com.example.taskassignment.service;

import com.example.taskassignment.dto.auth.LoginRequestDto;
import com.example.taskassignment.dto.auth.RegisterRequestDto;
import com.example.taskassignment.exception.BadRequestException;
import com.example.taskassignment.model.User;
import com.example.taskassignment.repository.UserRepository;
import com.example.taskassignment.security.UserPrincipal;
import java.time.Instant;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    public User register(RegisterRequestDto dto) {
        String normalizedEmail = dto.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BadRequestException("An account with this email already exists");
        }

        Instant now = Instant.now();
        User user = User.builder()
                .name(dto.name().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(dto.password()))
                .role(dto.role())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        return userRepository.save(user);
    }

    public UserPrincipal login(LoginRequestDto dto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        dto.email().trim().toLowerCase(),
                        dto.password()));
        return (UserPrincipal) authentication.getPrincipal();
    }
}
