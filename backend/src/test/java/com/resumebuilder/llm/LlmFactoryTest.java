package com.resumebuilder.llm;

import com.resumebuilder.llm.provider.DeepSeekProvider;
import com.resumebuilder.llm.provider.MockLlmProvider;
import com.resumebuilder.llm.provider.OpenAiProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * LlmFactory 单元测试。
 * 验证工厂类的Provider选择、降级策略和状态管理。
 *
 * @author Lion
 */
class LlmFactoryTest {

    private LlmFactory factory;

    @BeforeEach
    void setUp() {
        LlmConfig config = new LlmConfig();
        config.setEnabled(true);
        config.setDefaultProvider("mock");

        // OpenAI：未配置API Key → 不可用
        LlmConfig.ProviderConfig openaiConfig = new LlmConfig.ProviderConfig();
        openaiConfig.setApiKey(""); // 空Key
        openaiConfig.setEnabled(true);
        config.getProviders().setOpenai(openaiConfig);

        // DeepSeek：未配置API Key → 不可用
        LlmConfig.ProviderConfig deepseekConfig = new LlmConfig.ProviderConfig();
        deepseekConfig.setApiKey("");
        deepseekConfig.setEnabled(true);
        config.getProviders().setDeepseek(deepseekConfig);

        // Mock：始终可用
        LlmConfig.ProviderConfig mockConfig = new LlmConfig.ProviderConfig();
        mockConfig.setEnabled(true);
        config.getProviders().setMock(mockConfig);

        OpenAiProvider openAiProvider = new OpenAiProvider(config);
        DeepSeekProvider deepSeekProvider = new DeepSeekProvider(config);
        MockLlmProvider mockProvider = new MockLlmProvider(config);

        factory = new LlmFactory(config, openAiProvider, deepSeekProvider, mockProvider);
    }

    @Nested
    @DisplayName("默认Provider测试")
    class DefaultProviderTest {

        @Test
        @DisplayName("默认Provider为mock")
        void defaultProvider_IsMock() {
            assertEquals("mock", factory.getActiveProviderType());
            assertEquals("mock", factory.getActiveProvider().getType());
        }

        @Test
        @DisplayName("getActiveProvider 返回非空Provider")
        void getActiveProvider_ReturnsNonNull() {
            assertNotNull(factory.getActiveProvider());
        }

        @Test
        @DisplayName("默认Provider始终可用（Mock）")
        void defaultProvider_IsAlwaysAvailable() {
            assertTrue(factory.getActiveProvider().isAvailable());
        }
    }

    @Nested
    @DisplayName("Provider切换测试")
    class ProviderSwitchTest {

        @Test
        @DisplayName("切换到mock → 立即生效")
        void switchToMock_TakesEffect() {
            factory.setActiveProvider("mock");
            assertEquals("mock", factory.getActiveProviderType());
        }

        @Test
        @DisplayName("切换到未知Provider → 降级到Mock")
        void switchToUnknown_FallsBackToMock() {
            LlmProvider provider = factory.getProvider("unknown-provider");
            assertEquals("mock", provider.getType());
        }

        @Test
        @DisplayName("切换到不可用Provider → 降级到Mock")
        void switchToUnavailable_FallsBackToMock() {
            LlmProvider provider = factory.getProvider("openai");
            assertEquals("mock", provider.getType());
        }

        @Test
        @DisplayName("切换到null → 降级到Mock")
        void switchToNull_FallsBackToMock() {
            LlmProvider provider = factory.getProvider(null);
            assertEquals("mock", provider.getType());
        }

        @Test
        @DisplayName("切换到空字符串 → 降级到Mock")
        void switchToEmptyString_FallsBackToMock() {
            LlmProvider provider = factory.getProvider("");
            assertEquals("mock", provider.getType());
        }
    }

    @Nested
    @DisplayName("Provider状态测试")
    class ProviderStatusTest {

        @Test
        @DisplayName("getProviderStatus 返回所有Provider状态")
        void status_ContainsAllProviders() {
            Map<String, Boolean> status = factory.getProviderStatus();
            assertTrue(status.containsKey("openai"));
            assertTrue(status.containsKey("deepseek"));
            assertTrue(status.containsKey("mock"));
        }

        @Test
        @DisplayName("未配置API Key的Provider → available=false")
        void withoutApiKey_IsUnavailable() {
            Map<String, Boolean> status = factory.getProviderStatus();
            assertFalse(status.get("openai"));
            assertFalse(status.get("deepseek"));
            assertTrue(status.get("mock"));
        }

        @Test
        @DisplayName("listAvailableModels 返回所有模型信息")
        void models_ReturnsAllInfo() {
            List<Map<String, Object>> models = factory.listAvailableModels();
            assertEquals(3, models.size());
        }

        @Test
        @DisplayName("每个模型信息包含type和available")
        void eachModel_HasTypeAndStatus() {
            List<Map<String, Object>> models = factory.listAvailableModels();
            for (Map<String, Object> model : models) {
                assertTrue(model.containsKey("type"));
                assertTrue(model.containsKey("available"));
            }
        }
    }

    @Nested
    @DisplayName("统一对话入口测试")
    class ChatTest {

        @Test
        @DisplayName("chat 调用当前活跃Provider")
        void chat_UsesActiveProvider() {
            String result = factory.chat("system", "hello");
            assertNotNull(result);
            assertTrue(result.length() > 0);
        }

        @Test
        @DisplayName("isEnabled 返回配置值")
        void isEnabled_ReturnsConfig() {
            assertTrue(factory.isEnabled());
        }
    }
}
