package com.example.taskassignment.repository;

import com.example.taskassignment.model.Task;
import com.example.taskassignment.model.enums.TaskStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TaskRepository extends MongoRepository<Task, String> {

    Optional<Task> findByTaskNo(String taskNo);

    Page<Task> findByAssignedToUserId(String userId, Pageable pageable);

    Page<Task> findByAssignedToUserIdAndStatus(String userId, TaskStatus status, Pageable pageable);

    Page<Task> findByStatus(TaskStatus status, Pageable pageable);

    long countByTaskNoStartingWith(String prefix);
}
