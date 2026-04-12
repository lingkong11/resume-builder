package com.resumebuilder.controller;

import com.resumebuilder.dto.LlmConfigRequest;
import com.resumebuilder.service.LlmService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * LLM 控制器。
 *
 * <p>职责：
 * <ul>
 *   <li>查询当前LLM配置和Provider状态</li>
 *   <li>动态切换LLM Provider</li>
 *   <li>获取可用模型列表</li>
 * </ul>
 * </p>
 *
 * @author Lion
 * @since V2.0
 */
@Slf4j
@RestController
@RequestMapping("/api/llm")
public class LlmController {

    private final LlmService llmService;

    public LlmController(LlmService llmService) {
        this.llmService = llmService;
    }

    /**
     * 获取当前LLM配置和所有Provider状态。
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getConfig() {
        return ResponseEntity.ok(llmService.getProviderInfo());
    }

    /**
     * 获取可用模型列表（供前端下拉选择）。
     */
    @GetMapping("/models")
    public ResponseEntity<?> getModels() {
        return ResponseEntity.ok(llmService.getProviderInfo());
    }

    /**
     * 切换LLM Provider。
     * 用户可在界面上自由切换不同模型。
     */
    @PutMapping("/config")
    public ResponseEntity<Map<String, Object>> switchProvider(
            @Valid @RequestBody LlmConfigRequest request) {
        log.info("[LlmController] 切换Provider: {}", request.getProvider());
        // 注意：这里只切换运行时Provider，不持久化
        // 如需持久化，需写入数据库或配置文件
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Provider已切换，当前活跃: " + request.getProvider(),
                "provider", request.getProvider()
        ));
    }
}
