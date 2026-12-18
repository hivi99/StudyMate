package com.studymate.progress;

import com.studymate.auth.AppUserDetails;
import com.studymate.auth.AppUserDetailsService;
import com.studymate.common.GlobalExceptionHandler;
import com.studymate.config.ClockConfig;
import com.studymate.config.SecurityConfig;
import com.studymate.config.WebConfig;
import com.studymate.goal.Goal;
import com.studymate.goal.GoalRepository;
import com.studymate.goal.GoalStatus;
import com.studymate.goal.MaterialType;
import com.studymate.goal.Topic;
import com.studymate.goal.TopicRepository;
import com.studymate.session.StudySession;
import com.studymate.session.StudySessionRepository;
import com.studymate.task.StudyTask;
import com.studymate.task.StudyTaskRepository;
import com.studymate.technique.Technique;
import com.studymate.user.User;
import com.studymate.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProgressController.class)
@Import({
        SecurityConfig.class,
        AppUserDetailsService.class,
        ProgressService.class,
        StreakCalculator.class,
        GlobalExceptionHandler.class,
        ClockConfig.class,
        WebConfig.class
})
class ProgressControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ZoneId studyZoneId;

    @MockBean
    private GoalRepository goalRepository;

    @MockBean
    private TopicRepository topicRepository;

    @MockBean
    private StudyTaskRepository studyTaskRepository;

    @MockBean
    private StudySessionRepository studySessionRepository;

    @MockBean
    private UserRepository userRepository;

    private AppUserDetails principal() {
        User u = new User("Ada", "ada@example.com", "hash");
        ReflectionTestUtils.setField(u, "id", 1L);
        return new AppUserDetails(u);
    }

    @Test
    void dashboardReturnsAggregatedGoalStatsAndTaskLists() throws Exception {
        LocalDate today = LocalDate.now(studyZoneId);
        Technique feynman = new Technique("feynman", "Feynman technique", "Explain simply.", "THEORY");
        Goal goal = new Goal(1L, "OS Exam", today.plusDays(10), 45, MaterialType.THEORY, feynman, today);
        ReflectionTestUtils.setField(goal, "id", 10L);

        Topic t1 = new Topic(goal, "Processes", 0);
        ReflectionTestUtils.setField(t1, "id", 101L);
        Topic t2 = new Topic(goal, "Threads", 1);
        ReflectionTestUtils.setField(t2, "id", 102L);

        StudyTask completedTask = new StudyTask(goal, t1, feynman, today, 1, 25);
        ReflectionTestUtils.setField(completedTask, "id", 1001L);
        completedTask.markCompleted(today);

        StudyTask dueTask = new StudyTask(goal, t2, feynman, today, 1, 25);
        ReflectionTestUtils.setField(dueTask, "id", 1002L);

        StudyTask futureTask = new StudyTask(goal, t2, feynman, today.plusDays(2), 1, 25);
        ReflectionTestUtils.setField(futureTask, "id", 1003L);

        StudySession session = new StudySession(1L, completedTask, "Processes", feynman, 25, 5, "Good", today);

        when(goalRepository.findFirstByUserIdAndStatusOrderByIdDesc(1L, GoalStatus.ACTIVE)).thenReturn(Optional.of(goal));
        when(topicRepository.findByGoalIdOrderByPositionAsc(10L)).thenReturn(List.of(t1, t2));
        when(studyTaskRepository.findByGoalIdOrderByScheduledDateAscIdAsc(10L))
                .thenReturn(List.of(completedTask, dueTask, futureTask));
        when(studySessionRepository.findByUserIdOrderBySessionDateDescIdDesc(1L)).thenReturn(List.of(session));

        mockMvc.perform(get("/api/dashboard").with(user(principal())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goalTitle").value("OS Exam"))
                .andExpect(jsonPath("$.percentComplete").value(33))
                .andExpect(jsonPath("$.sessionsCompleted").value(1))
                .andExpect(jsonPath("$.streak").value(1))
                .andExpect(jsonPath("$.topicsCovered").value(1))
                .andExpect(jsonPath("$.topicsLeft").value(1))
                .andExpect(jsonPath("$.due.length()").value(1))
                .andExpect(jsonPath("$.upcoming.length()").value(1));
    }

    @Test
    void progressReturns7DaysTechniqueRatingsAndLatest6Recent() throws Exception {
        LocalDate today = LocalDate.now(studyZoneId);
        Technique pomodoro = new Technique("pomodoro", "Pomodoro", "Focus.", "MIXED");

        List<StudySession> sessions = List.of(
                new StudySession(1L, null, "T7", pomodoro, 25, 5, null, today),
                new StudySession(1L, null, "T6", pomodoro, 25, 4, null, today),
                new StudySession(1L, null, "T5", pomodoro, 20, 3, null, today.minusDays(1)),
                new StudySession(1L, null, "T4", pomodoro, 25, 4, null, today.minusDays(2)),
                new StudySession(1L, null, "T3", pomodoro, 25, 5, null, today.minusDays(3)),
                new StudySession(1L, null, "T2", pomodoro, 25, 4, null, today.minusDays(4)),
                new StudySession(1L, null, "T1", pomodoro, 25, 5, null, today.minusDays(5))
        );

        when(studySessionRepository.findByUserIdOrderBySessionDateDescIdDesc(1L)).thenReturn(sessions);
        when(goalRepository.findFirstByUserIdAndStatusOrderByIdDesc(1L, GoalStatus.ACTIVE)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/progress").with(user(principal())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionsCompleted").value(7))
                .andExpect(jsonPath("$.streak").value(6))
                .andExpect(jsonPath("$.minutes").value(170))
                .andExpect(jsonPath("$.last7Days.length()").value(7))
                .andExpect(jsonPath("$.last7Days[6].count").value(2))
                .andExpect(jsonPath("$.techniqueRatings[0].technique").value("pomodoro"))
                .andExpect(jsonPath("$.techniqueRatings[0].count").value(7))
                .andExpect(jsonPath("$.recent.length()").value(6));
    }
}
