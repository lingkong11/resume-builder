package com.resumebuilder.llm.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.resumebuilder.llm.AbstractLlmProvider;
import com.resumebuilder.llm.LlmConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.*;

/**
 * Mock LLM Provider — 无API Key时的降级实现。
 *
 * <p>当用户未配置任何LLM API Key时，系统自动降级至此实现，
 * 返回基于模板规则生成的模拟数据，保证功能流程可正常演示。</p>
 *
 * @author Lion
 * @since V2.0
 */
@Slf4j
@Component
public class MockLlmProvider extends AbstractLlmProvider {

    private final ObjectMapper objectMapper;

    /** 预设面试题库 */
    private static final List<Map<String, String>> INTERVIEW_QUESTIONS = List.of(
            Map.of("category", "项目经历", "question", "请介绍一下你最近参与的项目，你在其中承担什么角色？", "difficulty", "medium", "frequency", "high"),
            Map.of("category", "技术能力", "question", "项目中遇到的最大技术挑战是什么？你是如何解决的？", "difficulty", "hard", "frequency", "high"),
            Map.of("category", "项目经历", "question", "你负责的项目有什么可量化的成果？", "difficulty", "medium", "frequency", "high"),
            Map.of("category", "技术能力", "question", "你最擅长的技术栈是什么？", "difficulty", "easy", "frequency", "medium"),
            Map.of("category", "行为面试", "question", "你和同事产生过技术分歧吗？如何处理的？", "difficulty", "medium", "frequency", "medium"),
            Map.of("category", "项目经历", "question", "如果重新做这个项目，你会做哪些改进？", "difficulty", "hard", "frequency", "low"),
            Map.of("category", "职业发展", "question", "你为什么想离开现在的公司？", "difficulty", "medium", "frequency", "high"),
            Map.of("category", "行为面试", "question", "你最近在学什么新技术？", "difficulty", "easy", "frequency", "low")
    );

    public MockLlmProvider(LlmConfig llmConfig) {
        super(llmConfig.getProviders().getMock());
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String chat(String systemPrompt, String userPrompt) {
        log.info("[MockLLM] 收到请求（当前为模拟数据，接入真实API Key后将返回真实结果）");

        // 空值保护
        if (userPrompt == null) {
            userPrompt = "";
        }
        if (systemPrompt == null) {
            systemPrompt = "";
        }

        String lower = userPrompt.toLowerCase();

        if (lower.contains("优化") || (lower.contains("简历") && lower.contains("raw"))) {
            return generateMockOptimizedResume(userPrompt);
        } else if (lower.contains("面试") || lower.contains("问题") || lower.contains("question")) {
            return generateMockInterviewQuestions(userPrompt);
        } else if (lower.contains("回答") || lower.contains("答案") || lower.contains("advice")) {
            return generateMockAnswerAdvice(userPrompt);
        } else if (lower.contains("评分") || lower.contains("诊断") || lower.contains("score")) {
            return generateMockScore(userPrompt);
        }

        return enhanceWithKeywords(userPrompt);
    }

    /**
     * 模拟简历优化：增强表达力度，量化成果。
     */
    private String generateMockOptimizedResume(String rawResume) {
        return "【简历优化建议】\n\n1. 【个人简介优化】\n原文：有5年开发经验\n优化：5年企业级系统开发经验，主导过3个百万级用户项目，系统可用性达99.9%\n\n2. 【工作描述优化】\n原文：负责系统开发和优化\n优化：设计并实现微服务架构，负责10+核心模块开发；通过Redis缓存优化，接口响应时间降低60%\n\n3. 【项目描述优化】\n原文：完成了订单系统\n优化：独立完成日订单量10万+的订单系统设计，采用分库分表方案，支持横向扩展，主流程处理时间小于50ms\n\n4. 【量化建议】\n- 性能提升：降低60%、提升3倍\n- 规模：支持10万+日活、服务100万用户\n- 效率：开发效率提升40%、上线周期缩短50%\n";
    }

    /**
     * 模拟面试问题生成。
     */
    private String generateMockInterviewQuestions(String rawContent) {
        try {
            ObjectNode result = objectMapper.createObjectNode();
            result.put("success", true);
            ArrayNode questions = result.putArray("questions");

            String lower = rawContent.toLowerCase();
            List<Map<String, String>> selected = new ArrayList<>();

            if (lower.contains("java") || lower.contains("spring")) {
                selected.add(INTERVIEW_QUESTIONS.get(1));
                selected.add(INTERVIEW_QUESTIONS.get(3));
            }
            if (lower.contains("项目") || lower.contains("project")) {
                selected.add(INTERVIEW_QUESTIONS.get(0));
                selected.add(INTERVIEW_QUESTIONS.get(2));
            }
            if (selected.isEmpty()) {
                selected.addAll(INTERVIEW_QUESTIONS.subList(0, 4));
            }

            for (int i = 0; i < Math.min(5, selected.size()); i++) {
                Map<String, String> q = selected.get(i);
                ObjectNode node = questions.addObject();
                node.put("id", i + 1);
                node.put("category", q.get("category"));
                node.put("question", q.get("question"));
                node.put("difficulty", q.get("difficulty"));
                node.put("frequency", q.get("frequency"));
            }

            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);
        } catch (Exception e) {
            return "{\"success\": false, \"error\": \"生成失败\"}";
        }
    }

