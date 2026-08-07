package com.iit.flowable.demo;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class FlowableControllerTest {

    @Mock
    private RuntimeService runtimeService;

    @Mock
    private TaskService taskService;

    @InjectMocks
    private FlowableController flowableController;

    @Test
    void startProcess_shouldUseTheDeployedProcessKey() {

        flowableController.startProcess("leavereq");

        verify(runtimeService).startProcessInstanceByKey("leavereq");
    }
}
