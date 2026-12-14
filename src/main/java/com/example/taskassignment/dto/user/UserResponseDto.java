package com.example.taskassignment.dto.user;

import com.example.taskassignment.model.enums.Role;
import java.time.Instant;

public record UserResponseDto(
        String id,
        String name,
        String email,
        Role role,
        boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
