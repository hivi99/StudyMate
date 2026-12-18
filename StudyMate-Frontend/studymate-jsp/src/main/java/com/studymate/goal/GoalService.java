package com.studymate.goal;

import com.studymate.task.StudyTask;
import com.studymate.task.StudyTaskRepository;
import com.studymate.task.TaskDto;
import com.studymate.technique.RecommendationService;
import com.studymate.technique.Technique;
import com.studymate.technique.TechniqueService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class GoalService {

    private final GoalRepository goalRepository;
    private final TopicRepository topicRepository;
    private final StudyTaskRepository studyTaskRepository;
    private final TechniqueService techniqueService;
    private final RecommendationService recommendationService;
    private final PlanGeneratorService planGeneratorService;
    private final ZoneId studyZoneId;

    public GoalService(GoalRepository goalRepository,
                       TopicRepository topicRepository,
                       StudyTaskRepository studyTaskRepository,
                       TechniqueService techniqueService,
                       RecommendationService recommendationService,
                       PlanGeneratorService planGeneratorService,
                       ZoneId studyZoneId) {
        this.goalRepository = goalRepository;
        this.topicRepository = topicRepository;
        this.studyTaskRepository = studyTaskRepository;
        this.techniqueService = techniqueService;
        this.recommendationService = recommendationService;
        this.planGeneratorService = planGeneratorService;
        this.studyZoneId = studyZoneId;
    }

    @Transactional
    public GoalDto createGoal(Long userId, CreateGoalRequest request) {
        LocalDate today = LocalDate.now(studyZoneId);
        if (request.deadline().isBefore(today)) {
            throw new IllegalArgumentException("Choose a future deadline.");
        }

        MaterialType materialType = parseMaterial(request.material());
        String techniqueCode = "auto".equalsIgnoreCase(request.technique().trim())
                ? recommendationService.recommendCode(request.material())
                : request.technique().trim();
        Technique technique = techniqueService.getByCode(techniqueCode);

        List<String> cleanTopics = planGeneratorService.sanitizeAndValidateTopics(request.topics());

        List<Goal> previousActive = goalRepository.findByUserIdAndStatus(userId, GoalStatus.ACTIVE);
        previousActive.forEach(Goal::archive);
        goalRepository.saveAll(previousActive);

        Goal goal = goalRepository.save(new Goal(
                userId,
                request.title().trim(),
                request.deadline(),
                request.dailyMinutes(),
                materialType,
                technique,
                today
        ));

        List<Topic> topicEntities = new ArrayList<>();
        for (int i = 0; i < cleanTopics.size(); i++) {
            topicEntities.add(new Topic(goal, cleanTopics.get(i), i));
        }
        List<Topic> savedTopics = topicRepository.saveAll(topicEntities);

        List<StudyTask> generatedTasks = planGeneratorService.generateTasks(
                goal, savedTopics, technique, today, request.deadline(), request.dailyMinutes()
        );
        List<StudyTask> savedTasks = studyTaskRepository.saveAll(generatedTasks);

        return toDto(goal, savedTopics, savedTasks);
    }

    @Transactional(readOnly = true)
    public Optional<GoalDto> getActiveGoal(Long userId) {
        return goalRepository.findFirstByUserIdAndStatusOrderByIdDesc(userId, GoalStatus.ACTIVE)
                .map(goal -> {
                    List<Topic> topics = topicRepository.findByGoalIdOrderByPositionAsc(goal.getId());
                    List<StudyTask> tasks = studyTaskRepository.findByGoalIdOrderByScheduledDateAscIdAsc(goal.getId());
                    return toDto(goal, topics, tasks);
                });
    }

    private MaterialType parseMaterial(String material) {
        try {
            return MaterialType.valueOf(material.trim().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Material must be one of: theory, problem, memory, mixed.");
        }
    }

    private GoalDto toDto(Goal goal, List<Topic> topics, List<StudyTask> tasks) {
        return new GoalDto(
                goal.getId(),
                goal.getTitle(),
                goal.getDeadline(),
                goal.getDailyMinutes(),
                goal.getMaterialType().name().toLowerCase(Locale.ROOT),
                goal.getTechnique().getCode(),
                goal.getTechnique().getName(),
                goal.getStatus().name(),
                goal.getCreatedOn(),
                topics.stream().map(Topic::getName).toList(),
                tasks.stream().map(TaskDto::from).toList()
        );
    }
}
