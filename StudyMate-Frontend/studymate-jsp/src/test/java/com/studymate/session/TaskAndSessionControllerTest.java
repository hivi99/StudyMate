package com.studymate.session;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import com.studymate.task.StudyTask;
import com.studymate.task.StudyTaskRepository;
import com.studymate.task.TaskController;
import com.studymate.task.TaskService;
import com.studymate.technique.Technique;
import com.studymate.technique.TechniqueRepository;
import com.studymate.technique.TechniqueService;
import com.studymate.technique.TechniqueStep;
import com.studymate.user.User;
import com.studymate.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {TaskController.class, SessionController.class})
@Import({
        SecurityConfig.class,
        AppUserDetailsService.class,
        TaskService.class,
        SessionService.class,
        SessionPdfService.class,
        TechniqueService.class,
        GlobalExceptionHandler.class,
        ClockConfig.class,
        WebConfig.class
})
class TaskAndSessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ZoneId studyZoneId;

    @MockBean
    private StudyTaskRepository studyTaskRepository;

    @MockBean
    private StudySessionRepository studySessionRepository;

    @MockBean
    private GoalRepository goalRepository;

    @MockBean
    private TechniqueRepository techniqueRepository;

    @MockBean
    private UserRepository userRepository;

    private AppUserDetails principal() {
        User u = new User("Ada", "ada@example.com", "hash");
        ReflectionTestUtils.setField(u, "id", 1L);
        return new AppUserDetails(u);
    }

    private StudyTask sampleTask(LocalDate date) {
        Technique pomodoro = new Technique("pomodoro", "Pomodoro", "Focus intervals.", "MIXED");
        pomodoro.getSteps().add(new TechniqueStep(pomodoro, 1, "Focus on this topic", "Work without distractions.", 25, false));
        Goal goal = new Goal(1L, "Finals", date.plusDays(3), 30, MaterialType.MIXED, pomodoro, date);
        ReflectionTestUtils.setField(goal, "id", 10L);
        Topic topic = new Topic(goal, "Trees", 0);
        StudyTask task = new StudyTask(goal, topic, pomodoro, date, 1, 25);
        ReflectionTestUtils.setField(task, "id", 55L);
        return task;
    }

    @Test
    void listTasksFiltersByScope() throws Exception {
        LocalDate today = LocalDate.now(studyZoneId);
        StudyTask due = sampleTask(today);
        StudyTask upcoming = sampleTask(today.plusDays(2));
        ReflectionTestUtils.setField(upcoming, "id", 56L);

        when(goalRepository.findFirstByUserIdAndStatusOrderByIdDesc(1L, GoalStatus.ACTIVE))
                .thenReturn(Optional.of(due.getGoal()));
        when(studyTaskRepository.findByGoalIdOrderByScheduledDateAscIdAsc(10L))
                .thenReturn(List.of(due, upcoming));

        mockMvc.perform(get("/api/tasks").param("scope", "due").with(user(principal())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(55));

        mockMvc.perform(get("/api/tasks").param("scope", "upcoming").with(user(principal())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(56));
    }

    @Test
    void getTaskReturns404WhenNotOwnedOrMissing() throws Exception {
        when(studyTaskRepository.findByIdAndGoalUserId(999L, 1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/tasks/999").with(user(principal())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getTaskReturnsTaskWithTechniqueSteps() throws Exception {
        LocalDate today = LocalDate.now(studyZoneId);
        StudyTask task = sampleTask(today);
        when(studyTaskRepository.findByIdAndGoalUserId(55L, 1L)).thenReturn(Optional.of(task));

        mockMvc.perform(get("/api/tasks/55").with(user(principal())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(55))
                .andExpect(jsonPath("$.topic").value("Trees"))
                .andExpect(jsonPath("$.steps[0].title").value("Focus on this topic"));
    }

    @Test
    void completeTaskReturns200AndRejectsSecondAttemptWith409() throws Exception {
        LocalDate today = LocalDate.now(studyZoneId);
        StudyTask task = sampleTask(today);
        when(studyTaskRepository.findByIdAndGoalUserId(55L, 1L)).thenReturn(Optional.of(task));
        when(studyTaskRepository.save(any(StudyTask.class))).thenAnswer(inv -> inv.getArgument(0));
        when(studySessionRepository.save(any(StudySession.class))).thenAnswer(inv -> {
            StudySession s = inv.getArgument(0);
            ReflectionTestUtils.setField(s, "id", 700L);
            return s;
        });

        CompleteTaskRequest req = new CompleteTaskRequest(5, "Great session", 25);

        mockMvc.perform(post("/api/tasks/55/complete")
                        .with(user(principal()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(700))
                .andExpect(jsonPath("$.taskId").value(55))
                .andExpect(jsonPath("$.rating").value(5));

        // Second attempt on now-COMPLETED task must return 409
        mockMvc.perform(post("/api/tasks/55/complete")
                        .with(user(principal()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void completeTaskNotOwnedReturns404() throws Exception {
        when(studyTaskRepository.findByIdAndGoalUserId(88L, 1L)).thenReturn(Optional.empty());
        CompleteTaskRequest req = new CompleteTaskRequest(4, null, 25);

        mockMvc.perform(post("/api/tasks/88/complete")
                        .with(user(principal()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void quickSessionCreatesStandaloneSessionWith201() throws Exception {
        Technique pomodoro = new Technique("pomodoro", "Pomodoro", "Focus intervals.", "MIXED");
        when(techniqueRepository.findByCodeIgnoreCase("pomodoro")).thenReturn(Optional.of(pomodoro));
        when(studySessionRepository.save(any(StudySession.class))).thenAnswer(inv -> {
            StudySession s = inv.getArgument(0);
            ReflectionTestUtils.setField(s, "id", 801L);
            return s;
        });

        QuickSessionRequest req = new QuickSessionRequest("Focused Study Session", null, 4, "Good focus", 25);

        mockMvc.perform(post("/api/sessions/quick")
                        .with(user(principal()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(801))
                .andExpect(jsonPath("$.taskId").isEmpty())
                .andExpect(jsonPath("$.technique").value("pomodoro"))
                .andExpect(jsonPath("$.rating").value(4));
    }

    @Test
    void spacedRepetitionHardEaseReschedulesNextRoundToTomorrow() throws Exception {
        LocalDate today = LocalDate.now(studyZoneId);
        Technique spaced = new Technique("spaced", "Spaced repetition", "Review at intervals.", "MEMORY");
        Goal goal = new Goal(1L, "Bio", today.plusDays(14), 30, MaterialType.MEMORY, spaced, today);
        ReflectionTestUtils.setField(goal, "id", 10L);
        Topic topic = new Topic(goal, "Mitosis", 0);
        ReflectionTestUtils.setField(topic, "id", 20L);

        StudyTask round1 = new StudyTask(goal, topic, spaced, today, 1, 25);
        ReflectionTestUtils.setField(round1, "id", 101L);
        StudyTask round2 = new StudyTask(goal, topic, spaced, today.plusDays(2), 2, 25);
        ReflectionTestUtils.setField(round2, "id", 102L);

        when(studyTaskRepository.findByIdAndGoalUserId(101L, 1L)).thenReturn(Optional.of(round1));
        when(studyTaskRepository.findByGoalIdAndTopicIdOrderByReviewRoundAsc(10L, 20L))
                .thenReturn(List.of(round1, round2));
        when(studyTaskRepository.save(any(StudyTask.class))).thenAnswer(inv -> inv.getArgument(0));
        when(studySessionRepository.save(any(StudySession.class))).thenAnswer(inv -> {
            StudySession s = inv.getArgument(0);
            ReflectionTestUtils.setField(s, "id", 901L);
            return s;
        });

        CompleteTaskRequest req = new CompleteTaskRequest(2, "Struggled on stages", 25, "{\"ease\":\"hard\"}", "hard");
        mockMvc.perform(post("/api/tasks/101/complete")
                        .with(user(principal()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.metadataJson").value("{\"ease\":\"hard\"}"));

        org.assertj.core.api.Assertions.assertThat(round2.getScheduledDate()).isEqualTo(today.plusDays(1));
    }

    @Test
    void listSessionsReturnsSavedNotesAndMetadataForUser() throws Exception {
        LocalDate today = LocalDate.now(studyZoneId);
        Technique cornell = new Technique("cornell", "Cornell notes", "Structured notes.", "NOTES");
        StudySession saved = new StudySession(1L, null, "OS Memory", cornell, 25, 5, "Summary", "{\"cues\":\"Paging?\",\"notes\":\"Frames\",\"summary\":\"Summary\"}", today);
        ReflectionTestUtils.setField(saved, "id", 910L);

        when(studySessionRepository.findByUserIdOrderBySessionDateDescIdDesc(1L)).thenReturn(List.of(saved));

        mockMvc.perform(get("/api/sessions").with(user(principal())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].topic").value("OS Memory"))
                .andExpect(jsonPath("$[0].technique").value("cornell"))
                .andExpect(jsonPath("$[0].metadataJson").value("{\"cues\":\"Paging?\",\"notes\":\"Frames\",\"summary\":\"Summary\"}"));
    }

    @Test
    void exportPdfReturnsValidPdfBytes() throws Exception {
        SessionPdfExportRequest req = new SessionPdfExportRequest(
                "OS Memory",
                "cornell",
                "Cornell notes",
                "2026-12-17",
                "Summary",
                "{\"cues\":\"Paging?\",\"notes\":\"Frames\",\"summary\":\"Summary\"}"
        );

        byte[] bytes = mockMvc.perform(post("/api/sessions/export-pdf")
                        .with(user(principal()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_PDF))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        org.assertj.core.api.Assertions.assertThat(new String(bytes, 0, 4)).isEqualTo("%PDF");
    }

    @Test
    void completeNonPomodoroTaskWithEmptyNotesAndMetadataReturns400() throws Exception {
        LocalDate today = LocalDate.now(studyZoneId);
        Technique cornell = new Technique("cornell", "Cornell notes", "Structured notes.", "NOTES");
        Goal goal = new Goal(1L, "OS", today.plusDays(5), 30, MaterialType.THEORY, cornell, today);
        ReflectionTestUtils.setField(goal, "id", 10L);
        Topic topic = new Topic(goal, "Paging", 0);
        StudyTask task = new StudyTask(goal, topic, cornell, today, 1, 25);
        ReflectionTestUtils.setField(task, "id", 77L);

        when(studyTaskRepository.findByIdAndGoalUserId(77L, 1L)).thenReturn(Optional.of(task));

        CompleteTaskRequest req = new CompleteTaskRequest(4, "   ", 25, null, null);
        mockMvc.perform(post("/api/tasks/77/complete")
                        .with(user(principal()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
