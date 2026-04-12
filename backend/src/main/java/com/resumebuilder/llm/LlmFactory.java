package com.resumebuilder.llm;

import com.resumebuilder.llm.provider.DeepSeekProvider;
import com.resumebuilder.llm.provider.MockLlmProvider;
import com.resumebuilder.llm.provider.OpenAiProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LLM服务工厂。
 *
 * <p>职责：根据配置动态选择合适的LLM Provider，并对外提供统一调用入口。</p>
 *
 * <p>设计模式：
 * <ul>
 *   <li>工厂模式：统一创建Provider实例</li>
 *   <li>策略模式：运行时动态切换不同LLM实现</li>
 * </ul>
 * </p>
 *
 * @author Lion
 * @since V2.0
 */
@Slf4j
@Component
public class LlmFactory {

    private final LlmConfig llmConfig;
    private final OpenAiProvider openAiProvider;
    private final DeepSeekProvider deepSeekProvider;
    private final MockLlmProvider mockLlmProvider;
    private final Map<String, LlmProvider> providerCache = new ConcurrentHashMap<>();
    private volatile String activeProviderType;

    public LlmFactory(LlmConfig llmConfig,
                      OpenAiProvider openAiProvider,
                      DeepSeekProvider deepSeekProvider,
                      MockLlmProvider mockLlmProvider) {
        this.llmConfig = llmConfig;
        this.openAiProvider = openAiProvider;
        this.deepSeekProvider = deepSeekProvider;
        this.mockLlmProvider = mockLlmProvider;

        providerCache.put("openai", openAiProvider);
        providerCache.put("deepseek", deepSeekProvider);
        providerCache.put("mock", mockLlmProvider);
        this.activeProviderType = llmConfig.getDefaultProvider();
        log.info("[LlmFactory] 初始化完成，默认Provider: {}", activeProviderType);
    }

    /**
     * 获取当前激活的Provider实例。
     * 若不可用则自动降级到Mock。
     */
    public LlmProvider getActiveProvider() {
        return getProvider(activeProviderType);
    }

    /**
     * 根据类型获取指定Provider，不可用则降级Mock。
     */
    public LlmProvider getProvider(String type) {
        if (type == null || type.isBlank()) {
            type = "mock";
        }

        LlmProvider provider = providerCache.get(type.toLowerCase());
        if (provider == null) {
            log.warn("[LlmFactory] 未知的Provider类型: {}，降级到Mock", type);
            return mockLlmProvider;
        }

        if (provider.isAvailable()) {
            return provider;
        }

        log.warn("[LlmFactory] Provider [{}] 不可用（未配置API Key），降级到Mock", type);
        return mockLlmProvider;
    }

    /** 切换活跃Provider */
    public void setActiveProvider(String type) {
        this.activeProviderType = type;
        log.info("[LlmFactory] Provider已切换: {}", type);
    }

    /** 获取当前活跃的Provider类型 */
    public String getActiveProviderType() {
        return activeProviderType;
    }

    /** LLM功能是否启用 */
    public boolean isEnabled() {
        return llmConfig.isEnabled();
    }

    /** 所有Provider的可用状态 */
    public Map<String, Boolean> getProviderStatus() {
        return Map.of(
                "openai", openAiProvider.isAvailable(),
                "deepseek", deepSeekProvider.isAvailable(),
                "mock", mockLlmProvider.isAvailable()
        );
    }

    /** 可选模型列表（供前端展示） */
    public List<Map<String, Object>> listAvailableModels() {
        return List.of(
                Map.of("type", "openai",
                        "model", llmConfig.getProviders().getOpenai().getModel(),
                        "available", openAiProvider.isAvailable()),
                Map.of("type", "deepseek",
                        "model", llmConfig.getProviders().getDeepseek().getModel(),
                        "available", deepSeekProvider.isAvailable()),
                Map.of("type", "mock",
                        "model", "mock-mode",
                        "available", true)
        );
    }

    /** 统一对话入口 */
    public String chat(String systemPrompt, String userPrompt) {
        return getActiveProvider().chat(systemPrompt, userPrompt);
    }
}
