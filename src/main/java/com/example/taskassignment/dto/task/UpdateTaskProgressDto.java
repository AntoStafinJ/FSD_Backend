package com.example.taskassignment.dto.task;

import com.example.taskassignment.model.enums.TaskStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record UpdateTaskProgressDto(
        TaskStatus status,

        @Min(value = 0, message = "Progress percentage must be at least 0")
        @Max(value = 100, message = "Progress percentage must not exceed 100")
        Integer progressPercentage,

        @Size(max = 500, message = "Progress note must not exceed 500 characters")
        String progressNote) {
}
