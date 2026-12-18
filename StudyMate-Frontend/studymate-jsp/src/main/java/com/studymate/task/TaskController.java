package com.studymate.task;

import com.studymate.auth.AppUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskDto> listTasks(@AuthenticationPrincipal AppUserDetails user,
                                   @RequestParam(defaultValue = "all") String scope) {
        return taskService.listTasks(user.getId(), scope);
    }

    @GetMapping("/{id}")
    public TaskDetailDto getTask(@AuthenticationPrincipal AppUserDetails user,
                                 @PathVariable Long id) {
        return taskService.getTask(user.getId(), id);
    }
}
