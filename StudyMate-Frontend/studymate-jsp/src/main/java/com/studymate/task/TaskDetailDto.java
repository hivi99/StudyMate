package com.studymate.task;

import com.studymate.technique.TechniqueStepDto;

import java.time.LocalDate;
import java.util.List;

public record TaskDetailDto(
        Long id,
        String topic,
        String technique,
        String techniqueName,
        LocalDate date,
        int plannedMinutes,
        boolean completed,
        int reviewRound,
        int totalRounds,
        List<TechniqueStepDto> steps,
        List<ReviewTimelineItem> reviewTimeline,
        String previousNotes,
        String previousMetadataJson
) {
    public record ReviewTimelineItem(
            Long taskId,
            int reviewRound,
            LocalDate date,
            boolean completed
    ) {
    }
}
