package com.example.taskassignment.service;

import com.example.taskassignment.repository.TaskRepository;
import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class TaskNumberService {

    private final TaskRepository taskRepository;
    private final AtomicLong sequenceOffset = new AtomicLong(0);

    public TaskNumberService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public String nextTaskNumber() {
        String prefix = "TSK-" + Year.now().getValue() + "-";
        long baseCount = taskRepository.countByTaskNoStartingWith(prefix);
        long candidate = baseCount + sequenceOffset.incrementAndGet();
        String taskNo = prefix + String.format("%06d", candidate);
        while (taskRepository.findByTaskNo(taskNo).isPresent()) {
            candidate = baseCount + sequenceOffset.incrementAndGet();
            taskNo = prefix + String.format("%06d", candidate);
        }
        return taskNo;
    }
}
