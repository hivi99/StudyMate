package com.studymate.session;

import java.time.LocalDate;

public record SessionDto(
        Long id,
        Long taskId,
        String topic,
        String technique,
        String techniqueName,
        int minutes,
        int rating,
        String notes,
        String metadataJson,
        LocalDate date
) {
    public static SessionDto from(StudySession session) {
        return new SessionDto(
                session.getId(),
                session.getTask() != null ? session.getTask().getId() : null,
                session.getTopicName(),
                session.getTechnique().getCode(),
                session.getTechnique().getName(),
                session.getMinutes(),
                session.getRating(),
                session.getNotes(),
                session.getMetadataJson(),
                session.getSessionDate()
        );
    }
}
