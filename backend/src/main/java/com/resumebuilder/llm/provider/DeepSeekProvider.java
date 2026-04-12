package com.resumebuilder.llm.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.resumebuilder.llm.AbstractLlmProvider;
import com.resumebuilder.llm.LlmConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * DeepSeek 系列模型适配器。
 * 支持 DeepSeek Chat/Reasoning 系列模型。
 * API格式与OpenAI兼容，直接复用请求结构，只需修改baseUrl和model配置。
 *
 * @author Lion
 * @since V2.0
 */
@Slf4j
@Component
public class DeepSeekProvider extends AbstractLlmProvider {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public DeepSeekProvider(LlmConfig llmConfig) {
        super(llmConfig.getProviders().getDeepseek());
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String chat(String systemPrompt, String userPrompt) {
        if (!isAvailable()) {
            log.warn("[DeepSeek] Provider不可用，API Key未配置");
            throw new RuntimeException("DeepSeek Provider未配置API Key");
        }

        try {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", config.getModel());
            requestBody.put("max_tokens", 2048);
            requestBody.put("temperature", 0.7);

            ArrayNode messages = requestBody.putArray("messages");
            if (systemPrompt != null && !systemPrompt.isBlank()) {
                ObjectNode systemMsg = messages.addObject();
                systemMsg.put("role", "system");
                systemMsg.put("content", systemPrompt);
            }
            ObjectNode userMsg = messages.addObject();
            userMsg.put("role", "user");
            userMsg.put("content", userPrompt);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + config.getApiKey());

            HttpEntity<String> entity = new HttpEntity<>(
                    objectMapper.writeValueAsString(requestBody), headers
            );

            String url = config.getBaseUrl() + "/chat/completions";
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class
            );

            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText();

        } catch (Exception e) {
            log.error("[DeepSeek] API调用失败: {}", e.getMessage(), e);
            throw new RuntimeException("DeepSeek API调用失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String getType() {
        return "deepseek";
    }

    @Override
    public boolean isAvailable() {
        return config != null && config.isEnabled() && hasValidApiKey();
    }
}
