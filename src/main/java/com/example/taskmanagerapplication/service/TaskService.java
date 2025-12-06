package com.example.taskmanagerapplication.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.taskmanagerapplication.dto.TaskRequest;
import com.example.taskmanagerapplication.dto.TaskResponse;
import com.example.taskmanagerapplication.model.Task;
import com.example.taskmanagerapplication.model.TaskStatus;
import com.example.taskmanagerapplication.repository.TaskRepository;
import com.example.taskmanagerapplication.sender.TaskQueueSender;

@Service
public class TaskService {
    private final Logger logger = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository repository;
    private final TaskQueueSender queueSender;

    public TaskService(TaskRepository repository, TaskQueueSender queueSender) {
        this.repository = repository;
        this.queueSender = queueSender;
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        Task task = new Task(request.getTitle());
        Task saved = repository.save(task);
        boolean sent;
        try {
            sent = queueSender.sendForProcessing(saved);
        } catch (Exception ex) {
            logger.error("Exception while sending task to queue, marking as pending (DLQ): {}", ex.getMessage(), ex);
            sent = false;
        }

        if (sent) {
            saved.setStatus(TaskStatus.PROCESSED);
            repository.save(saved);
        } else {
            logger.warn("Task (id={}) not sent to queue; leaving status as PENDING (DLQ simulation)", saved.getId());
        }

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listTasks() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private TaskResponse mapToResponse(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getStatus());
    }
}
