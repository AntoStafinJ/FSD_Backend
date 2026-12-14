package com.example.taskassignment.dto.task;

import com.example.taskassignment.model.enums.TaskPriority;
import com.example.taskassignment.model.enums.TaskStatus;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateTaskRequestDto(
        @Size(min = 2, max = 150, message = "Title must be between 2 and 150 characters")
        String title,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        TaskPriority priority,

        TaskStatus status,

        LocalDate assignmentDate,

        LocalDate deadline,

        String assignedToUserId) {
}
