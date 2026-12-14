package com.example.taskassignment.controller;

import com.example.taskassignment.dto.common.ApiResponse;
import com.example.taskassignment.dto.common.PageResponseDto;
import com.example.taskassignment.dto.task.AssignTaskRequestDto;
import com.example.taskassignment.dto.task.CreateTaskRequestDto;
import com.example.taskassignment.dto.task.TaskResponseDto;
import com.example.taskassignment.dto.task.UpdateTaskProgressDto;
import com.example.taskassignment.dto.task.UpdateTaskRequestDto;
import com.example.taskassignment.model.enums.TaskStatus;
import com.example.taskassignment.security.UserPrincipal;
import com.example.taskassignment.service.TaskService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
@SecurityRequirement(name = "csrfToken")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<TaskResponseDto>> createTask(
            @Valid @RequestBody CreateTaskRequestDto dto,
            @AuthenticationPrincipal UserPrincipal caller) {
        TaskResponseDto created = taskService.createTask(dto, caller);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Task created and assigned successfully", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponseDto<TaskResponseDto>>> listTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "deadline") String sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction,
            @AuthenticationPrincipal UserPrincipal caller) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        return ResponseEntity.ok(ApiResponse.success("Tasks fetched", taskService.listTasks(status, pageable, caller)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponseDto>> getTaskById(
            @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.ok(ApiResponse.success("Task fetched", taskService.getTaskById(id, caller)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<TaskResponseDto>> updateTask(
            @PathVariable String id,
            @Valid @RequestBody UpdateTaskRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Task updated", taskService.updateTask(id, dto)));
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<TaskResponseDto>> assignTask(
            @PathVariable String id,
            @Valid @RequestBody AssignTaskRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Task assigned", taskService.assignTask(id, dto)));
    }

    @PatchMapping("/{id}/progress")
    @PreAuthorize("hasAnyRole('MANAGER', 'MEMBER')")
    public ResponseEntity<ApiResponse<TaskResponseDto>> updateProgress(
            @PathVariable String id,
            @Valid @RequestBody UpdateTaskProgressDto dto,
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.ok(ApiResponse.success("Task progress updated", taskService.updateProgress(id, dto, caller)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable String id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(ApiResponse.success("Task deleted", null));
    }
}
