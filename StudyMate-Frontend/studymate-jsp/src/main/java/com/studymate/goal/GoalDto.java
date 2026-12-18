package com.studymate.goal;

import com.studymate.task.TaskDto;

import java.time.LocalDate;
import java.util.List;

public record GoalDto(
        Long id,
        String title,
        LocalDate deadline,
        int dailyMinutes,
        String material,
        String technique,
        String techniqueName,
        String status,
        LocalDate createdOn,
        List<String> topics,
        List<TaskDto> tasks
) {
}
