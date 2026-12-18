package com.studymate.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studymate.common.GlobalExceptionHandler;
import com.studymate.config.ClockConfig;
import com.studymate.config.SecurityConfig;
import com.studymate.config.WebConfig;
import com.studymate.user.PreferenceController;
import com.studymate.user.PreferenceService;
import com.studymate.user.User;
import com.studymate.user.UserPreferenceRepository;
import com.studymate.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, PreferenceController.class})
@Import({
        SecurityConfig.class,
        AuthService.class,
        AppUserDetailsService.class,
        PreferenceService.class,
        GlobalExceptionHandler.class,
        ClockConfig.class,
        WebConfig.class
})
class AuthControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private UserPreferenceRepository userPreferenceRepository;

    @Test
    void signupCreatesUserLogsInAndMeReturnsUser() throws Exception {
        when(userRepository.existsByEmailIgnoreCase("ada@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            ReflectionTestUtils.setField(u, "id", 1L);
            return u;
        });

        SignupRequest req = new SignupRequest("Ada Lovelace", "ada@example.com", "secret1234");
        MvcResult result = mockMvc.perform(post("/api/auth/signup")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ada Lovelace"))
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ada@example.com"));
    }

    @Test
    void signupRejectsShortPasswordWithValidationShape() throws Exception {
        SignupRequest req = new SignupRequest("Ada", "ada@example.com", "short");
        mockMvc.perform(post("/api/auth/signup")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void signupRejectsDuplicateEmailWith409() throws Exception {
        when(userRepository.existsByEmailIgnoreCase("ada@example.com")).thenReturn(true);

        SignupRequest req = new SignupRequest("Ada", "ada@example.com", "secret1234");
        mockMvc.perform(post("/api/auth/signup")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void loginAndLogoutLifecycle() throws Exception {
        User user = new User("Ada Lovelace", "ada@example.com", passwordEncoder.encode("secret1234"));
        ReflectionTestUtils.setField(user, "id", 7L);
        when(userRepository.findByEmailIgnoreCase("ada@example.com")).thenReturn(Optional.of(user));

        LoginRequest login = new LoginRequest("ada@example.com", "secret1234");
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        mockMvc.perform(post("/api/auth/logout").with(csrf()).session(session))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void loginWithBadCredentialsReturns401Json() throws Exception {
        User user = new User("Ada", "ada@example.com", passwordEncoder.encode("secret1234"));
        ReflectionTestUtils.setField(user, "id", 7L);
        when(userRepository.findByEmailIgnoreCase("ada@example.com")).thenReturn(Optional.of(user));

        LoginRequest bad = new LoginRequest("ada@example.com", "wrongpass");
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void unauthenticatedApiMeReturns401JsonNotRedirect() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void unauthenticatedProtectedPageRedirectsToSignin() throws Exception {
        mockMvc.perform(get("/index.jsp"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrlPattern("**/signin.jsp"));

        mockMvc.perform(get("/plan.jsp"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrlPattern("**/signin.jsp"));
    }

    @Test
    void postWithoutCsrfTokenIsRejected() throws Exception {
        LoginRequest login = new LoginRequest("ada@example.com", "secret1234");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isForbidden());
    }
}
