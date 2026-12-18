package com.studymate.progress;

import com.studymate.goal.Goal;
import com.studymate.goal.GoalRepository;
import com.studymate.goal.GoalStatus;
import com.studymate.goal.TopicRepository;
import com.studymate.progress.ProgressDto.DayCountDto;
import com.studymate.progress.ProgressDto.RecentSessionDto;
import com.studymate.progress.ProgressDto.TechniqueRatingDto;
import com.studymate.session.StudySession;
import com.studymate.session.StudySessionRepository;
import com.studymate.task.StudyTask;
import com.studymate.task.StudyTaskRepository;
import com.studymate.task.TaskDto;
import com.studymate.task.TaskStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProgressService {

    private final GoalRepository goalRepository;
    private final TopicRepository topicRepository;
    private final StudyTaskRepository studyTaskRepository;
    private final StudySessionRepository studySessionRepository;
    private final StreakCalculator streakCalculator;
    private final ZoneId studyZoneId;

    public ProgressService(GoalRepository goalRepository,
                           TopicRepository topicRepository,
                           StudyTaskRepository studyTaskRepository,
                           StudySessionRepository studySessionRepository,
                           StreakCalculator streakCalculator,
                           ZoneId studyZoneId) {
        this.goalRepository = goalRepository;
        this.topicRepository = topicRepository;
        this.studyTaskRepository = studyTaskRepository;
        this.studySessionRepository = studySessionRepository;
        this.streakCalculator = streakCalculator;
        this.studyZoneId = studyZoneId;
    }

    @Transactional(readOnly = true)
    public DashboardDto getDashboard(Long userId) {
        LocalDate today = LocalDate.now(studyZoneId);
        List<StudySession> sessions = studySessionRepository.findByUserIdOrderBySessionDateDescIdDesc(userId);
        int streak = streakCalculator.calculate(sessionDates(sessions), today);

        Goal activeGoal = goalRepository.findFirstByUserIdAndStatusOrderByIdDesc(userId, GoalStatus.ACTIVE)
                .orElse(null);

        if (activeGoal == null) {
            return new DashboardDto(
                    null,
                    null,
                    0,
                    sessions.size(),
                    streak,
                    0,
                    0,
                    List.of(),
                    List.of()
            );
        }

        List<StudyTask> allTasks = studyTaskRepository.findByGoalIdOrderByScheduledDateAscIdAsc(activeGoal.getId());
        int totalTasks = allTasks.size();
        long completedTasks = allTasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        int percentComplete = totalTasks == 0 ? 0 : Math.round((completedTasks * 100.0f) / totalTasks);

        int totalTopics = topicRepository.findByGoalIdOrderByPositionAsc(activeGoal.getId()).size();
        int topicsCovered = countTopicsCovered(allTasks);
        int topicsLeft = Math.max(0, totalTopics - topicsCovered);

        List<TaskDto> due = allTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.PENDING && !t.getScheduledDate().isAfter(today))
                .map(TaskDto::from)
                .toList();

        List<TaskDto> upcoming = allTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.PENDING && t.getScheduledDate().isAfter(today))
                .limit(5)
                .map(TaskDto::from)
                .toList();

        return new DashboardDto(
                activeGoal.getTitle(),
                activeGoal.getDeadline(),
                percentComplete,
                sessions.size(),
                streak,
                topicsCovered,
                topicsLeft,
                due,
                upcoming
        );
    }

    @Transactional(readOnly = true)
    public ProgressDto getProgress(Long userId) {
        LocalDate today = LocalDate.now(studyZoneId);
        List<StudySession> sessions = studySessionRepository.findByUserIdOrderBySessionDateDescIdDesc(userId);
        int streak = streakCalculator.calculate(sessionDates(sessions), today);
        int totalMinutes = sessions.stream().mapToInt(StudySession::getMinutes).sum();

        int topicsCovered = goalRepository.findFirstByUserIdAndStatusOrderByIdDesc(userId, GoalStatus.ACTIVE)
                .map(goal -> countTopicsCovered(studyTaskRepository.findByGoalIdOrderByScheduledDateAscIdAsc(goal.getId())))
                .orElse(0);

        Map<LocalDate, Long> countsByDate = sessions.stream()
                .collect(Collectors.groupingBy(StudySession::getSessionDate, Collectors.counting()));
        List<DayCountDto> last7Days = new ArrayList<>(7);
        for (int offset = 6; offset >= 0; offset--) {
            LocalDate day = today.minusDays(offset);
            last7Days.add(new DayCountDto(day, countsByDate.getOrDefault(day, 0L).intValue()));
        }

        Map<String, List<StudySession>> byTechnique = new LinkedHashMap<>();
        for (StudySession s : sessions) {
            byTechnique.computeIfAbsent(s.getTechnique().getCode(), k -> new ArrayList<>()).add(s);
        }
        List<TechniqueRatingDto> techniqueRatings = byTechnique.entrySet().stream()
                .map(e -> {
                    double avg = e.getValue().stream().mapToInt(StudySession::getRating).average().orElse(0.0);
                    double rounded = Math.round(avg * 10.0) / 10.0;
                    return new TechniqueRatingDto(e.getKey(), rounded, e.getValue().size());
                })
                .toList();

        List<RecentSessionDto> recent = sessions.stream()
                .limit(6)
                .map(s -> new RecentSessionDto(
                        s.getTopicName(),
                        s.getTechnique().getCode(),
                        s.getSessionDate(),
                        s.getRating(),
                        s.getMinutes(),
                        s.getNotes(),
                        s.getMetadataJson()
                ))
                .toList();

        return new ProgressDto(
                sessions.size(),
                streak,
                topicsCovered,
                totalMinutes,
                last7Days,
                techniqueRatings,
                recent
        );
    }

    private Set<LocalDate> sessionDates(List<StudySession> sessions) {
        return sessions.stream().map(StudySession::getSessionDate).collect(Collectors.toSet());
    }

    private int countTopicsCovered(List<StudyTask> tasks) {
        return (int) tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED)
                .map(t -> t.getTopic().getId())
                .distinct()
                .count();
    }
}
