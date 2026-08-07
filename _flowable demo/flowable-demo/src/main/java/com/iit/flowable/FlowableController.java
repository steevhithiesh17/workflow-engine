package com.iit.flowable.demo;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class FlowableController {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    // Start any deployed process
    @PostMapping("/start/{processKey}")
    public String startProcess(@PathVariable String processKey) {

        runtimeService.startProcessInstanceByKey(processKey);

        return "Process '" + processKey + "' started successfully!";
    }

    // Get tasks for a specific process
    @GetMapping("/tasks/{processKey}")
    public List<Map<String, String>> getTasks(@PathVariable String processKey) {

        return taskService.createTaskQuery()
                .processDefinitionKey(processKey)
                .active()
                .list()
                .stream()
                .map(task -> Map.of(
                        "taskId", task.getId(),
                        "taskName", task.getName(),
                        "assignee", task.getAssignee() == null ? "" : task.getAssignee()
                ))
                .toList();
    }

    // Get all active tasks
    @GetMapping("/tasks")
    public List<Map<String, String>> getAllTasks() {

        return taskService.createTaskQuery()
                .active()
                .list()
                .stream()
                .map(task -> Map.of(
                        "taskId", task.getId(),
                        "taskName", task.getName(),
                        "assignee", task.getAssignee() == null ? "" : task.getAssignee(),
                        "processDefinitionId", task.getProcessDefinitionId()
                ))
                .toList();
    }

    // Complete task
    @PostMapping("/tasks/{taskId}/complete")
    public String completeTask(@PathVariable String taskId,
                               @RequestBody(required = false) Map<String, Object> variables) {

        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task == null) {
            return "Task not found!";
        }

        if (variables == null || variables.isEmpty()) {
            taskService.complete(taskId);
        } else {
            taskService.complete(taskId, variables);
        }

        return "Task completed successfully!";
    }
}