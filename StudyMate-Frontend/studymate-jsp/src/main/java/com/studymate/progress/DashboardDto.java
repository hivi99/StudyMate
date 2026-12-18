package com.studymate.progress;

import com.studymate.task.TaskDto;

import java.time.LocalDate;
import java.util.List;

public record DashboardDto(
        String goalTitle,
        LocalDate deadline,
        int percentComplete,
        int sessionsCompleted,
        int streak,
        int topicsCovered,
        int topicsLeft,
        List<TaskDto> due,
        List<TaskDto> upcoming
) {
}
