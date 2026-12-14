package com.example.taskassignment.mapper;

import com.example.taskassignment.dto.common.PageResponseDto;
import com.example.taskassignment.dto.task.TaskActorDto;
import com.example.taskassignment.dto.task.TaskResponseDto;
import com.example.taskassignment.dto.user.UserResponseDto;
import com.example.taskassignment.model.Task;
import com.example.taskassignment.model.TaskActor;
import com.example.taskassignment.model.User;
import java.util.List;
import org.springframework.data.domain.Page;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserResponseDto user(User user) {
        if (user == null) {
            return null;
        }
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }

    public static TaskActorDto actor(TaskActor actor) {
        if (actor == null) {
            return null;
        }
        return new TaskActorDto(actor.getUserId(), actor.getName(), actor.getEmail());
    }

    public static TaskResponseDto task(Task task) {
        if (task == null) {
            return null;
        }
        return new TaskResponseDto(
                task.getId(),
                task.getTaskNo(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getAssignmentDate(),
                task.getDeadline(),
                task.getProgressPercentage(),
                task.getProgressNote(),
                actor(task.getCreatedBy()),
                actor(task.getAssignedTo()),
                task.getCreatedAt(),
                task.getUpdatedAt());
    }

    public static <T> PageResponseDto<T> page(Page<?> page, List<T> items) {
        return new PageResponseDto<>(
                items,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast());
    }
}
