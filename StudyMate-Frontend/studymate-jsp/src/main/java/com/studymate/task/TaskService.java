package com.studymate.task;

import com.studymate.common.NotFoundException;
import com.studymate.goal.Goal;
import com.studymate.goal.GoalRepository;
import com.studymate.goal.GoalStatus;
import com.studymate.session.StudySession;
import com.studymate.session.StudySessionRepository;
import com.studymate.task.TaskDetailDto.ReviewTimelineItem;
import com.studymate.technique.TechniqueService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

@Service
public class TaskService {

    private final StudyTaskRepository studyTaskRepository;
    private final StudySessionRepository studySessionRepository;
    private final GoalRepository goalRepository;
    private final TechniqueService techniqueService;
    private final ZoneId studyZoneId;

    public TaskService(StudyTaskRepository studyTaskRepository,
                       StudySessionRepository studySessionRepository,
                       GoalRepository goalRepository,
                       TechniqueService techniqueService,
                       ZoneId studyZoneId) {
        this.studyTaskRepository = studyTaskRepository;
        this.studySessionRepository = studySessionRepository;
        this.goalRepository = goalRepository;
        this.techniqueService = techniqueService;
        this.studyZoneId = studyZoneId;
    }

    @Transactional(readOnly = true)
    public List<TaskDto> listTasks(Long userId, String scope) {
        String normalizedScope = (scope == null || scope.isBlank()) ? "all" : scope.trim().toLowerCase(Locale.ROOT);
        if (!normalizedScope.equals("due") && !normalizedScope.equals("upcoming") && !normalizedScope.equals("all")) {
            throw new IllegalArgumentException("Scope must be one of: due, upcoming, all.");
        }

        Goal activeGoal = goalRepository.findFirstByUserIdAndStatusOrderByIdDesc(userId, GoalStatus.ACTIVE)
                .orElse(null);
        if (activeGoal == null) {
            return List.of();
        }

        LocalDate today = LocalDate.now(studyZoneId);
        return studyTaskRepository.findByGoalIdOrderByScheduledDateAscIdAsc(activeGoal.getId()).stream()
                .filter(task -> switch (normalizedScope) {
                    case "due" -> task.getStatus() == TaskStatus.PENDING && !task.getScheduledDate().isAfter(today);
                    case "upcoming" -> task.getStatus() == TaskStatus.PENDING && task.getScheduledDate().isAfter(today);
                    default -> true;
                })
                .map(TaskDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskDetailDto getTask(Long userId, Long taskId) {
        StudyTask task = studyTaskRepository.findByIdAndGoalUserId(taskId, userId)
                .orElseThrow(() -> new NotFoundException("Study task not found."));

        List<StudyTask> topicTasks = studyTaskRepository.findByGoalIdAndTopicIdOrderByReviewRoundAsc(
                task.getGoal().getId(),
                task.getTopic().getId()
        );
        List<ReviewTimelineItem> timeline = topicTasks.stream()
                .map(t -> new ReviewTimelineItem(
                        t.getId(),
                        t.getReviewRound(),
                        t.getScheduledDate(),
                        t.getStatus() == TaskStatus.COMPLETED
                ))
                .toList();
        int totalRounds = Math.max(1, timeline.size());

        StudySession previous = studySessionRepository
                .findFirstByUserIdAndTopicNameIgnoreCaseAndTechniqueCodeOrderByIdDesc(
                        userId,
                        task.getTopic().getName(),
                        task.getTechnique().getCode()
                )
                .orElse(null);

        return new TaskDetailDto(
                task.getId(),
                task.getTopic().getName(),
                task.getTechnique().getCode(),
                task.getTechnique().getName(),
                task.getScheduledDate(),
                task.getPlannedMinutes(),
                task.getStatus() == TaskStatus.COMPLETED,
                task.getReviewRound(),
                totalRounds,
                techniqueService.toDto(task.getTechnique()).steps(),
                timeline,
                previous != null ? previous.getNotes() : null,
                previous != null ? previous.getMetadataJson() : null
        );
    }
}
