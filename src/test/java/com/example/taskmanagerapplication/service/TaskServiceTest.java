package com.example.taskmanagerapplication.service;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.taskmanagerapplication.dto.TaskRequest;
import com.example.taskmanagerapplication.dto.TaskResponse;
import com.example.taskmanagerapplication.model.Task;
import com.example.taskmanagerapplication.model.TaskStatus;
import com.example.taskmanagerapplication.repository.TaskRepository;
import com.example.taskmanagerapplication.sender.TaskQueueSender;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    @Mock
    private TaskQueueSender sender;

    @InjectMocks
    private TaskService service;

    @BeforeEach
    // void setup() {
    //     when(repository.save(any(Task.class))).thenAnswer(invocation -> {
    //         Task t = invocation.getArgument(0);
    //         if (t.getId() == null) {
    //             t.setId(1L);
    //         }
    //         return t;
    //     });
    // }

    @Test
    void createTask_SuccessfulSend_updatesToProcessed_andSavesTwice() {
        when(sender.sendForProcessing(any(Task.class))).thenReturn(true);
        TaskRequest req = new TaskRequest("do thing");

        TaskResponse response = service.createTask(req);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getStatus()).isEqualTo(TaskStatus.PROCESSED);

        verify(repository, times(2)).save(any(Task.class));
        verify(sender, times(1)).sendForProcessing(any(Task.class));
    }

    @Test
    void createTask_SendFails_keepsPending_andReturnsNormally() {
        when(sender.sendForProcessing(any(Task.class))).thenReturn(false);
        TaskRequest req = new TaskRequest("retry later");

        TaskResponse response = service.createTask(req);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getStatus()).isEqualTo(TaskStatus.PENDING);

        verify(repository, times(1)).save(any(Task.class));
        verify(sender, times(1)).sendForProcessing(any(Task.class));
    }
}
