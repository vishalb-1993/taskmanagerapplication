package com.example.taskmanagerapplication.sender;

import com.example.taskmanagerapplication.model.Task;

public interface TaskQueueSender {
    /**
     * Attempts to send a task for immediate processing.
     * @param task The Task entity to send.
     * @return boolean True if sent successfully, False otherwise.
     */
    boolean sendForProcessing(Task task);
}
