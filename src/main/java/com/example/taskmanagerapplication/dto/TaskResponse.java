package com.example.taskmanagerapplication.dto;

import com.example.taskmanagerapplication.model.TaskStatus;

public class TaskResponse {
    private Long id;
    private String title;
    private TaskStatus status;

    public TaskResponse() {}

    public TaskResponse(Long id, String title, TaskStatus status) {
        this.id = id;
        this.title = title;
        this.status = status;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public TaskStatus getStatus() {
        return status;
    }
    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
