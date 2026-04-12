package com.resumebuilder.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.resumebuilder.dto.AnswerAdviceRequest;
import com.resumebuilder.dto.InterviewQuestionsRequest;
import com.resumebuilder.service.LlmService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/**
 * 面试助手控制器。
 *
 * <p>围绕用户痛点：面试不会表达、不知道怎么准备。
 *
 * <p>提供两大核心功能：
 * <ul>
 *   <li>生成面试问题 — 基于简历内容，预测HR最可能问的问题</li>
 *   <li>生成回答建议 — STAR法则结构化输出，给出示例答案</li>
 * </ul>
 *
 * @author Lion
 * @since V2.0
 */
@Slf4j
@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    private final LlmService llmService;

    public InterviewController(LlmService llmService) {
        this.llmService = llmService;
    }

    /**
     * 基于简历内容生成面试问题。
     *
     * <p>流程：
     * 1. 接收简历JSON
     * 2. 提取关键词（技术栈、项目经历）
     * 3. 调用LLM生成针对性问题
     * 4. 返回结构化问题列表（分类、难度、频率）
     */
    @PostMapping("/questions")
    public ResponseEntity<Map<String, Object>> generateQuestions(
            @Valid @RequestBody InterviewQuestionsRequest request) {

        log.info("[InterviewController] 生成面试问题，职位: {}", request.getTargetPosition());

        String result = llmService.generateInterviewQuestions(request.getResumeJson());

        // 尝试解析为结构化JSON
        JsonNode node = llmService.parseJsonSafely(result);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("data", node != null ? node : result);
        response.put("mode", node != null ? "llm" : "fallback");

        return ResponseEntity.ok(response);
    }

    /**
     * 基于面试问题生成回答建议。
     *
     * <p>采用STAR法则（Situation-Task-Action-Result）结构化输出：
     * - 每个问题给出回答框架
     * - 提供具体示例答案
     * - 标注回答要点和禁忌
     */
    @PostMapping("/answers")
    public ResponseEntity<Map<String, Object>> generateAnswers(
            @Valid @RequestBody AnswerAdviceRequest request) {

        log.info("[InterviewController] 生成回答建议，问题数: {}", request.getQuestionsJson().length());

        String result = llmService.generateAnswerAdvice(request.getQuestionsJson());

        JsonNode node = llmService.parseJsonSafely(result);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("data", node != null ? node : result);
        response.put("tips", List.of(
                "回答时多用数字量化成果",
                "突出个人贡献而非团队",
                "保持真诚，不熟悉的领域不要硬撑",
                "提前了解应聘公司的业务和产品"
        ));

        return ResponseEntity.ok(response);
    }
}
