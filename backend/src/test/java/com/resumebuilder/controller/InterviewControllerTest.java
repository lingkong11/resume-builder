package com.resumebuilder.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumebuilder.dto.InterviewQuestionsRequest;
import com.resumebuilder.llm.LlmFactory;
import com.resumebuilder.llm.LlmProvider;
import com.resumebuilder.service.LlmService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * InterviewController 集成测试。
 *
 * @author Lion
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InterviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LlmFactory llmFactory;

    @MockBean
    private LlmService llmService;

    private static final String RESUME_JSON = """
            {"basicInfo": {"name":"张三","position":"Java工程师"},"experiences":[],"projects":[],"education":[],"skills":[]}
            """;

    @Test
    @DisplayName("未登录 → 401")
    void unauthenticated_Returns401() throws Exception {
        mockMvc.perform(post("/api/interview/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeJson\":\"test\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("生成面试问题 → 200")
    void generateQuestions_ReturnsOk() throws Exception {
        // Mock LLM返回JSON格式问题
        when(llmService.generateInterviewQuestions(anyString()))
                .thenReturn("{\"questions\":[]}");

        InterviewQuestionsRequest request = new InterviewQuestionsRequest();
        request.setResumeJson(RESUME_JSON);

        mockMvc.perform(post("/api/interview/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("生成回答建议 → 200")
    void generateAnswers_ReturnsOk() throws Exception {
        when(llmService.generateAnswerAdvice(anyString()))
                .thenReturn("{\"answers\":[]}");

        String questionsJson = "{\"questions\":[{\"question\":\"test\"}]}";

        mockMvc.perform(post("/api/interview/answers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"questionsJson\":" + objectMapper.writeValueAsString(questionsJson) + "}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("空resumeJson → 400")
    void emptyResumeJson_Returns400() throws Exception {
        mockMvc.perform(post("/api/interview/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeJson\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
