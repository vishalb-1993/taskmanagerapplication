package com.example.taskmanagerapplication.sender;

import java.util.Random;

import org.springframework.stereotype.Component;

import com.example.taskmanagerapplication.model.Task;


@Component
public  class SimulatedTaskQueueSender implements TaskQueueSender {

    private final Random rnd = new Random();

    
    @Override
    public boolean sendForProcessing(Task task) {
        return rnd.nextDouble() < 0.7;
    }
}
