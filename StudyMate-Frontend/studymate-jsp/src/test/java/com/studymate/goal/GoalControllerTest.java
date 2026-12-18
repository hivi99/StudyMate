package com.studymate.goal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studymate.auth.AppUserDetails;
import com.studymate.auth.AppUserDetailsService;
import com.studymate.common.GlobalExceptionHandler;
import com.studymate.config.ClockConfig;
import com.studymate.config.SecurityConfig;
import com.studymate.config.WebConfig;
import com.studymate.task.StudyTask;
import com.studymate.task.StudyTaskRepository;
import com.studymate.technique.RecommendationService;
import com.studymate.technique.Technique;
import com.studymate.technique.TechniqueRepository;
import com.studymate.technique.TechniqueService;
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
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = GoalController.class)
@Import({
        SecurityConfig.class,
        AppUserDetailsService.class,
        GoalService.class,
        PlanGeneratorService.class,
        TechniqueService.class,
        RecommendationService.class,
        GlobalExceptionHandler.class,
        ClockConfig.class,
        WebConfig.class
})
class GoalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ZoneId studyZoneId;

    @MockBean
    private GoalRepository goalRepository;

    @MockBean
    private TopicRepository topicRepository;

    @MockBean
    private StudyTaskRepository studyTaskRepository;

    @MockBean
    private TechniqueRepository techniqueRepository;

    @MockBean
    private UserRepository userRepository;

    private AppUserDetails principal() {
        User u = new User("Ada", "ada@example.com", "hash");
        ReflectionTestUtils.setField(u, "id", 1L);
        return new AppUserDetails(u);
    }

    @Test
    void createGoalGeneratesTasksAndReturns201() throws Exception {
        LocalDate today = LocalDate.now(studyZoneId);
        Technique feynman = new Technique("feynman", "Feynman technique", "Explain simply.", "THEORY");

        when(techniqueRepository.findByCodeIgnoreCase("feynman")).thenReturn(Optional.of(feynman));
        when(goalRepository.findByUserIdAndStatus(1L, GoalStatus.ACTIVE)).thenReturn(List.of());
        when(goalRepository.save(any(Goal.class))).thenAnswer(inv -> {
            Goal g = inv.getArgument(0);
            ReflectionTestUtils.setField(g, "id", 10L);
            return g;
        });
        when(topicRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
        when(studyTaskRepository.saveAll(anyList())).thenAnswer(inv -> {
            List<StudyTask> tasks = inv.getArgument(0);
            long id = 100L;
            for (StudyTask t : tasks) {
                ReflectionTestUtils.setField(t, "id", id++);
            }
            return tasks;
        });

        CreateGoalRequest req = new CreateGoalRequest(
                "Master Algorithms",
                today.plusDays(4),
                60,
                "theory",
                "auto",
                List.of("Recursion", "Dynamic Programming")
        );

        mockMvc.perform(post("/api/goals")
                        .with(user(principal()))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.technique").value("feynman"))
                .andExpect(jsonPath("$.topics.length()").value(2))
                .andExpect(jsonPath("$.tasks.length()").value(2))
                .andExpect(jsonPath("$.tasks[0].plannedMinutes").value(25));
    }

    @Test
    void getActiveGoalReturns204WhenNoneExists() throws Exception {
        when(goalRepository.findFirstByUserIdAndStatusOrderByIdDesc(1L, GoalStatus.ACTIVE))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/goals/active").with(user(principal())))
                .andExpect(status().isNoContent());
    }
}
