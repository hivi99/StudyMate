package com.studymate.technique;

import com.studymate.auth.AppUserDetailsService;
import com.studymate.common.GlobalExceptionHandler;
import com.studymate.config.ClockConfig;
import com.studymate.config.SecurityConfig;
import com.studymate.config.WebConfig;
import com.studymate.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TechniqueController.class)
@Import({
        SecurityConfig.class,
        AppUserDetailsService.class,
        TechniqueService.class,
        RecommendationService.class,
        GlobalExceptionHandler.class,
        ClockConfig.class,
        WebConfig.class
})
class TechniqueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TechniqueRepository techniqueRepository;

    @MockBean
    private UserRepository userRepository;

    @Test
    void listTechniquesIsPublicAndReturnsSteps() throws Exception {
        Technique pomodoro = new Technique("pomodoro", "Pomodoro", "Work in focused intervals.", "MIXED");
        pomodoro.getSteps().add(new TechniqueStep(pomodoro, 1, "Focus on this topic", "Work on one topic.", 25, false));
        pomodoro.getSteps().add(new TechniqueStep(pomodoro, 2, "Take a short break", "Step away.", 5, false));

        when(techniqueRepository.findAllByOrderByIdAsc()).thenReturn(List.of(pomodoro));

        mockMvc.perform(get("/api/techniques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("pomodoro"))
                .andExpect(jsonPath("$[0].steps[0].order").value(1))
                .andExpect(jsonPath("$[0].steps[0].minutes").value(25))
                .andExpect(jsonPath("$[0].steps[0].notesEnabled").value(false));
    }

    @Test
    void recommendationRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/recommendation").param("material", "theory"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @WithMockUser
    void recommendationMapsMaterialsToExpectedTechniques() throws Exception {
        when(techniqueRepository.findByCodeIgnoreCase("feynman"))
                .thenReturn(Optional.of(new Technique("feynman", "Feynman technique", "Explain simply.", "THEORY")));
        when(techniqueRepository.findByCodeIgnoreCase("active"))
                .thenReturn(Optional.of(new Technique("active", "Active recall", "Test yourself.", "PROBLEM")));
        when(techniqueRepository.findByCodeIgnoreCase("spaced"))
                .thenReturn(Optional.of(new Technique("spaced", "Spaced repetition", "Review at intervals.", "MEMORY")));
        when(techniqueRepository.findByCodeIgnoreCase("pomodoro"))
                .thenReturn(Optional.of(new Technique("pomodoro", "Pomodoro", "Focus intervals.", "MIXED")));

        mockMvc.perform(get("/api/recommendation").param("material", "theory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("feynman"))
                .andExpect(jsonPath("$.reason").value("best for understanding concepts by explaining them simply."));

        mockMvc.perform(get("/api/recommendation").param("material", "problem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("active"));

        mockMvc.perform(get("/api/recommendation").param("material", "memory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("spaced"));

        mockMvc.perform(get("/api/recommendation").param("material", "mixed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("pomodoro"));
    }

    @Test
    @WithMockUser
    void recommendationRejectsUnknownMaterial() throws Exception {
        mockMvc.perform(get("/api/recommendation").param("material", "unknown"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
