package com.resumebuilder.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {

    private static final Map<String, Object> templates = new LinkedHashMap<>();

    static {
        templates.put("standard", Map.of(
                "name", "标准", "description", "简洁专业的单栏模板",
                "category", "free", "themes", List.of("blue", "green", "gray", "red", "purple")
        ));
        templates.put("alpine", Map.of(
                "name", "Alpine", "description", "双色极简模板，支持暗黑模式",
                "category", "premium", "themes", List.of("white", "dark")
        ));
        templates.put("intro", Map.of(
                "name", "隆重介绍", "description", "特殊设计的个人简介模块",
                "category", "premium", "themes", List.of("yellow", "blue", "green")
        ));
        templates.put("artist", Map.of(
                "name", "黑客与画家", "description", "大胆独特魅力四射的设计",
                "category", "premium", "themes", List.of("hacker", "artist", "purple")
        ));
        templates.put("mono", Map.of(
                "name", "黑白", "description", "单色简约清晰的经典设计",
                "category", "free", "themes", List.of("black", "white")
        ));
        templates.put("neon", Map.of(
                "name", "霓虹", "description", "现代独树一帜的艺术设计模板",
                "category", "premium", "themes", List.of("pink", "cyan", "yellow")
        ));
        templates.put("column", Map.of(
                "name", "双翼", "description", "新颖别具一格的双栏设计",
                "category", "free", "themes", List.of("yellow", "blue", "green")
        ));
        templates.put("paper", Map.of(
                "name", "如梦令", "description", "双色简约别出心裁的中国风模板",
                "category", "free", "themes", List.of("yanzhi", "qingci", "moju")
        ));
        templates.put("modern", Map.of(
                "name", "大都会", "description", "现代符合Web标准的单栏模板",
                "category", "free", "themes", List.of("emerald", "blue", "slate")
        ));
        templates.put("pure", Map.of(
                "name", "极简主义", "description", "单色简洁极简主义者的福音",
                "category", "free", "themes", List.of("gray", "white", "black")
        ));
        templates.put("timeline", Map.of(
                "name", "时间线", "description", "独特新颖特别设计的时间线",
                "category", "free", "themes", List.of("slate", "blue", "green")
        ));
        templates.put("future", Map.of(
                "name", "头条", "description", "耳目一新的前卫用色以及头部设计",
                "category", "premium", "themes", List.of("yellow", "cyan", "pink")
        ));
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listTemplates() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Object> entry : templates.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("key", entry.getKey());
            item.putAll((Map<? extends String, ?>) entry.getValue());
            result.add(item);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{name}")
    public ResponseEntity<Map<String, Object>> getTemplate(@PathVariable String name) {
        Object template = templates.get(name);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("key", name);
        result.putAll((Map<? extends String, ?>) template);
        return ResponseEntity.ok(result);
    }
}
