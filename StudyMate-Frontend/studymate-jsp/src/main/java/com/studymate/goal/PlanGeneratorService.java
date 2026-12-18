package com.studymate.goal;

import com.studymate.task.StudyTask;
import com.studymate.technique.Technique;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class PlanGeneratorService {

    private static final List<Integer> SPACED_OFFSETS = List.of(0, 2, 6, 13);
    private static final List<Integer> DEFAULT_OFFSETS = List.of(0);

    public List<String> sanitizeAndValidateTopics(List<String> rawTopics) {
        if (rawTopics == null || rawTopics.isEmpty()) {
            throw new IllegalArgumentException("Add at least one topic before generating your plan.");
        }
        List<String> clean = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String raw : rawTopics) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String trimmed = raw.trim();
            if (trimmed.length() > 150) {
                throw new IllegalArgumentException("Topic name must be at most 150 characters: " + trimmed);
            }
            String key = trimmed.toLowerCase(Locale.ROOT);
            if (!seen.add(key)) {
                throw new IllegalArgumentException("Duplicate topic name: " + trimmed);
            }
            clean.add(trimmed);
        }
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Add at least one topic before generating your plan.");
        }
        return clean;
    }

    public List<StudyTask> generateTasks(Goal goal,
                                         List<Topic> topics,
                                         Technique technique,
                                         LocalDate today,
                                         LocalDate deadline,
                                         int dailyMinutes) {
        if (deadline.isBefore(today)) {
            throw new IllegalArgumentException("Choose a future deadline.");
        }
        if (topics == null || topics.isEmpty()) {
            throw new IllegalArgumentException("Add at least one topic before generating your plan.");
        }

        int days = Math.max(1, (int) ChronoUnit.DAYS.between(today, deadline) + 1);
        int n = topics.size();
        int plannedMinutes = Math.min(25, dailyMinutes);
        List<Integer> offsets = "spaced".equalsIgnoreCase(technique.getCode()) ? SPACED_OFFSETS : DEFAULT_OFFSETS;

        List<StudyTask> tasks = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Topic topic = topics.get(i);
            int firstDay = Math.min(days - 1, (int) (((long) i * days) / n));
            for (int r = 0; r < offsets.size(); r++) {
                int offset = offsets.get(r);
                if (firstDay + offset < days) {
                    LocalDate scheduledDate = today.plusDays(firstDay + offset);
                    tasks.add(new StudyTask(goal, topic, technique, scheduledDate, r + 1, plannedMinutes));
                }
            }
        }
        return tasks;
    }
}