    /**
     * 模拟回答建议。
     */
    private String generateMockAnswerAdvice(String rawContent) {
        return "【面试回答建议】\n\n1. 【STAR法则使用指南】\n无论回答什么问题，尽量用STAR结构：\n- S（Situation）：项目背景\n- T（Task）：你的职责\n- A（Action）：你具体做了什么\n- R（Result）：量化结果（用数字说话）\n\n2. 【常见问题回答模板】\n\nQ：自我介绍\n我叫XX，有X年XX经验。我擅长XX，目前关注XX。我最近做的项目是XX，实现了XX成果。\n\nQ：最大挑战\n在XX项目中遇到XX问题，通过XX方式解决，最终XX（量化结果）。\n\nQ：离职原因\n目前公司/项目组遇到XX瓶颈，我希望在XX方向有更大发展，这与贵公司的XX方向高度契合。\n\n3. 【注意事项】\n- 不要说前公司/前同事坏话\n- 用数字量化成果，不要只说做得很好\n- 突出个人贡献，不要说我们团队\n- 提前了解应聘公司的业务和技术栈\n";
    }

    /**
     * 模拟简历评分。
     */
    private String generateMockScore(String rawResume) {
        try {
            ObjectNode result = objectMapper.createObjectNode();
            result.put("success", true);

            ObjectNode dimensions = result.putObject("dimensions");
            dimensions.put("structure", 78);
            dimensions.put("keywords", 65);
            dimensions.put("expression", 72);
            dimensions.put("competitiveness", 70);

            result.put("overall", 71);

            ArrayNode suggestions = result.putArray("suggestions");
            suggestions.add("建议补充项目中的量化成果数据");
            suggestions.add("技能描述中增加行业关键词密度");
            suggestions.add("个人简介建议控制在3-5句话，突出核心优势");
            suggestions.add("每段工作经历建议用3-5个要点描述");

            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);
        } catch (Exception e) {
            return "{\"success\": false, \"error\": \"评分失败\"}";
        }
    }

    /**
     * 关键词增强：基础表达润色。
     */
    private String enhanceWithKeywords(String text) {
        if (text == null || text.isBlank()) return text;
        String enhanced = text
                .replace("负责", "主导 / 负责")
                .replace("完成", "独立完成 / 协作完成")
                .replace("开发", "设计开发 / 迭代开发");
        return "【内容优化】\n" + enhanced + "\n\n（提示：接入真实LLM后将返回更精准的优化结果）";
    }

    @Override
    public String getType() {
        return "mock";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
