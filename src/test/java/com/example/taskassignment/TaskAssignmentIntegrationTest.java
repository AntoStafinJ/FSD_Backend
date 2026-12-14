package com.example.taskassignment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.taskassignment.repository.TaskRepository;
import com.example.taskassignment.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskAssignmentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void cleanDb() {
        taskRepository.deleteAll();
        userRepository.deleteAll();
    }

    private record SessionCookies(Cookie xsrfCookie, String xsrfToken, Cookie accessCookie) {
    }

    private SessionCookies fetchCsrf() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        Cookie xsrfCookie = result.getResponse().getCookie("XSRF-TOKEN");
        assertThat(xsrfCookie).isNotNull();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return new SessionCookies(xsrfCookie, body.get("token").asText(), null);
    }

    private String registerUser(SessionCookies csrf, String name, String email, String password, String role)
            throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .cookie(csrf.xsrfCookie())
                        .header("X-XSRF-TOKEN", csrf.xsrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", name,
                                "email", email,
                                "password", password,
                                "role", role))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("id").asText();
    }

    private SessionCookies login(String email, String password) throws Exception {
        SessionCookies csrf = fetchCsrf();
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .cookie(csrf.xsrfCookie())
                        .header("X-XSRF-TOKEN", csrf.xsrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", password))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();
        Cookie accessCookie = result.getResponse().getCookie("accessToken");
        assertThat(accessCookie).isNotNull();
        assertThat(accessCookie.isHttpOnly()).isTrue();
        return new SessionCookies(csrf.xsrfCookie(), csrf.xsrfToken(), accessCookie);
    }

    @Test
    void rejectsUnauthenticatedAndMissingCsrf() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Test\",\"email\":\"a@b.com\",\"password\":\"Password@123\",\"role\":\"MEMBER\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void enforcesDateValidationRoleAccessAndEndToEndFlow() throws Exception {
        SessionCookies csrf = fetchCsrf();
        registerUser(csrf, "Manager One", "manager@test.com", "Password@123", "MANAGER");
        String member1Id = registerUser(csrf, "Member One", "member1@test.com", "Password@123", "MEMBER");
        String member2Id = registerUser(csrf, "Member Two", "member2@test.com", "Password@123", "MEMBER");

        SessionCookies managerSession = login("manager@test.com", "Password@123");
        SessionCookies member1Session = login("member1@test.com", "Password@123");
        SessionCookies member2Session = login("member2@test.com", "Password@123");

        // 1. Critical Business Rule: deadline earlier than assignmentDate must be rejected
        mockMvc.perform(post("/api/tasks")
                        .cookie(managerSession.xsrfCookie(), managerSession.accessCookie())
                        .header("X-XSRF-TOKEN", managerSession.xsrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Invalid Date Task",
                                "description", "Should fail",
                                "priority", "HIGH",
                                "assignmentDate", "2026-12-20",
                                "deadline", "2026-12-19",
                                "assignedToUserId", member1Id))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Task deadline must not be earlier than its assignment date"));

        // 2. MEMBER cannot create tasks
        mockMvc.perform(post("/api/tasks")
                        .cookie(member1Session.xsrfCookie(), member1Session.accessCookie())
                        .header("X-XSRF-TOKEN", member1Session.xsrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Unauthorized Task",
                                "assignmentDate", "2026-12-20",
                                "deadline", "2026-12-25",
                                "assignedToUserId", member1Id))))
                .andExpect(status().isForbidden());

        // 3. MANAGER creates valid task for Member One
        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                        .cookie(managerSession.xsrfCookie(), managerSession.accessCookie())
                        .header("X-XSRF-TOKEN", managerSession.xsrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Build Auth API",
                                "description", "Implement JWT + CSRF",
                                "priority", "CRITICAL",
                                "assignmentDate", "2026-12-20",
                                "deadline", "2026-12-25",
                                "assignedToUserId", member1Id))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.title").value("Build Auth API"))
                .andExpect(jsonPath("$.data.assignedTo.userId").value(member1Id))
                .andReturn();

        String taskId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // 4. Member One sees the task; Member Two sees 0 tasks and gets 403 on direct fetch
        mockMvc.perform(get("/api/tasks")
                        .cookie(member1Session.xsrfCookie(), member1Session.accessCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mockMvc.perform(get("/api/tasks")
                        .cookie(member2Session.xsrfCookie(), member2Session.accessCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));

        mockMvc.perform(get("/api/tasks/" + taskId)
                        .cookie(member2Session.xsrfCookie(), member2Session.accessCookie()))
                .andExpect(status().isForbidden());

        // 5. Member One updates progress; Member Two cannot
        mockMvc.perform(patch("/api/tasks/" + taskId + "/progress")
                        .cookie(member2Session.xsrfCookie(), member2Session.accessCookie())
                        .header("X-XSRF-TOKEN", member2Session.xsrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "IN_PROGRESS",
                                "progressPercentage", 50))))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/tasks/" + taskId + "/progress")
                        .cookie(member1Session.xsrfCookie(), member1Session.accessCookie())
                        .header("X-XSRF-TOKEN", member1Session.xsrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "IN_PROGRESS",
                                "progressPercentage", 60,
                                "progressNote", "JWT filter completed"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data.progressPercentage").value(60));

        // 6. MANAGER reassigns to Member Two and deletes
        mockMvc.perform(patch("/api/tasks/" + taskId + "/assign")
                        .cookie(managerSession.xsrfCookie(), managerSession.accessCookie())
                        .header("X-XSRF-TOKEN", managerSession.xsrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("assignedToUserId", member2Id))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assignedTo.userId").value(member2Id));

        mockMvc.perform(delete("/api/tasks/" + taskId)
                        .cookie(managerSession.xsrfCookie(), managerSession.accessCookie())
                        .header("X-XSRF-TOKEN", managerSession.xsrfToken()))
                .andExpect(status().isOk());
    }
}
