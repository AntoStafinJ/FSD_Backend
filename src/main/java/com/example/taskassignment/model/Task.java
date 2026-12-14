package com.example.taskassignment.model;

import com.example.taskassignment.model.enums.TaskPriority;
import com.example.taskassignment.model.enums.TaskStatus;
import java.time.Instant;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tasks")
public class Task {

    @Id
    private String id;

    @Indexed(unique = true)
    private String taskNo;

    private String title;

    private String description;

    @Builder.Default
    private TaskStatus status = TaskStatus.TODO;

    @Builder.Default
    private TaskPriority priority = TaskPriority.MEDIUM;

    private LocalDate assignmentDate;

    private LocalDate deadline;

    @Builder.Default
    private int progressPercentage = 0;

    private String progressNote;

    private TaskActor createdBy;

    private TaskActor assignedTo;

    private Instant createdAt;

    private Instant updatedAt;
}
