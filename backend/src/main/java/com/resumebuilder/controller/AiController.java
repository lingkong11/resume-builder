package com.resumebuilder.controller;

import com.resumebuilder.dto.*;
import com.resumebuilder.security.JwtUserDetails;
import com.resumebuilder.service.ResumeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateResume(@AuthenticationPrincipal JwtUserDetails user,
                                                              @RequestBody Map<String, String> request) {
        String position = request.get("position");
        if (position == null || position.isBlank()) {
            throw new RuntimeException("请提供职位名称");
        }

        // Mock AI generation — 实际接入 LLM API 替换
        Map<String, Object> resumeData = new LinkedHashMap<>();
        resumeData.put("basicInfo", Map.of(
                "name", "张三",
                "position", position,
                "email", "zhangsan@example.com",
                "phone", "138-0000-0000",
                "location", "北京",
                "website", "github.com/zhangsan",
                "summary", "拥有5年" + position + "经验的资深开发者，擅长系统架构设计和团队协作，具备丰富的项目实战经验。"
        ));

        List<Map<String, Object>> experiences = new ArrayList<>();
        experiences.add(Map.of(
                "company", "XX科技有限公司",
                "position", "高级" + position,
                "startDate", "2022-03",
                "endDate", "至今",
                "description", "负责核心系统架构设计与开发，带领5人团队完成多个重点项目交付。优化系统性能，QPS提升300%。引入微服务架构，实现系统模块化部署。"
        ));
        experiences.add(Map.of(
                "company", "YY互联网公司",
                "position", position,
                "startDate", "2019-07",
                "endDate", "2022-02",
                "description", "参与核心业务模块开发，独立完成订单系统和支付模块重构。编写单元测试覆盖率达到85%，推动CI/CD流程建设。"
        ));
        resumeData.put("experiences", experiences);

        List<Map<String, Object>> projects = new ArrayList<>();
        projects.add(Map.of(
                "name", "分布式任务调度平台",
                "role", "技术负责人",
                "startDate", "2023-01",
                "endDate", "2023-08",
                "description", "设计并实现基于Quartz的分布式任务调度系统，支持动态任务配置和弹性扩缩容。日均处理任务数超过100万，系统可用性达99.99%。",
                "technologies", "Java, Spring Boot, Redis, MySQL, Docker, K8s"
        ));
        resumeData.put("projects", projects);

        List<Map<String, Object>> education = new ArrayList<>();
        education.add(Map.of(
                "school", "XX大学",
                "major", "计算机科学与技术",
                "degree", "本科",
                "startDate", "2015-09",
                "endDate", "2019-06"
        ));
        resumeData.put("education", education);

        resumeData.put("skills", List.of(
                Map.of("name", "Java", "level", 90),
                Map.of("name", "Spring Boot", "level", 85),
                Map.of("name", "MySQL", "level", 85),
                Map.of("name", "Redis", "level", 80),
                Map.of("name", "Docker/K8s", "level", 75),
                Map.of("name", "系统设计", "level", 85)
        ));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("data", resumeData);
        response.put("message", "AI 简历已生成（当前为演示数据，接入 LLM 后将生成个性化内容）");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/polish")
    public ResponseEntity<Map<String, Object>> polishContent(@AuthenticationPrincipal JwtUserDetails user,
                                                              @RequestBody Map<String, String> request) {
        String content = request.get("content");
        if (content == null || content.isBlank()) {
            throw new RuntimeException("请提供需要润色的内容");
        }

        // Mock AI polish — 实际接入 LLM API 替换
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("original", content);
        response.put("polished", content + "（AI 润色版本 — 当前为演示，接入 LLM 后将提供专业优化）");
        response.put("message", "内容已润色（当前为演示数据，接入 LLM 后将提供专业润色）");
        return ResponseEntity.ok(response);
    }
}
