package com.resumebuilder.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumebuilder.dto.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 模板和分享控制器集成测试（V2.0 更新）。
 *
 * @author Lion
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TemplateAndShareControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String token;
    private static Long resumeId;
    private static String shareToken;

    private static final String MINIMAL_JSON = """
            {"basicInfo":{"name":"分享测试","position":"测试工程师"},"experiences":[],"projects":[],"education":[],"skills":[]}
            """;

    /** 每个测试类前创建独立用户，避免跨类依赖 */
    @BeforeAll
    static void initUser(@Autowired MockMvc mockMvc, @Autowired ObjectMapper objectMapper) throws Exception {
        RegisterRequest register = new RegisterRequest();
        register.setUsername("shareuser");
        register.setPassword("password123");
        register.setEmail("share@test.com");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isOk());

        LoginRequest login = new LoginRequest();
        login.setUsername("shareuser");
        login.setPassword("password123");

        var result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andReturn();

        token = objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();

        // 创建测试简历
        ResumeRequest req = new ResumeRequest();
        req.setTitle("分享测试简历");
        req.setDataJson(MINIMAL_JSON);
        req.setTemplateName("standard");
        req.setThemeColor("blue");

        var resumeResult = mockMvc.perform(post("/api/resume")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andReturn();

        resumeId = objectMapper.readTree(resumeResult.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    @Order(1)
    void testListTemplates() throws Exception {
        mockMvc.perform(get("/api/templates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(12));
    }

    @Test
    @Order(2)
    void testGetTemplateByName() throws Exception {
        mockMvc.perform(get("/api/templates/standard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.key").value("standard"))
                .andExpect(jsonPath("$.name").value("标准"))
                .andExpect(jsonPath("$.themes").isArray());
    }

    @Test
    @Order(3)
    void testGetNonExistentTemplate() throws Exception {
        mockMvc.perform(get("/api/templates/nonexistent"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(4)
    void testCreateShare() throws Exception {
        mockMvc.perform(post("/api/resume/" + resumeId + "/share")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.shareUrl").exists())
                .andExpect(jsonPath("$.isActive").value(true))
                .andDo(result -> {
                    shareToken = objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
                });
    }

    @Test
    @Order(5)
    void testViewSharedResume() throws Exception {
        mockMvc.perform(get("/api/share/" + shareToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("分享测试简历"));
    }

    @Test
    @Order(6)
    void testViewInvalidShareToken() throws Exception {
        mockMvc.perform(get("/api/share/invalidtoken123"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(7)
    void testCreateShareWithoutAuth() throws Exception {
        mockMvc.perform(post("/api/resume/" + resumeId + "/share"))
                .andExpect(status().isUnauthorized());
    }
}
