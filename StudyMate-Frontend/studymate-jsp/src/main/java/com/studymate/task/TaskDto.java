package com.studymate.task;

import java.time.LocalDate;

public record TaskDto(
        Long id,
        String topic,
        String technique,
        String techniqueName,
        LocalDate date,
        int plannedMinutes,
        boolean completed,
        int reviewRound
) {
    public static TaskDto from(StudyTask task) {
        return new TaskDto(
                task.getId(),
                task.getTopic().getName(),
                task.getTechnique().getCode(),
                task.getTechnique().getName(),
                task.getScheduledDate(),
                task.getPlannedMinutes(),
                task.getStatus() == TaskStatus.COMPLETED,
                task.getReviewRound()
        );
    }
}
