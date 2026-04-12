package com.resumebuilder.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * 简历诊断服务。
 *
 * <p>基于规则引擎对简历进行多维度评分。
 * 当LLM服务不可用时，降级至此规则分析，保证系统始终可用。</p>
 *
 * <p>评分维度：
 * <ul>
 *   <li>structure（结构完整性）：基本信息、工作经历、技能等必填项是否齐全</li>
 *   <li>keywords（关键词密度）：技术栈、行业术语的覆盖程度</li>
 *   <li>expression（表达力）：动词使用、量化程度、数据支撑</li>
 *   <li>competitiveness（竞争力）：与市场同类候选人的对比</li>
 * </ul>
 * </p>
 *
 * @author Lion
 * @since V2.0
 */
@Slf4j
@Service
public class ResumeAnalyzerService {

    /** 关键词权重配置 */
    private static final Map<String, Integer> TECH_KEYWORDS = Map.ofEntries(
            Map.entry("Java", 10), Map.entry("Spring", 8), Map.entry("Spring Boot", 8),
            Map.entry("Spring Cloud", 8), Map.entry("MySQL", 7), Map.entry("Redis", 7),
            Map.entry("Docker", 6), Map.entry("Kubernetes", 6), Map.entry("K8s", 6),
            Map.entry("微服务", 8), Map.entry("分布式", 8), Map.entry("高并发", 8),
            Map.entry("Vue", 6), Map.entry("React", 6), Map.entry("Python", 6),
            Map.entry("Go", 6), Map.entry("DevOps", 5), Map.entry("CI/CD", 5),
            Map.entry("敏捷", 4), Map.entry("Scrum", 4)
    );

    /** 加分动词（强有力的表达） */
    private static final Set<String> STRONG_VERBS = Set.of(
            "主导", "设计", "构建", "优化", "提升", "降低", "增加", "实现",
            "lead", "design", "build", "optimize", "improve", "implement", "achieve"
    );

    /** 量化关键词 */
    private static final Set<String> QUANTIFIERS = Set.of(
            "%", "倍", "万", "千", "100", "1000", "10000", "50", "80", "99",
            "提升", "降低", "增长", "减少"
    );

    /**
     * 诊断简历并返回评分结果。
     *
     * @param resumeJson 简历JSON字符串
     * @return 诊断结果Map
     */
    public Map<String, Object> diagnoseResume(String resumeJson) {
        String content = resumeJson.toLowerCase();
        int structureScore = calcStructureScore(content);
        int keywordsScore = calcKeywordsScore(content);
        int expressionScore = calcExpressionScore(content);
        int competitivenessScore = calcCompetitivenessScore(content);
        int overall = Math.round((structureScore * 0.25f) + (keywordsScore * 0.25f)
                + (expressionScore * 0.25f) + (competitivenessScore * 0.25f));

        List<String> suggestions = generateSuggestions(
                structureScore, keywordsScore, expressionScore, competitivenessScore, content
        );

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("overall", overall);
        result.put("dimensions", Map.of(
                "structure", structureScore,
                "keywords", keywordsScore,
                "expression", expressionScore,
                "competitiveness", competitivenessScore
        ));
        result.put("suggestions", suggestions);
        result.put("analysisMode", "rule-based");

        log.info("[ResumeAnalyzer] 诊断完成，综合得分: {}", overall);
        return result;
    }

    /**
     * 计算结构完整性得分。
     * 检查各类必填区块是否存在且有内容。
     */
    private int calcStructureScore(String content) {
        int score = 0;
        int maxScore = 100;

        // 基本信息完整性
        if (containsAll(content, "name", "姓名")) score += 15;
        if (containsAny(content, "email", "邮箱", "mail")) score += 10;
        if (containsAny(content, "phone", "电话", "手机")) score += 10;
        if (containsAny(content, "position", "职位", "summary", "简介")) score += 10;

        // 核心区块
        if (containsAny(content, "experience", "工作经历", "工作经历")) score += 20;
        if (containsAny(content, "project", "项目经历", "项目")) score += 20;
        if (containsAny(content, "education", "教育", "学校")) score += 10;
        if (containsAny(content, "skill", "技能")) score += 15;

        return Math.min(score, maxScore);
    }

