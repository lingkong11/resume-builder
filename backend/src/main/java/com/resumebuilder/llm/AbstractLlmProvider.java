package com.resumebuilder.llm;

import lombok.extern.slf4j.Slf4j;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * LLM Provider 抽象基类。
 * 定义公共方法，子类只需实现核心的HTTP调用逻辑。
 *
 * @author Lion
 * @since V2.0
 */
@Slf4j
public abstract class AbstractLlmProvider implements LlmProvider {

    protected final LlmConfig.ProviderConfig config;

    protected AbstractLlmProvider(LlmConfig.ProviderConfig config) {
        this.config = config;
    }

    @Override
    public String chat(String prompt) {
        // 空文本保护：单参数调用时转为空字符串处理
        return chat(null, prompt != null ? prompt : "");
    }

    /**
     * 检查API Key是否有效（非空且非占位符）。
     */
    protected boolean hasValidApiKey() {
        return config != null
                && config.getApiKey() != null
                && !config.getApiKey().isBlank()
                && !config.getApiKey().startsWith("$");
    }

    /**
     * 构建Basic Auth头。
     */
    protected String buildBasicAuthHeader(String username, String password) {
        String auth = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(
                auth.getBytes(StandardCharsets.UTF_8)
        );
    }
}
