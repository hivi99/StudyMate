package com.studymate.session;

import com.studymate.common.ConflictException;
import com.studymate.common.NotFoundException;
import com.studymate.task.StudyTask;
import com.studymate.task.StudyTaskRepository;
import com.studymate.task.TaskStatus;
import com.studymate.technique.Technique;
import com.studymate.technique.TechniqueService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

@Service
public class SessionService {

    private final StudyTaskRepository studyTaskRepository;
    private final StudySessionRepository studySessionRepository;
    private final TechniqueService techniqueService;
    private final ZoneId studyZoneId;

    public SessionService(StudyTaskRepository studyTaskRepository,
                          StudySessionRepository studySessionRepository,
                          TechniqueService techniqueService,
                          ZoneId studyZoneId) {
        this.studyTaskRepository = studyTaskRepository;
        this.studySessionRepository = studySessionRepository;
        this.techniqueService = techniqueService;
        this.studyZoneId = studyZoneId;
    }

    @Transactional(readOnly = true)
    public List<SessionDto> listSessions(Long userId) {
        return studySessionRepository.findByUserIdOrderBySessionDateDescIdDesc(userId).stream()
                .map(SessionDto::from)
                .toList();
    }

    @Transactional
    public SessionDto completeTask(Long userId, Long taskId, CompleteTaskRequest request) {
        StudyTask task = studyTaskRepository.findByIdAndGoalUserId(taskId, userId)
                .orElseThrow(() -> new NotFoundException("Study task not found."));

        if (task.getStatus() == TaskStatus.COMPLETED) {
            throw new ConflictException("This task has already been completed.");
        }

        LocalDate today = LocalDate.now(studyZoneId);
        validateNonEmptyResponse(task.getTechnique().getCode(), request.notes(), request.metadataJson());
        task.markCompleted(today);
        studyTaskRepository.save(task);

        adjustNextSpacedReviewIfNeeded(task, request.recallEase(), today);

        int minutes = request.minutes() != null ? request.minutes() : task.getPlannedMinutes();
        StudySession session = studySessionRepository.save(new StudySession(
                userId,
                task,
                task.getTopic().getName(),
                task.getTechnique(),
                minutes,
                request.rating(),
                request.notes(),
                request.metadataJson(),
                today
        ));
        return SessionDto.from(session);
    }

    @Transactional
    public SessionDto createQuickSession(Long userId, QuickSessionRequest request) {
        LocalDate today = LocalDate.now(studyZoneId);
        String techCode = (request.technique() == null || request.technique().isBlank())
                ? "pomodoro"
                : request.technique().trim();
        Technique technique = techniqueService.getByCode(techCode);
        validateNonEmptyResponse(technique.getCode(), request.notes(), request.metadataJson());

        StudySession session = studySessionRepository.save(new StudySession(
                userId,
                null,
                request.topic().trim(),
                technique,
                request.minutes(),
                request.rating(),
                request.notes(),
                request.metadataJson(),
                today
        ));
        return SessionDto.from(session);
    }

    private void adjustNextSpacedReviewIfNeeded(StudyTask currentTask, String recallEase, LocalDate today) {
        if (recallEase == null || recallEase.isBlank()) {
            return;
        }
        if (!"spaced".equalsIgnoreCase(currentTask.getTechnique().getCode())) {
            return;
        }
        String ease = recallEase.trim().toLowerCase(Locale.ROOT);
        if (!ease.equals("hard") && !ease.equals("easy")) {
            return;
        }

        List<StudyTask> topicTasks = studyTaskRepository.findByGoalIdAndTopicIdOrderByReviewRoundAsc(
                currentTask.getGoal().getId(),
                currentTask.getTopic().getId()
        );
        topicTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.PENDING && t.getReviewRound() > currentTask.getReviewRound())
                .findFirst()
                .ifPresent(nextTask -> {
                    if (ease.equals("hard")) {
                        nextTask.reschedule(today.plusDays(1));
                    } else {
                        nextTask.reschedule(nextTask.getScheduledDate().plusDays(2));
                    }
                    studyTaskRepository.save(nextTask);
                });
    }

    private void validateNonEmptyResponse(String techniqueCode, String notes, String metadataJson) {
        if ("pomodoro".equalsIgnoreCase(techniqueCode)) {
            return;
        }
        boolean hasNotes = notes != null && !notes.isBlank();
        boolean hasMetadata = metadataJson != null && !metadataJson.isBlank();
        if (!hasNotes && !hasMetadata) {
            throw new IllegalArgumentException("Please enter your study response or notes before completing the session.");
        }
    }
}