    /**
     * 计算关键词密度得分。
     */
    private int calcKeywordsScore(String content) {
        int found = 0;
        int total = TECH_KEYWORDS.size();

        for (String keyword : TECH_KEYWORDS.keySet()) {
            if (content.contains(keyword.toLowerCase())) {
                found++;
            }
        }

        // 密度 = 命中数 / 总关键词数
        int density = (found * 100) / total;
        // 映射到60-100分区间（5个以上关键词才开始有竞争力）
        return Math.min(100, Math.max(30, 30 + (density * 7)));
    }

    /**
     * 计算表达力得分。
     * 检查动词强度、量化程度。
     */
    private int calcExpressionScore(String content) {
        int score = 50; // 基础分

        // 检查强动词使用
        int verbCount = 0;
        for (String verb : STRONG_VERBS) {
            if (content.contains(verb)) verbCount++;
        }
        score += Math.min(verbCount * 5, 25); // 最多+25

        // 检查量化指标
        int quantCount = 0;
        for (String q : QUANTIFIERS) {
            if (content.contains(q)) quantCount++;
        }
        score += Math.min(quantCount * 3, 25); // 最多+25

        return Math.min(score, 100);
    }

    /**
     * 计算竞争力得分（粗估）。
     * 依据：经历数量、技术栈广度、量化程度。
     */
    private int calcCompetitivenessScore(String content) {
        int score = 40;

        // 经历数量加分
        int expCount = countOccurrences(content, "公司");
        int projCount = countOccurrences(content, "项目");
        score += Math.min(expCount * 8, 24);
        score += Math.min(projCount * 6, 18);

        // 年限估算（通过日期关键词）
        int yearIndicators = countOccurrences(content, "年");
        score += Math.min(yearIndicators * 2, 18);

        return Math.min(score, 100);
    }

    /**
     * 生成改进建议。
     */
    private List<String> generateSuggestions(int structure, int keywords,
            int expression, int competitiveness, String content) {
        List<String> suggestions = new ArrayList<>();

        if (structure < 70) {
            suggestions.add("建议完善简历基本结构，确保基本信息、工作经历、项目经验、教育背景齐全");
        }
        if (keywords < 65) {
            suggestions.add("建议在简历中增加更多技术关键词，如微服务、高并发、分布式等相关术语");
        }
        if (expression < 65) {
            suggestions.add("建议用强动词开头描述职责（主导、设计、优化），并在描述中添加具体数据");
        }
        if (competitiveness < 65) {
            suggestions.add("建议量化工作成果，例如：\"系统性能提升60%\"、\"日活用户增长至10万\"");
        }
        if (countOccurrences(content, "%") < 3) {
            suggestions.add("建议增加更多百分比或数字来量化成果，让简历更有说服力");
        }
        if (!containsAny(content, "GitHub", "github", "个人网站", "博客")) {
            suggestions.add("建议添加GitHub地址或个人技术博客链接，展示真实代码能力");
        }

        if (suggestions.isEmpty()) {
            suggestions.add("简历整体质量良好，建议针对目标岗位JD微调关键词");
        }

        return suggestions;
    }

    // ================================================================
    // 辅助方法
    // ================================================================

    private boolean containsAll(String content, String... keywords) {
        for (String kw : keywords) {
            if (!content.contains(kw.toLowerCase())) return false;
        }
        return true;
    }

    private boolean containsAny(String content, String... keywords) {
        for (String kw : keywords) {
            if (content.contains(kw.toLowerCase())) return true;
        }
        return false;
    }

    private int countOccurrences(String content, String keyword) {
        int count = 0;
        int idx = 0;
        while ((idx = content.indexOf(keyword.toLowerCase(), idx)) != -1) {
            count++;
            idx += keyword.length();
        }
        return count;
    }
}
