package com.example.taskassignment.service;

import com.example.taskassignment.dto.common.PageResponseDto;
import com.example.taskassignment.dto.task.AssignTaskRequestDto;
import com.example.taskassignment.dto.task.CreateTaskRequestDto;
import com.example.taskassignment.dto.task.TaskResponseDto;
import com.example.taskassignment.dto.task.UpdateTaskProgressDto;
import com.example.taskassignment.dto.task.UpdateTaskRequestDto;
import com.example.taskassignment.exception.BadRequestException;
import com.example.taskassignment.exception.ForbiddenException;
import com.example.taskassignment.exception.ResourceNotFoundException;
import com.example.taskassignment.mapper.DtoMapper;
import com.example.taskassignment.model.Task;
import com.example.taskassignment.model.TaskActor;
import com.example.taskassignment.model.User;
import com.example.taskassignment.model.enums.Role;
import com.example.taskassignment.model.enums.TaskPriority;
import com.example.taskassignment.model.enums.TaskStatus;
import com.example.taskassignment.repository.TaskRepository;
import com.example.taskassignment.repository.UserRepository;
import com.example.taskassignment.security.UserPrincipal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskNumberService taskNumberService;

    public TaskService(TaskRepository taskRepository,
                       UserRepository userRepository,
                       TaskNumberService taskNumberService) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskNumberService = taskNumberService;
    }

    public TaskResponseDto createTask(CreateTaskRequestDto dto, UserPrincipal caller) {
        validateDates(dto.assignmentDate(), dto.deadline());
        User assignee = validateAndLoadMember(dto.assignedToUserId());

        Instant now = Instant.now();
        Task task = Task.builder()
                .taskNo(taskNumberService.nextTaskNumber())
                .title(dto.title().trim())
                .description(dto.description() != null ? dto.description().trim() : null)
                .status(TaskStatus.TODO)
                .priority(dto.priority() != null ? dto.priority() : TaskPriority.MEDIUM)
                .assignmentDate(dto.assignmentDate())
                .deadline(dto.deadline())
                .progressPercentage(0)
                .createdBy(toActor(caller.getUser()))
                .assignedTo(toActor(assignee))
                .createdAt(now)
                .updatedAt(now)
                .build();

        return DtoMapper.task(taskRepository.save(task));
    }

    public PageResponseDto<TaskResponseDto> listTasks(TaskStatus status, Pageable pageable, UserPrincipal caller) {
        Page<Task> page;
        if (caller.getRole() == Role.MANAGER) {
            page = (status != null)
                    ? taskRepository.findByStatus(status, pageable)
                    : taskRepository.findAll(pageable);
        } else {
            page = (status != null)
                    ? taskRepository.findByAssignedToUserIdAndStatus(caller.getId(), status, pageable)
                    : taskRepository.findByAssignedToUserId(caller.getId(), pageable);
        }
        List<TaskResponseDto> items = page.getContent().stream()
                .map(DtoMapper::task)
                .toList();
        return DtoMapper.page(page, items);
    }

    public TaskResponseDto getTaskById(String id, UserPrincipal caller) {
        Task task = findTaskOrThrow(id);
        if (caller.getRole() == Role.MEMBER && !isAssignedTo(task, caller.getId())) {
            throw new ForbiddenException("You can only view tasks assigned to you");
        }
        return DtoMapper.task(task);
    }

    public TaskResponseDto updateTask(String id, UpdateTaskRequestDto dto) {
        Task task = findTaskOrThrow(id);

        LocalDate newAssignmentDate = dto.assignmentDate() != null ? dto.assignmentDate() : task.getAssignmentDate();
        LocalDate newDeadline = dto.deadline() != null ? dto.deadline() : task.getDeadline();
        validateDates(newAssignmentDate, newDeadline);

        if (dto.title() != null) {
            if (dto.title().isBlank()) {
                throw new BadRequestException("Task title cannot be blank");
            }
            task.setTitle(dto.title().trim());
        }
        if (dto.description() != null) {
            task.setDescription(dto.description().trim());
        }
        if (dto.priority() != null) {
            task.setPriority(dto.priority());
        }
        if (dto.status() != null) {
            task.setStatus(dto.status());
            if (dto.status() == TaskStatus.COMPLETED) {
                task.setProgressPercentage(100);
            }
        }
        task.setAssignmentDate(newAssignmentDate);
        task.setDeadline(newDeadline);

        if (dto.assignedToUserId() != null && !dto.assignedToUserId().isBlank()) {
            User assignee = validateAndLoadMember(dto.assignedToUserId());
            task.setAssignedTo(toActor(assignee));
        }

        task.setUpdatedAt(Instant.now());
        return DtoMapper.task(taskRepository.save(task));
    }

    public TaskResponseDto assignTask(String id, AssignTaskRequestDto dto) {
        Task task = findTaskOrThrow(id);
        User assignee = validateAndLoadMember(dto.assignedToUserId());
        task.setAssignedTo(toActor(assignee));
        task.setUpdatedAt(Instant.now());
        return DtoMapper.task(taskRepository.save(task));
    }

    public TaskResponseDto updateProgress(String id, UpdateTaskProgressDto dto, UserPrincipal caller) {
        Task task = findTaskOrThrow(id);
        if (caller.getRole() == Role.MEMBER && !isAssignedTo(task, caller.getId())) {
            throw new ForbiddenException("You can only update progress on tasks assigned to you");
        }

        if (dto.status() != null) {
            task.setStatus(dto.status());
            if (dto.status() == TaskStatus.COMPLETED && dto.progressPercentage() == null) {
                task.setProgressPercentage(100);
            } else if (dto.status() == TaskStatus.TODO && dto.progressPercentage() == null) {
                task.setProgressPercentage(0);
            }
        }
        if (dto.progressPercentage() != null) {
            task.setProgressPercentage(dto.progressPercentage());
            if (dto.progressPercentage() == 100 && dto.status() == null) {
                task.setStatus(TaskStatus.COMPLETED);
            } else if (dto.progressPercentage() > 0 && dto.progressPercentage() < 100 && dto.status() == null) {
                task.setStatus(TaskStatus.IN_PROGRESS);
            }
        }
        if (dto.progressNote() != null) {
            task.setProgressNote(dto.progressNote().trim());
        }

        task.setUpdatedAt(Instant.now());
        return DtoMapper.task(taskRepository.save(task));
    }

    public void deleteTask(String id) {
        Task task = findTaskOrThrow(id);
        taskRepository.delete(task);
    }

    private void validateDates(LocalDate assignmentDate, LocalDate deadline) {
        if (assignmentDate == null || deadline == null) {
            throw new BadRequestException("Assignment date and deadline are required");
        }
        if (deadline.isBefore(assignmentDate)) {
            throw new BadRequestException("Task deadline must not be earlier than its assignment date");
        }
    }

    private User validateAndLoadMember(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignee user not found with id: " + userId));
        if (!user.isActive()) {
            throw new BadRequestException("Cannot assign task to an inactive user");
        }
        if (user.getRole() != Role.MEMBER) {
            throw new BadRequestException("Tasks can only be assigned to users with role MEMBER");
        }
        return user;
    }

    private Task findTaskOrThrow(String id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    private boolean isAssignedTo(Task task, String userId) {
        return task.getAssignedTo() != null && userId.equals(task.getAssignedTo().getUserId());
    }

    private TaskActor toActor(User user) {
        return TaskActor.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .build();
    }
}
