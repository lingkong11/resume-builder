package com.resumebuilder.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumebuilder.llm.LlmFactory;
import com.resumebuilder.llm.LlmProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * LlmService 单元测试。
 * 验证业务服务层对各场景的封装逻辑。
 *
 * @author Lion
 */
class LlmServiceTest {

    private LlmService llmService;
    private LlmFactory llmFactory;
    private LlmProvider mockProvider;

    @BeforeEach
    void setUp() {
        llmFactory = mock(LlmFactory.class);
        ObjectMapper objectMapper = new ObjectMapper();
        llmService = new LlmService(llmFactory, objectMapper);

        // Mock Provider：返回固定文本
        mockProvider = mock(LlmProvider.class);
        when(mockProvider.chat(anyString(), anyString()))
                .thenReturn("Mock LLM Response");
        when(mockProvider.getType()).thenReturn("mock");
    }

    @Nested
    @DisplayName("optimizeResume() 测试")
    class OptimizeResumeTest {

        @Test
        @DisplayName("调用时传入系统提示词和用户提示词")
        void callsLlmFactory_WithPrompts() {
            when(llmFactory.getActiveProvider()).thenReturn(mockProvider);
            when(mockProvider.chat(anyString(), anyString())).thenReturn("优化建议");

            llmService.optimizeResume("{\"name\":\"test\"}");

            verify(llmFactory).getActiveProvider();
            verify(mockProvider).chat(anyString(), anyString());
        }

        @Test
        @DisplayName("返回非空结果")
        void returnsNonEmptyResult() {
            when(llmFactory.getActiveProvider()).thenReturn(mockProvider);

            String result = llmService.optimizeResume("{\"name\":\"test\"}");
            assertNotNull(result);
        }

        @Test
        @DisplayName("LLM异常时降级返回错误JSON")
        void llmException_ReturnsErrorJson() {
            when(llmFactory.getActiveProvider()).thenReturn(mockProvider);
            when(mockProvider.chat(anyString(), anyString()))
                    .thenThrow(new RuntimeException("API Error"));

            String result = llmService.optimizeResume("{\"name\":\"test\"}");
            assertTrue(result.contains("error"));
        }
    }

    @Nested
    @DisplayName("analyzeResume() 测试")
    class AnalyzeResumeTest {

        @Test
        @DisplayName("调用LLM分析简历")
        void callsLlm_WithResumeContent() {
            when(llmFactory.getActiveProvider()).thenReturn(mockProvider);
            when(mockProvider.chat(anyString(), anyString()))
                    .thenReturn("{\"dimensions\":{}}");

            llmService.analyzeResume("{\"basicInfo\":{}}");
            verify(mockProvider).chat(anyString(), contains("简历"));
        }

        @Test
        @DisplayName("返回非空结果")
        void returnsNonEmpty() {
            when(llmFactory.getActiveProvider()).thenReturn(mockProvider);
            when(mockProvider.chat(anyString(), anyString())).thenReturn("分析结果");

            String result = llmService.analyzeResume("{}");
            assertNotNull(result);
        }
    }

    @Nested
    @DisplayName("generateInterviewQuestions() 测试")
    class GenerateQuestionsTest {

        @Test
        @DisplayName("调用LLM生成面试问题")
        void callsLlm_WithResumeContent() {
            when(llmFactory.getActiveProvider()).thenReturn(mockProvider);
            when(mockProvider.chat(anyString(), anyString())).thenReturn("[]");

            llmService.generateInterviewQuestions("{\"basicInfo\":{}}");
            verify(mockProvider).chat(anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("generateAnswerAdvice() 测试")
    class GenerateAnswersTest {

        @Test
        @DisplayName("传入问题列表，生成回答建议")
        void callsLlm_WithQuestions() {
            when(llmFactory.getActiveProvider()).thenReturn(mockProvider);
            when(mockProvider.chat(anyString(), anyString())).thenReturn("建议内容");

            llmService.generateAnswerAdvice("[{\"question\":\"test\"}]");
            verify(mockProvider).chat(anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("getProviderInfo() 测试")
    class ProviderInfoTest {

        @Test
        @DisplayName("返回Provider状态和模型信息")
        void returnsStatusAndModels() {
            when(llmFactory.isEnabled()).thenReturn(true);
            when(llmFactory.getActiveProviderType()).thenReturn("mock");
            when(llmFactory.getProviderStatus()).thenReturn(Map.of("mock", true));
            when(llmFactory.listAvailableModels()).thenReturn(java.util.List.of());

            Map<String, Object> info = llmService.getProviderInfo();
            assertTrue(info.containsKey("enabled"));
            assertTrue(info.containsKey("activeProvider"));
            assertTrue(info.containsKey("status"));
        }
    }

    @Nested
    @DisplayName("parseJsonSafely() 测试")
    class ParseJsonTest {

        private LlmService serviceWithMapper;

        @BeforeEach
        void setUp() {
            ObjectMapper mapper = new ObjectMapper();
            serviceWithMapper = new LlmService(llmFactory, mapper);
        }

        @Test
        @DisplayName("有效JSON → 返回JsonNode")
        void validJson_ReturnsJsonNode() {
            JsonNode result = serviceWithMapper.parseJsonSafely("{\"name\":\"test\"}");
            assertNotNull(result);
            assertEquals("test", result.get("name").asText());
        }

        @Test
        @DisplayName("无效JSON → 返回null")
        void invalidJson_ReturnsNull() {
            JsonNode result = serviceWithMapper.parseJsonSafely("not a json");
            assertNull(result);
        }

        @Test
        @DisplayName("空字符串 → 解析失败返回null")
        void emptyString_ReturnsNull() {
            JsonNode result = serviceWithMapper.parseJsonSafely("");
            // 空字符串不符合JSON规范，parseJsonSafely应返回null
            assertNull(result);
        }
    }
}
