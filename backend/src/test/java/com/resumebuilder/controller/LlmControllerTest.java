package com.resumebuilder.controller;

import com.resumebuilder.dto.LlmConfigRequest;
import com.resumebuilder.llm.LlmFactory;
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
import java.util.Map;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * LlmController 集成测试。
 *
 * @author Lion
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LlmControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LlmFactory llmFactory;

    @MockBean
    private LlmService llmService;

    @Test
    @DisplayName("未登录 → 401")
    void unauthenticated_Returns401() throws Exception {
        mockMvc.perform(get("/api/llm/config"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("获取配置 → 200")
    void getConfig_ReturnsOk() throws Exception {
        when(llmService.getProviderInfo()).thenReturn(Map.of(
                "enabled", true,
                "activeProvider", "mock",
                "status", Map.of("mock", true)
        ));

        mockMvc.perform(get("/api/llm/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.activeProvider").value("mock"));
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("获取模型列表 → 200")
    void getModels_ReturnsOk() throws Exception {
        when(llmService.getProviderInfo()).thenReturn(Map.of(
                "models", java.util.List.of(Map.of("type","mock","available",true))
        ));

        mockMvc.perform(get("/api/llm/models"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("切换Provider → 200")
    void switchProvider_ReturnsOk() throws Exception {
        LlmConfigRequest request = new LlmConfigRequest();
        request.setProvider("deepseek");

        mockMvc.perform(put("/api/llm/config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"provider\":\"deepseek\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.provider").value("deepseek"));
    }
}
