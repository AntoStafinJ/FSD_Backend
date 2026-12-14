package com.example.taskassignment.dto.user;

import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusDto(
        @NotNull(message = "Active flag is required")
        Boolean active) {
}
