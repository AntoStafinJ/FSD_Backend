package com.example.taskassignment.dto.task;

import jakarta.validation.constraints.NotBlank;

public record AssignTaskRequestDto(
        @NotBlank(message = "Assigned member userId is required")
        String assignedToUserId) {
}
