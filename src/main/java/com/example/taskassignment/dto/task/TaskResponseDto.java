package com.example.taskassignment.dto.task;

import com.example.taskassignment.model.enums.TaskPriority;
import com.example.taskassignment.model.enums.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;

public record TaskResponseDto(
        String id,
        String taskNo,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate assignmentDate,
        LocalDate deadline,
        int progressPercentage,
        String progressNote,
        TaskActorDto createdBy,
        TaskActorDto assignedTo,
        Instant createdAt,
        Instant updatedAt) {
}
