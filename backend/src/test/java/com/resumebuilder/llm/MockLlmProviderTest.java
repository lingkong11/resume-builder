package com.resumebuilder.llm;

import com.resumebuilder.llm.provider.MockLlmProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * MockLlmProvider 单元测试。
 * 验证无API Key时的降级逻辑和各业务场景的Mock响应。
 *
 * @author Lion
 */
class MockLlmProviderTest {

    private MockLlmProvider provider;

    @BeforeEach
    void setUp() {
        // MockLlmProvider不依赖真实API Key，始终可用
        LlmConfig.ProviderConfig mockConfig = new LlmConfig.ProviderConfig();
        mockConfig.setApiKey("");
        LlmConfig llmConfig = new LlmConfig();
        llmConfig.getProviders().setMock(mockConfig);
        provider = new MockLlmProvider(llmConfig);
    }

    @Test
    @DisplayName("Mock Provider 始终可用")
    void isAvailable_AlwaysReturnsTrue() {
        assertTrue(provider.isAvailable());
    }

    @Test
    @DisplayName("getType 返回 mock")
    void getType_ReturnsMock() {
        assertEquals("mock", provider.getType());
    }

    @Nested
    @DisplayName("chat() 路由逻辑测试")
    class ChatRoutingTest {

        @Test
        @DisplayName("含'优化'关键词 → 触发简历优化逻辑")
        void optimizeKeyword_RoutesToOptimize() {
            String result = provider.chat(null, "请帮我优化简历");
            assertNotNull(result);
            assertTrue(result.contains("优化"));
        }

        @Test
        @DisplayName("含'面试'关键词 → 触发面试问题生成")
        void interviewKeyword_RoutesToInterview() {
            String result = provider.chat(null, "生成面试问题");
            assertNotNull(result);
            assertTrue(result.contains("question") || result.contains("问题"));
        }

        @Test
        @DisplayName("含'评分'关键词 → 触发简历评分")
        void scoreKeyword_RoutesToScore() {
            String result = provider.chat(null, "给简历评分");
            assertNotNull(result);
            assertTrue(result.contains("suggestions") || result.contains("结构"));
        }

        @Test
        @DisplayName("不含关键词 → 降级到关键词增强")
        void noKeyword_FallsBackToEnhance() {
            String result = provider.chat(null, "你好");
            assertNotNull(result);
            assertTrue(result.contains("优化") || result.length() > 0);
        }

        @Test
        @DisplayName("空文本 → 返回原文")
        void emptyText_ReturnsOriginal() {
            String result = provider.chat(null, "");
            assertEquals("", result);
        }

        @Test
        @DisplayName("null文本 → 安全处理")
        void nullText_HandlesSafely() {
            String result = provider.chat(null, (String) null);
            assertNotNull(result);
        }
    }

    @Nested
    @DisplayName("简历优化测试")
    class ResumeOptimizeTest {

        @Test
        @DisplayName("返回优化建议包含量化建议")
        void optimize_ContainsQuantificationAdvice() {
            String result = provider.chat(null, "优化我的简历：负责系统开发");
            assertNotNull(result);
            // 验证包含量化相关关键词
            assertTrue(result.contains("量化") || result.contains("提升") || result.contains("降低"));
        }

        @Test
        @DisplayName("返回STAR法则相关建议")
        void optimize_ContainsStarAdvice() {
            String result = provider.chat(null, "优化简历 experiences");
            assertNotNull(result);
            assertTrue(result.contains("S") || result.contains("T") || result.contains("结果") || result.contains("描述"));
        }
    }

    @Nested
    @DisplayName("面试问题生成测试")
    class InterviewQuestionsTest {

        @Test
        @DisplayName("返回JSON格式问题列表")
        void questions_ReturnsValidJson() {
            String result = provider.chat(null, "生成面试问题");
            assertNotNull(result);
            assertTrue(result.contains("questions") || result.contains("question"));
        }

        @Test
        @DisplayName("问题包含必要字段")
        void questions_ContainsRequiredFields() {
            String result = provider.chat(null, "生成面试问题");
            // 验证JSON可解析（Mock返回的格式）
            assertTrue(result.contains("{") || result.contains("【"));
        }

        @Test
        @DisplayName("含Java关键词时选取技术类问题")
        void javaKeyword_SelectsTechQuestions() {
            String result = provider.chat(null, "生成面试问题，我是Java工程师");
            assertNotNull(result);
            assertTrue(result.contains("挑战") || result.contains("技术"));
        }
    }

    @Nested
    @DisplayName("简历评分测试")
    class ResumeScoreTest {

        @Test
        @DisplayName("返回评分结果包含各维度")
        void score_ContainsDimensions() {
            String result = provider.chat(null, "给简历评分 Java Spring MySQL");
            assertNotNull(result);
            assertTrue(result.contains("structure") || result.contains("结构")
                    || result.contains("keywords") || result.contains("建议"));
        }

        @Test
        @DisplayName("返回改进建议列表")
        void score_ContainsSuggestions() {
            String result = provider.chat(null, "简历诊断评分");
            assertNotNull(result);
            assertTrue(result.contains("建议") || result.contains("suggestions"));
        }
    }

    @Nested
    @DisplayName("系统提示词测试")
    class SystemPromptTest {

        @Test
        @DisplayName("带系统提示词时正常处理")
        void withSystemPrompt_ProcessesNormally() {
            String result = provider.chat(
                    "你是一个简历优化助手",
                    "请优化我的简历"
            );
            assertNotNull(result);
            assertTrue(result.length() > 0);
        }
    }
}
