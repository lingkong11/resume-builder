package com.resumebuilder.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.resumebuilder.dto.ResumeOptimizeRequest;
import com.resumebuilder.security.JwtUserDetails;
import com.resumebuilder.service.LlmService;
import com.resumebuilder.service.ResumeAnalyzerService;
import com.resumebuilder.service.ResumeService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/**
 * 简历管理控制器。
 *
 * <p>职责：
 * <ul>
 *   <li>CRUD：简历的创建、查询、更新、删除</li>
 *   <li>简历优化 — LLM驱动，优化表达和量化成果</li>
 *   <li>简历诊断评分 — 多维度评分 + 改进建议</li>
 *   <li>PDF解析结果填充 — 前端上传PDF后，解析文本由此接口接收</li>
 * </ul>
 *
 * @author Lion
 * @since V2.0
 */
@Slf4j
@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    private final ResumeService resumeService;
    private final LlmService llmService;
    private final ResumeAnalyzerService resumeAnalyzerService;

    public ResumeController(ResumeService resumeService,
                           LlmService llmService,
                           ResumeAnalyzerService resumeAnalyzerService) {
        this.resumeService = resumeService;
        this.llmService = llmService;
        this.resumeAnalyzerService = resumeAnalyzerService;
    }

    /**
     * 获取当前用户的所有简历列表。
     */
    @GetMapping("/list")
    public ResponseEntity<?> list(@AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(resumeService.listResumes(user.getUserId()));
    }

    /**
     * 获取指定简历详情。
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@AuthenticationPrincipal JwtUserDetails user,
                                 @PathVariable Long id) {
        return ResponseEntity.ok(resumeService.getResume(user.getUserId(), id));
    }

    /**
     * 创建新简历。
     * 支持接收前端PDF解析后的结构化JSON。
     */
    @PostMapping
    public ResponseEntity<?> create(@AuthenticationPrincipal JwtUserDetails user,
                                    @Valid @RequestBody com.resumebuilder.dto.ResumeRequest request) {
        return ResponseEntity.ok(resumeService.createResume(user.getUserId(), request));
    }

    /**
     * 更新简历。
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@AuthenticationPrincipal JwtUserDetails user,
                                    @PathVariable Long id,
                                    @Valid @RequestBody com.resumebuilder.dto.ResumeRequest request) {
        return ResponseEntity.ok(resumeService.updateResume(user.getUserId(), id, request));
    }

    /**
     * 删除简历。
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@AuthenticationPrincipal JwtUserDetails user,
                                    @PathVariable Long id) {
        resumeService.deleteResume(user.getUserId(), id);
        return ResponseEntity.ok(Map.of("success", true, "message", "简历已删除"));
    }

    // ================================================================
    // V2 新增接口
    // ================================================================

    /**
     * 简历智能优化。
     *
     * <p>输入简历JSON，由LLM分析并提供优化建议：
     * - 润色表达（专业、有力度）
     * - 量化成果（数字说话）
     * - 结构优化（逻辑清晰）
     *
     * <p>返回优化建议（文本），前端可选择性采纳。
     */
    @PostMapping("/optimize")
    public ResponseEntity<Map<String, Object>> optimize(
            @AuthenticationPrincipal JwtUserDetails user,
            @Valid @RequestBody ResumeOptimizeRequest request) {

        log.info("[ResumeController] 简历优化，用户: {}, 目标职位: {}",
                user.getUsername(), request.getTargetPosition());

        String result = llmService.optimizeResume(request.getResumeJson());
        JsonNode node = llmService.parseJsonSafely(result);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("data", node != null ? node : Map.of("suggestions", result));
        response.put("mode", node != null ? "llm" : "text");

        return ResponseEntity.ok(response);
    }

    /**
     * 简历诊断评分。
     *
     * <p>多维度评估简历质量：
     * - 结构完整性
     * - 关键词密度
     * - 表达力度
     * - 竞争力评估
     *
     * <p>优先使用LLM评分；LLM不可用时降级到规则引擎。
     */
    @PostMapping("/score")
    public ResponseEntity<Map<String, Object>> scoreResume(
            @AuthenticationPrincipal JwtUserDetails user,
            @RequestBody Map<String, String> request) {

        log.info("[ResumeController] 简历评分，用户: {}", user.getUsername());
        String resumeJson = request.get("resumeJson");

        if (resumeJson == null || resumeJson.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("success", false, "error", "resumeJson不能为空")
            );
        }

        // 优先使用LLM评分
        String llmResult = llmService.analyzeResume(resumeJson);
        JsonNode node = llmService.parseJsonSafely(llmResult);

        // 如果LLM返回了结构化数据直接使用，否则降级到规则引擎
        Map<String, Object> scoreResult;
        String mode;
        if (node != null && node.has("dimensions")) {
            scoreResult = new LinkedHashMap<>();
            node.fields().forEachRemaining(e -> scoreResult.put(e.getKey(), e.getValue()));
            mode = "llm";
        } else {
            scoreResult = resumeAnalyzerService.diagnoseResume(resumeJson);
            mode = "rule-based";
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("data", scoreResult);
        response.put("mode", mode);

        return ResponseEntity.ok(response);
    }
}
