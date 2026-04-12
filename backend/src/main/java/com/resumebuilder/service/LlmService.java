package com.resumebuilder.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumebuilder.llm.LlmFactory;
import com.resumebuilder.llm.LlmProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Map;

/**
 * LLM 统一服务层。
 *
 * <p>封装 LLMFactory，对外提供各类业务场景的提示词模板和结果解析。
 * 所有与 LLM 的交互都经过此层，便于统一管理提示词、异常处理和降级逻辑。</p>
 *
 * <p>主要业务场景：
 * <ul>
 *   <li>简历优化 — 润色表达、量化成果</li>
 *   <li>简历诊断 — 多维度评分和建议</li>
 *   <li>面试问题生成 — 基于简历内容</li>
 *   <li>回答建议 — STAR法则结构化答案</li>
 * </ul>
 * </p>
 *
 * @author Lion
 * @since V2.0
 */
@Slf4j
@Service
public class LlmService {

    private final LlmFactory llmFactory;
    private final ObjectMapper objectMapper;

    public LlmService(LlmFactory llmFactory, ObjectMapper objectMapper) {
        this.llmFactory = llmFactory;
        this.objectMapper = objectMapper;
    }

    // ================================================================
    // 提示词模板（系统级）
    // ================================================================

    /** 简历优化系统提示词 */
    private static final String RESUME_OPTIMIZE_SYSTEM = """
            你是一位资深HR和职业顾问，擅长优化简历。你的任务是：
            1. 润色简历中的表达，使其更有力度
            2. 量化成果（用数字、数据说话）
            3. 突出个人贡献而非团队成果
            4. 修正语法和表达错误
            5. 保持真实，不夸大

            请以JSON格式返回优化后的简历内容，字段与原简历保持一致。
            """;

    /** 简历诊断系统提示词 */
    private static final String RESUME_ANALYZE_SYSTEM = """
            你是一位资深HR，负责诊断简历质量。请从以下维度评分（0-100）：
            1. structure（结构完整性）：必填项是否齐全，布局是否合理
            2. keywords（关键词密度）：行业术语、技术栈关键词是否充分
            3. expression（表达力）：动词使用是否精准，是否有量化数据
            4. competitiveness（竞争力）：与同岗位候选人相比的竞争力

            请返回JSON格式，包含overall总分、dimensions各维度分数、suggestions改进建议列表。
            """;

    /** 面试问题生成系统提示词 */
    private static final String INTERVIEW_QUESTIONS_SYSTEM = """
            你是一位面试官，根据简历内容生成最可能被问到的面试问题。
            请生成5-8个问题，覆盖以下类别：
            - 项目经历（必问）
            - 技术能力（根据简历中的技术栈）
            - 行为面试（团队协作、学习能力等）

            每个问题需标注：
            - category（类别）
            - question（问题内容）
            - difficulty（难度：easy/medium/hard）
            - frequency（出现频率：high/medium/low）

            返回JSON数组格式：{"questions": [...]}
            """;

    /** 回答建议系统提示词 */
    private static final String ANSWER_ADVICE_SYSTEM = """
            你是一位资深面试教练，为每个面试问题提供回答建议。
            请使用STAR法则（Situation-Task-Action-Result）结构化回答：
            1. 提供回答框架
            2. 给出具体示例回答
            3. 标注回答要点和注意事项

            返回JSON格式：{"questionId": 1, "framework": "STAR法则", "outline": [...], "sampleAnswer": "...", "tips": [...]}
            """;

    // ================================================================
    // 业务方法
    // ================================================================

    /**
     * 优化简历内容。
     *
     * @param resumeJson 用户简历的JSON字符串
     * @return LLM返回的优化建议或优化后内容
     */
    public String optimizeResume(String resumeJson) {
        String userPrompt = buildResumeOptimizePrompt(resumeJson);
        return callLlm(RESUME_OPTIMIZE_SYSTEM, userPrompt);
    }

    /**
     * 诊断简历质量并评分。
     *
     * @param resumeJson 简历JSON
     * @return 评分结果（JSON字符串）
     */
    public String analyzeResume(String resumeJson) {
        String userPrompt = "请分析以下简历：\n\n" + resumeJson;
        return callLlm(RESUME_ANALYZE_SYSTEM, userPrompt);
    }

    /**
     * 生成面试问题。
     *
     * @param resumeJson 简历JSON
     * @return 面试问题列表（JSON字符串）
     */
    public String generateInterviewQuestions(String resumeJson) {
        String userPrompt = "根据以下简历，生成最可能被问到的面试问题：\n\n" + resumeJson;
        return callLlm(INTERVIEW_QUESTIONS_SYSTEM, userPrompt);
    }

    /**
     * 生成回答建议。
     *
     * @param questionsJson 面试问题列表（JSON）
     * @return 回答建议（JSON字符串）
     */
    public String generateAnswerAdvice(String questionsJson) {
        String userPrompt = "请为以下面试问题提供回答建议：\n\n" + questionsJson;
        return callLlm(ANSWER_ADVICE_SYSTEM, userPrompt);
    }

    /**
     * 通用LLM调用入口。
     * 自动处理降级和异常，返回原文内容而非抛出错误。
     *
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户提示词
     * @return LLM响应文本
     */
    public String callLlm(String systemPrompt, String userPrompt) {
        try {
            LlmProvider provider = llmFactory.getActiveProvider();
            log.info("[LlmService] 调用Provider: {}, 模型: {}", provider.getType(),
                    llmFactory.isEnabled() ? "已启用" : "Mock模式");
            return provider.chat(systemPrompt, userPrompt);
        } catch (Exception e) {
            log.error("[LlmService] LLM调用失败，降级返回: {}", e.getMessage());
            // 降级返回错误提示，由调用方决定如何处理
            return "{\"error\": \"LLM服务暂时不可用，请稍后重试。\", \"detail\": \"" + e.getMessage() + "\"}";
        }
    }

    /**
     * 获取当前Provider状态信息。
     */
    public Map<String, Object> getProviderInfo() {
        return Map.of(
                "enabled", llmFactory.isEnabled(),
                "activeProvider", llmFactory.getActiveProviderType(),
                "status", llmFactory.getProviderStatus(),
                "models", llmFactory.listAvailableModels()
        );
    }

    // ================================================================
    // 私有辅助方法
    // ================================================================

    /**
     * 构建简历优化提示词。
     */
    private String buildResumeOptimizePrompt(String resumeJson) {
        StringBuilder sb = new StringBuilder();
        sb.append("请优化以下简历，要求：\n");
        sb.append("1. 润色语言表达，增强专业感和说服力\n");
        sb.append("2. 量化成果（添加百分比、具体数字）\n");
        sb.append("3. 突出个人贡献\n");
        sb.append("4. 保持内容真实，不夸大\n\n");
        sb.append("原始简历内容：\n");
        sb.append(resumeJson);
        return sb.toString();
    }

    /**
     * 尝试解析JSON，若失败返回原文。
     * 对空字符串和null做保护处理。
     */
    public JsonNode parseJsonSafely(String jsonStr) {
        if (jsonStr == null || jsonStr.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(jsonStr);
        } catch (JsonProcessingException e) {
            log.warn("[LlmService] JSON解析失败: {}", e.getMessage());
            return null;
        }
    }
}
