package com.resumebuilder.llm;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * LLM 配置属性类。
 * 绑定 application.yml 中的 llm.* 配置项。
 *
 * @author Lion
 * @since V2.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "llm")
public class LlmConfig {

    /** 是否启用LLM功能（关闭时强制走Mock） */
    private boolean enabled = true;

    /** 默认LLM提供商类型：openai | deepseek | mock */
    private String defaultProvider = "mock";

    /** LLM API调用超时时间（毫秒） */
    private int timeoutMs = 30000;

    /** 各提供商配置 */
    private Providers providers = new Providers();

    @Data
    public static class Providers {
        private ProviderConfig openai = new ProviderConfig();
        private ProviderConfig deepseek = new ProviderConfig();
        private ProviderConfig mock = new ProviderConfig();
    }

    @Data
    public static class ProviderConfig {
        /** API密钥（建议通过环境变量注入，不在配置文件中明文存储） */
        private String apiKey;

        /** LLM服务地址（OpenAI兼容格式） */
        private String baseUrl = "https://api.openai.com/v1";

        /** 模型名称 */
        private String model = "gpt-4o";

        /** 该提供商是否启用 */
        private boolean enabled = true;
    }
}
