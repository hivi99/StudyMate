package com.studymate.goal;

import com.studymate.task.StudyTask;
import com.studymate.technique.Technique;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlanGeneratorServiceTest {

    private final PlanGeneratorService service = new PlanGeneratorService();
    private final LocalDate today = LocalDate.of(2026, 12, 17);

    @Test
    void spacedRepetitionSchedulesDays1_3_7_14() {
        Technique spaced = new Technique("spaced", "Spaced repetition", "desc", "MEMORY");
        Goal goal = new Goal(1L, "Biology", today.plusDays(20), 60, MaterialType.MEMORY, spaced, today);
        List<Topic> topics = List.of(new Topic(goal, "Cell Cycle", 0));

        List<StudyTask> tasks = service.generateTasks(goal, topics, spaced, today, today.plusDays(20), 60);

        assertThat(tasks).extracting(StudyTask::getScheduledDate)
                .containsExactly(today, today.plusDays(2), today.plusDays(6), today.plusDays(13));
        assertThat(tasks).extracting(StudyTask::getReviewRound)
                .containsExactly(1, 2, 3, 4);
        assertThat(tasks).allMatch(t -> t.getPlannedMinutes() == 25);
    }

    @Test
    void deadlineTodaySchedulesAllTopicsTodayWithoutOverflowing() {
        Technique spaced = new Technique("spaced", "Spaced repetition", "desc", "MEMORY");
        Goal goal = new Goal(1L, "Cram", today, 20, MaterialType.MEMORY, spaced, today);
        List<Topic> topics = List.of(new Topic(goal, "Topic A", 0), new Topic(goal, "Topic B", 1));

        List<StudyTask> tasks = service.generateTasks(goal, topics, spaced, today, today, 20);

        assertThat(tasks).hasSize(2);
        assertThat(tasks).extracting(StudyTask::getScheduledDate).containsOnly(today);
        assertThat(tasks).allMatch(t -> t.getPlannedMinutes() == 20);
    }

    @Test
    void moreTopicsThanDaysDistributesAllTopicsWithinWindow() {
        Technique feynman = new Technique("feynman", "Feynman technique", "desc", "THEORY");
        LocalDate deadline = today.plusDays(2); // 3 days total: 17, 18, 19
        Goal goal = new Goal(1L, "OS", deadline, 45, MaterialType.THEORY, feynman, today);
        List<Topic> topics = List.of(
                new Topic(goal, "Processes", 0),
                new Topic(goal, "Threads", 1),
                new Topic(goal, "Scheduling", 2),
                new Topic(goal, "Deadlocks", 3),
                new Topic(goal, "Paging", 4)
        );

        List<StudyTask> tasks = service.generateTasks(goal, topics, feynman, today, deadline, 45);

        assertThat(tasks).hasSize(5);
        assertThat(tasks).extracting(StudyTask::getScheduledDate)
                .containsExactly(today, today, today.plusDays(1), today.plusDays(1), today.plusDays(2));
    }

    @Test
    void deadlineOneDayAwayExcludesSpacedReviewsBeyondDeadline() {
        Technique spaced = new Technique("spaced", "Spaced repetition", "desc", "MEMORY");
        LocalDate deadline = today.plusDays(1); // 2 days total: day 0 and day 1
        Goal goal = new Goal(1L, "History", deadline, 30, MaterialType.MEMORY, spaced, today);
        List<Topic> topics = List.of(new Topic(goal, "Dates", 0), new Topic(goal, "Treaties", 1));

        List<StudyTask> tasks = service.generateTasks(goal, topics, spaced, today, deadline, 30);

        assertThat(tasks).hasSize(2);
        assertThat(tasks).extracting(StudyTask::getScheduledDate)
                .containsExactly(today, today.plusDays(1));
    }

    @Test
    void rejectsPastDeadlineEmptyTopicsAndDuplicateTopics() {
        Technique pomodoro = new Technique("pomodoro", "Pomodoro", "desc", "MIXED");
        Goal goal = new Goal(1L, "Math", today, 30, MaterialType.MIXED, pomodoro, today);

        assertThatThrownBy(() -> service.generateTasks(
                goal, List.of(new Topic(goal, "Algebra", 0)), pomodoro, today, today.minusDays(1), 30))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("future deadline");

        assertThatThrownBy(() -> service.sanitizeAndValidateTopics(List.of(" ", "")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least one topic");

        assertThatThrownBy(() -> service.sanitizeAndValidateTopics(List.of("Algebra", "algebra")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Duplicate");
    }
}
