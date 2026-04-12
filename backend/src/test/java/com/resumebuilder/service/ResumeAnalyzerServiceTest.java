package com.resumebuilder.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ResumeAnalyzerService 单元测试。
 * 验证简历诊断规则引擎的各维度评分逻辑。
 *
 * @author Lion
 */
class ResumeAnalyzerServiceTest {

    private ResumeAnalyzerService analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new ResumeAnalyzerService();
    }

    /**
     * 完整的测试简历数据
     */
    private static final String COMPLETE_RESUME = """
            {
              "basicInfo": {
                "name": "张三",
                "position": "Java开发工程师",
                "email": "zhangsan@example.com",
                "phone": "138-0000-0000"
              },
              "experiences": [
                {"company": "XX科技", "position": "高级Java开发", "description": "主导微服务架构设计，系统QPS提升60%"}
              ],
              "projects": [
                {"name": "分布式调度平台", "description": "日处理任务100万，系统可用性99.99%"}
              ],
              "education": [
                {"school": "清华大学", "major": "计算机"}
              ],
              "skills": [
                {"name": "Java", "level": 90},
                {"name": "Spring", "level": 85},
                {"name": "MySQL", "level": 80}
              ]
            }
            """;

    private static final String EMPTY_RESUME = "{}";

    private static final String PARTIAL_RESUME = """
            {"basicInfo": {"name": "李四"}}
            """;

    @Nested
    @DisplayName("整体诊断测试")
    class DiagnoseResumeTest {

        @Test
        @DisplayName("完整简历 → 返回结构化结果")
        void completeResume_ReturnsStructuredResult() {
            Map<String, Object> result = analyzer.diagnoseResume(COMPLETE_RESUME);

            assertNotNull(result);
            assertTrue(result.containsKey("overall"));
            assertTrue(result.containsKey("dimensions"));
            assertTrue(result.containsKey("suggestions"));
            assertTrue(result.containsKey("analysisMode"));
        }

        @Test
        @DisplayName("空简历 → 仍然返回结果（低分）")
        void emptyResume_ReturnsLowScore() {
            Map<String, Object> result = analyzer.diagnoseResume(EMPTY_RESUME);

            assertNotNull(result);
            assertTrue(result.containsKey("overall"));
            assertTrue(result.containsKey("suggestions"));
            assertTrue(result.containsKey("dimensions"));

            @SuppressWarnings("unchecked")
            Map<String, Integer> dimensions = (Map<String, Integer>) result.get("dimensions");
            // 空简历各维度应较低
            assertTrue(dimensions.get("structure") < 50);
        }

        @Test
        @DisplayName("部分简历 → 给出针对性建议")
        void partialResume_ReturnsSpecificSuggestions() {
            Map<String, Object> result = analyzer.diagnoseResume(PARTIAL_RESUME);

            assertNotNull(result);
            @SuppressWarnings("unchecked")
            java.util.List<String> suggestions = (java.util.List<String>) result.get("suggestions");
            assertNotNull(suggestions);
            assertFalse(suggestions.isEmpty());
        }

        @Test
        @DisplayName("综合得分 = 四舍五入各维度加权平均")
        void overallScore_IsWeightedAverage() {
            Map<String, Object> result = analyzer.diagnoseResume(COMPLETE_RESUME);

            @SuppressWarnings("unchecked")
            Map<String, Integer> dimensions = (Map<String, Integer>) result.get("dimensions");
            // 实际实现使用 float 加权后 Math.round
            float expected = Math.round(
                    (dimensions.get("structure") * 0.25f)
                    + (dimensions.get("keywords") * 0.25f)
                    + (dimensions.get("expression") * 0.25f)
                    + (dimensions.get("competitiveness") * 0.25f)
            );

            assertEquals(expected, ((Number) result.get("overall")).intValue());
        }

        @Test
        @DisplayName("analysisMode 标识为 rule-based")
        void analysisMode_IsRuleBased() {
            Map<String, Object> result = analyzer.diagnoseResume(COMPLETE_RESUME);
            assertEquals("rule-based", result.get("analysisMode"));
        }
    }

    @Nested
    @DisplayName("结构完整性测试")
    class StructureScoreTest {

        @Test
        @DisplayName("完整简历结构分高")
        void completeResume_HighStructureScore() {
            Map<String, Object> result = analyzer.diagnoseResume(COMPLETE_RESUME);
            @SuppressWarnings("unchecked")
            Map<String, Integer> dimensions = (Map<String, Integer>) result.get("dimensions");
            assertTrue(dimensions.get("structure") >= 50);
        }

        @Test
        @DisplayName("仅有姓名 → 结构分较低")
        void minimalResume_LowStructureScore() {
            Map<String, Object> result = analyzer.diagnoseResume("{\"basicInfo\":{\"name\":\"test\"}}");
            @SuppressWarnings("unchecked")
            Map<String, Integer> dimensions = (Map<String, Integer>) result.get("dimensions");
            assertTrue(dimensions.get("structure") < 50);
        }

        @Test
        @DisplayName("各字段计数正确")
        void fieldCounting_Works() {
            // 含有关键词字段的简历
            String withFields = """
                    {"name":"test","email":"test@test.com","phone":"138","experience":"公司A","project":"项目B","education":"学校","skill":"技能"}
                    """;
            Map<String, Object> result = analyzer.diagnoseResume(withFields);
            @SuppressWarnings("unchecked")
            Map<String, Integer> dimensions = (Map<String, Integer>) result.get("dimensions");
            assertTrue(dimensions.get("structure") > 30);
        }
    }

    @Nested
    @DisplayName("关键词密度测试")
    class KeywordsScoreTest {

        @Test
        @DisplayName("含技术关键词 → 关键词分提升")
        void techKeywords_HigherScore() {
            Map<String, Object> result = analyzer.diagnoseResume(COMPLETE_RESUME);
            @SuppressWarnings("unchecked")
            Map<String, Integer> dimensions = (Map<String, Integer>) result.get("dimensions");
            assertTrue(dimensions.get("keywords") > 50);
        }

        @Test
        @DisplayName("无技术关键词 → 关键词分较低")
        void noKeywords_LowerScore() {
            Map<String, Object> result = analyzer.diagnoseResume(
                    "{\"basicInfo\":{\"name\":\"test\",\"email\":\"test@test.com\"}}"
            );
            @SuppressWarnings("unchecked")
            Map<String, Integer> dimensions = (Map<String, Integer>) result.get("dimensions");
            assertTrue(dimensions.get("keywords") < 70);
        }

        @Test
        @DisplayName("关键词密度有上限")
        void keywords_HasUpperBound() {
            // 大量重复关键词不应该超过100分
            String highKeyword = "Java Java Java Spring Spring MySQL MySQL Docker K8s 微服务 分布式 高并发 Redis Redis";
            Map<String, Object> result = analyzer.diagnoseResume(highKeyword);
            @SuppressWarnings("unchecked")
            Map<String, Integer> dimensions = (Map<String, Integer>) result.get("dimensions");
            assertTrue(dimensions.get("keywords") <= 100);
        }
    }

    @Nested
    @DisplayName("表达力测试")
    class ExpressionScoreTest {

        @Test
        @DisplayName("含强动词 → 表达分提升")
        void strongVerbs_HigherScore() {
            String withVerbs = "主导设计构建优化提升实现";
            Map<String, Object> result = analyzer.diagnoseResume(withVerbs);
            @SuppressWarnings("unchecked")
            Map<String, Integer> dimensions = (Map<String, Integer>) result.get("dimensions");
            assertTrue(dimensions.get("expression") >= 50);
        }

        @Test
        @DisplayName("含量化指标 → 表达分进一步提升")
        void quantifiers_FurtherBoostsScore() {
            String withQuantifiers = "提升60% 增长3倍 日活10万 响应时间降低50% QPS1000";
            Map<String, Object> result = analyzer.diagnoseResume(withQuantifiers);
            @SuppressWarnings("unchecked")
            Map<String, Integer> dimensions = (Map<String, Integer>) result.get("dimensions");
            // 有量化数据，表达力应该很高
            assertTrue(dimensions.get("expression") > 60);
        }

        @Test
        @DisplayName("表达力有上限")
        void expressionScore_HasUpperBound() {
            String superStrong = "主导主导主导主导提升提升提升提升60%60%60%3倍3倍3倍";
            Map<String, Object> result = analyzer.diagnoseResume(superStrong);
            @SuppressWarnings("unchecked")
            Map<String, Integer> dimensions = (Map<String, Integer>) result.get("dimensions");
            assertTrue(dimensions.get("expression") <= 100);
        }
    }

    @Nested
    @DisplayName("改进建议测试")
    class SuggestionsTest {

        @Test
        @DisplayName("空简历 → 给出结构完善建议")
        void emptyResume_SuggestsStructure() {
            Map<String, Object> result = analyzer.diagnoseResume(EMPTY_RESUME);
            @SuppressWarnings("unchecked")
            java.util.List<String> suggestions = (java.util.List<String>) result.get("suggestions");
            assertTrue(suggestions.size() >= 2);
            assertTrue(suggestions.stream().anyMatch(s ->
                    s.contains("完善") || s.contains("结构") || s.contains("关键词")));
        }

        @Test
        @DisplayName("缺少GitHub → 建议添加")
        void noGithub_SuggestsAdding() {
            Map<String, Object> result = analyzer.diagnoseResume(
                    "张三 Java工程师 负责系统开发"
            );
            @SuppressWarnings("unchecked")
            java.util.List<String> suggestions = (java.util.List<String>) result.get("suggestions");
            assertTrue(suggestions.stream().anyMatch(s ->
                    s.contains("GitHub") || s.contains("个人网站")));
        }

        @Test
        @DisplayName("缺少量化数据 → 建议量化")
        void noQuantifiers_SuggestsQuantification() {
            Map<String, Object> result = analyzer.diagnoseResume(
                    "负责系统开发，使用Java和Spring Boot"
            );
            @SuppressWarnings("unchecked")
            java.util.List<String> suggestions = (java.util.List<String>) result.get("suggestions");
            assertTrue(suggestions.stream().anyMatch(s ->
                    s.contains("量化") || s.contains("数字")));
        }

        @Test
        @DisplayName("高质量简历 → 建议积极")
        void highQualityResume_PositiveSuggestions() {
            Map<String, Object> result = analyzer.diagnoseResume(COMPLETE_RESUME);
            @SuppressWarnings("unchecked")
            java.util.List<String> suggestions = (java.util.List<String>) result.get("suggestions");
            assertNotNull(suggestions);
            assertFalse(suggestions.isEmpty());
        }
    }
}
