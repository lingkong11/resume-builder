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
 * ResumeController 集成测试（V2.0 更新）。
 *
 * @author Lion
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ResumeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String token;
    private static Long resumeId;

    private static final String RESUME_JSON = """
            {
              "basicInfo": {
                "name": "测试用户",
                "position": "前端开发工程师",
                "email": "test@test.com",
                "phone": "138-0000-0000",
                "location": "北京",
                "website": "github.com/test",
                "summary": "5年前端开发经验，擅长Vue和React。"
              },
              "experiences": [
                {
                  "company": "测试科技公司",
                  "position": "高级前端工程师",
                  "startDate": "2022-01",
                  "endDate": "至今",
                  "description": "负责核心产品前端架构设计和开发。"
                }
              ],
              "projects": [
                {
                  "name": "电商平台重构",
                  "role": "技术负责人",
                  "startDate": "2023-01",
                  "endDate": "2023-06",
                  "description": "使用Vue3重构电商平台前端，性能提升200%。",
                  "technologies": "Vue3, TypeScript, Pinia"
                }
              ],
              "education": [
                {
                  "school": "北京大学",
                  "major": "计算机科学",
                  "degree": "本科",
                  "startDate": "2015-09",
                  "endDate": "2019-06"
                }
              ],
              "skills": [
                {"name": "JavaScript", "level": 90},
                {"name": "Vue", "level": 85},
                {"name": "React", "level": 80}
              ]
            }
            """;

    /** 所有测试前创建测试用户 */
    @BeforeAll
    static void initUser(@Autowired MockMvc mockMvc, @Autowired ObjectMapper objectMapper) throws Exception {
        RegisterRequest register = new RegisterRequest();
        register.setUsername("resumeuser");
        register.setPassword("password123");
        register.setEmail("resume@test.com");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isOk());

        LoginRequest login = new LoginRequest();
        login.setUsername("resumeuser");
        login.setPassword("password123");

        var result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andReturn();

        token = objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    @Order(1)
    void testCreateResume() throws Exception {
        ResumeRequest request = new ResumeRequest();
        request.setTitle("测试简历 - 前端工程师");
        request.setDataJson(RESUME_JSON);
        request.setTemplateName("standard");
        request.setThemeColor("blue");

        mockMvc.perform(post("/api/resume")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("测试简历 - 前端工程师"))
                .andExpect(jsonPath("$.templateName").value("standard"))
                .andExpect(jsonPath("$.themeColor").value("blue"))
                .andDo(result -> {
                    resumeId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
                });
    }

    @Test
    @Order(2)
    void testListResumes() throws Exception {
        mockMvc.perform(get("/api/resume/list")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.title == '测试简历 - 前端工程师')]").exists());
    }

    @Test
    @Order(3)
    void testGetResumeById() throws Exception {
        mockMvc.perform(get("/api/resume/" + resumeId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(resumeId))
                .andExpect(jsonPath("$.dataJson").isString());
    }

    @Test
    @Order(4)
    void testUpdateResume() throws Exception {
        ResumeRequest request = new ResumeRequest();
        request.setTitle("更新后的简历");
        request.setDataJson(RESUME_JSON);
        request.setTemplateName("modern");
        request.setThemeColor("emerald");

        mockMvc.perform(put("/api/resume/" + resumeId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("更新后的简历"))
                .andExpect(jsonPath("$.templateName").value("modern"));
    }

    @Test
    @Order(5)
    void testDeleteResume() throws Exception {
        // 创建一个新简历用于删除
        ResumeRequest request = new ResumeRequest();
        request.setTitle("待删除简历");
        request.setDataJson(RESUME_JSON);

        var createResult = mockMvc.perform(post("/api/resume")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();

        Long newId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/resume/" + newId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        // 验证已删除
        mockMvc.perform(get("/api/resume/" + newId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(6)
    void testGetNonExistentResume() throws Exception {
        mockMvc.perform(get("/api/resume/99999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(7)
    void testCreateResumeValidation() throws Exception {
        ResumeRequest request = new ResumeRequest();
        request.setTitle("");  // 空标题
        request.setDataJson(RESUME_JSON);

        mockMvc.perform(post("/api/resume")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
