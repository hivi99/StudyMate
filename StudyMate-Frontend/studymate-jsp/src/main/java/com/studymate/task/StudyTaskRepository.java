package com.studymate.task;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudyTaskRepository extends JpaRepository<StudyTask, Long> {

    @EntityGraph(attributePaths = {"topic", "technique"})
    List<StudyTask> findByGoalIdOrderByScheduledDateAscIdAsc(Long goalId);

    @EntityGraph(attributePaths = {"goal", "topic", "technique", "technique.steps"})
    Optional<StudyTask> findByIdAndGoalUserId(Long id, Long userId);

    List<StudyTask> findByGoalIdAndTopicIdOrderByReviewRoundAsc(Long goalId, Long topicId);
}
