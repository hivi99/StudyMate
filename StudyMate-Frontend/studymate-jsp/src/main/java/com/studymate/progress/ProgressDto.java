package com.studymate.progress;

import java.time.LocalDate;
import java.util.List;

public record ProgressDto(
        int sessionsCompleted,
        int streak,
        int topicsCovered,
        int minutes,
        List<DayCountDto> last7Days,
        List<TechniqueRatingDto> techniqueRatings,
        List<RecentSessionDto> recent
) {
    public record DayCountDto(LocalDate date, int count) {
    }

    public record TechniqueRatingDto(String technique, double average, int count) {
    }

    public record RecentSessionDto(String topic, String technique, LocalDate date, int rating, int minutes, String notes, String metadataJson) {
        public RecentSessionDto(String topic, String technique, LocalDate date, int rating) {
            this(topic, technique, date, rating, 0, null, null);
        }
    }
}
