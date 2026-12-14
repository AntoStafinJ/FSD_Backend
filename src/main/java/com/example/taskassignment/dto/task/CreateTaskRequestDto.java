package com.example.taskassignment.dto.task;

import com.example.taskassignment.model.enums.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateTaskRequestDto(
        @NotBlank(message = "Task title is required")
        @Size(min = 2, max = 150, message = "Title must be between 2 and 150 characters")
        String title,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        TaskPriority priority,

        @NotNull(message = "Assignment date is required")
        LocalDate assignmentDate,

        @NotNull(message = "Deadline is required")
        LocalDate deadline,

        @NotBlank(message = "Assigned member userId is required")
        String assignedToUserId) {
}
