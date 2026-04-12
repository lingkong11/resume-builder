# TECH-DESIGN.md — 简历助手系统 V2

> 作者：Lion  
> 版本：V2.0  
> 更新日期：2026-04-11

---

## 系统定位

围绕求职用户三大痛点提供闭环解决方案：
- **痛点1**：简历不会写 → 简历上传解析 + AI 智能优化
- **痛点2**：面试不会表达 → 基于简历生成高频面试题 + 标准回答
- **痛点3**：不知道准备什么 → 简历诊断评分，多维度改进建议

---

## 架构图

```
┌──────────────────────────────────────────────────────────────┐
│                        Frontend (Vue3 SPA)                    │
│  ┌─────────────┐  ┌──────────────┐  ┌──────────────────────┐│
│  │ PDF上传解析  │  │ 简历编辑器    │  │  面试助手面板        ││
│  │ (pdf.js)   │  │ (实时预览)    │  │  (问题+答案)         ││
│  └─────────────┘  └──────────────┘  └──────────────────────┘│
│  ┌─────────────┐  ┌──────────────┐  ┌──────────────────────┐│
│  │ 简历诊断    │  │ 简历优化      │  │  分享管理            ││
│  │ (雷达图)   │  │ (LLM驱动)    │  │                      ││
│  └─────────────┘  └──────────────┘  └──────────────────────┘│
└────────────────────────────┬───────────────────────────────┘
                              │ REST API (JWT Auth)
┌─────────────────────────────▼───────────────────────────────┐
│                     Backend (Spring Boot 3)                    │
│  ┌──────────────────────────────────────────────────────────┐ │
│  │                   Controller 层（6个）                    │ │
│  │  ResumeController | AuthController | ShareController    │ │
│  │  LlmController | InterviewController | TemplateController│ │
│  └──────────────────────────┬───────────────────────────────┘ │
│  ┌──────────────────────────▼───────────────────────────────┐ │
│  │                   Service 层（7个）                       │ │
│  │  ResumeService | AuthService | ShareService |           │ │
│  │  LlmService（LLM工厂）| InterviewService |              │ │
│  │  ResumeAnalyzer（简历诊断）| ResumeOptimizer（简历优化）  │ │
│  └──────────────────────────┬───────────────────────────────┘ │
│  ┌──────────────────────────▼───────────────────────────────┐ │
│  │              LLM 适配器层（策略模式）                      │ │
│  │  LlmProvider（接口）                                      │ │
│  │  ├── OpenAiProvider（OpenAI GPT-4 系列）                 │ │
│  │  ├── DeepSeekProvider（DeepSeek 系列）                   │ │
│  │  └── MockLlmProvider（无API Key 时降级）                  │ │
│  └───────────────────────────────────────────────────────────┘ │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │                      Repository 层                        │ │
│  │  UserRepository | ResumeRepository | ShareRepository      │ │
│  └───────────────────────────────────────────────────────────┘ │
└──────────────────────────────┬───────────────────────────────┘
                               │
              ┌────────────────▼────────────────┐
              │         MySQL 8.0                │
              │  users | resumes | shares        │
              └─────────────────────────────────┘
```

---

## Tech Stack

| 层次 | 技术选型 | 说明 |
|------|---------|------|
| 前端框架 | Vue 3 + Vite 5 | 组合式 API (Composition API) |
| 状态管理 | Pinia | 轻量级，比 Vuex 更现代 |
| UI 样式 | Tailwind CSS 3 | 原子化 CSS，快速构建 |
| 后端框架 | Spring Boot 3 + Java 17 | LTS 版本，稳定可靠 |
| 安全认证 | Spring Security + JWT (jjwt 0.12) | 无状态认证 |
| 数据库 | MySQL 8.0 | 简历数据存储 |
| PDF 解析 | pdf.js (前端) | 客户端解析，无需后端依赖 |
| LLM 集成 | 策略模式工厂 | 支持 OpenAI / DeepSeek / Mock |
| 单元测试 | JUnit 5 + Mockito | 后端测试 |
| 前端测试 | Vitest | 前端组件测试 |
| 构建部署 | Maven + Docker | 一键构建镜像 |

---

## API 设计（扩展至 18 个端点）

| 方法 | 路径 | 认证 | 说明 |
|------|------|------|------|
| POST | /api/auth/register | 否 | 用户注册 |
| POST | /api/auth/login | 否 | 用户登录 |
| GET | /api/resume/list | 是 | 简历列表 |
| GET | /api/resume/{id} | 是 | 简历详情 |
| POST | /api/resume | 是 | 创建简历 |
| PUT | /api/resume/{id} | 是 | 更新简历 |
| DELETE | /api/resume/{id} | 是 | 删除简历 |
| POST | /api/resume/{id}/share | 是 | 创建分享链接 |
| GET | /api/share/{token} | 否 | 查看分享简历 |
| GET | /api/templates | 否 | 模板列表 |
| GET | /api/templates/{name} | 否 | 模板详情 |
| POST | /api/resume/optimize | 是 | **简历优化（LLM）** |
| POST | /api/resume/score | 是 | **简历诊断评分** |
| POST | /api/interview/questions | 是 | **生成面试问题** |
| POST | /api/interview/answers | 是 | **生成回答建议** |
| GET | /api/llm/models | 是 | **查询可用LLM模型** |
| PUT | /api/llm/config | 是 | **更新LLM配置（管理员）** |

---

## LLM 抽象层设计

### 设计模式：策略模式 + 工厂模式

```
LlmProvider（接口）
    ▲
    │
┌───┴──────────────────┐
▼                      ▼
OpenAiProvider    DeepSeekProvider   MockLlmProvider
```

### 配置结构（application.yml）

```yaml
llm:
  enabled: true
  default-provider: deepseek   # 当前默认
  timeout-ms: 30000
  providers:
    openai:
      api-key: ${OPENAI_API_KEY:}
      base-url: https://api.openai.com/v1
      model: gpt-4o
    deepseek:
      api-key: ${DEEPSEEK_API_KEY:}
      base-url: https://api.deepseek.com/v1
      model: deepseek-chat
    mock:
      enabled: true   # 无API Key时自动降级
```

### 调用流程

```
业务Service → LlmFactory.getProvider(type) → LlmProvider.chat(prompt)
                                              ↓
                                   OpenAiProvider / DeepSeekProvider
                                              ↓
                                   HTTP调用LLM API → 解析Response
```

---

## 数据模型

### 简历数据 JSON 结构（前端解析后）

```json
{
  "basicInfo": {
    "name": "张三",
    "position": "Java开发工程师",
    "email": "zhangsan@example.com",
    "phone": "138-0000-0000",
    "location": "北京",
    "website": "github.com/zhangsan",
    "summary": "5年Java开发经验..."
  },
  "experiences": [
    {
      "company": "XX科技",
      "position": "高级Java开发",
      "startDate": "2022-03",
      "endDate": "至今",
      "description": "负责核心系统架构设计..."
    }
  ],
  "projects": [...],
  "education": [...],
  "skills": [{"name": "Java", "level": 90}]
}
```

### 简历评分结构

```json
{
  "overall": 72,
  "dimensions": {
    "structure": 80,
    "keywords": 65,
    "expression": 70,
    "competitiveness": 75
  },
  "suggestions": [
    "建议补充项目中的量化成果（如：性能提升300%）",
    "技能关键词密度偏低，建议增加行业术语"
  ]
}
```

### 面试问题结构

```json
{
  "questions": [
    {
      "id": 1,
      "category": "项目经历",
      "question": "请介绍一下你最近做的项目，你在里面承担什么角色？",
      "difficulty": "medium",
      "frequency": "high"
    }
  ]
}
```

### 回答建议结构

```json
{
  "answers": [
    {
      "questionId": 1,
      "framework": "STAR法则",
      "outline": ["背景-S", "任务-T", "行动-A", "结果-R"],
      "sampleAnswer": "在XX项目中，我作为后端负责人...",
      "tips": ["用数字量化成果", "突出个人贡献而非团队"]
    }
  ]
}
```

---

## 数据库 Schema（不变）

### users
| 列名 | 类型 | 约束 |
|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT |
| username | VARCHAR(50) | UNIQUE, NOT NULL |
| password | VARCHAR(255) | NOT NULL (BCrypt) |
| email | VARCHAR(100) | UNIQUE |
| avatar | VARCHAR(255) | |
| created_at | DATETIME | |
| updated_at | DATETIME | |

### resumes
| 列名 | 类型 | 约束 |
|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT |
| user_id | BIGINT | FK → users, NOT NULL |
| title | VARCHAR(200) | NOT NULL |
| data_json | TEXT | NOT NULL (JSON格式) |
| template_name | VARCHAR(50) | DEFAULT 'standard' |
| theme_color | VARCHAR(30) | DEFAULT 'blue' |
| created_at | DATETIME | |
| updated_at | DATETIME | |

### shares
| 列名 | 类型 | 约束 |
|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT |
| resume_id | BIGINT | FK → resumes, NOT NULL |
| token | VARCHAR(64) | UNIQUE, NOT NULL |
| view_count | INT | DEFAULT 0 |
| is_active | BOOLEAN | DEFAULT true |
| created_at | DATETIME | |

---

## 关键设计决策

### 1. LLM 适配器策略模式
- 新增 `LlmProvider` 接口，屏蔽不同LLM的API差异
- `LlmFactory` 根据配置动态选择实现类
- 无API Key时自动降级到 `MockLlmProvider`，系统不崩溃

### 2. 前端 PDF 解析
- 使用 `pdf.js` 在浏览器端提取PDF文本
- 提取后由 LLM 解析为结构化 JSON，填充简历表单
- 解析失败时优雅降级，不阻塞用户操作

### 3. 简历 JSON 灵活存储
- 简历内容以 JSON 格式存 `data_json` 字段
- 不同模板字段略有差异，JSON 可自由扩展
- 前端负责模板渲染，保证所见即所得

### 4. 面试问答模块
- 问题基于简历关键词智能生成（LLM）
- 回答采用 STAR 法则结构化输出
- 支持按类别（项目/技术/行为）筛选

### 5. 简历诊断多维评分
- 结构完整性（必填项是否齐全）
- 关键词密度（行业术语覆盖率）
- 表达力评分（动词使用、量化程度）
- 竞争力评估（与目标职位的匹配度）

---

## 测试策略

| 测试类型 | 工具 | 覆盖率目标 |
|---------|------|-----------|
| 单元测试 | JUnit 5 + Mockito | ≥80%（Service层重点覆盖）|
| 集成测试 | SpringBootTest | 核心API全覆盖 |
| 前端单元测试 | Vitest | 组件逻辑覆盖 |

---

## 安全设计

- JWT Token：有效期24小时，Refresh Token 7天
- 密码：BCrypt 加密，强度校验
- 简历数据：用户隔离，跨用户访问拦截
- LLM API Key：环境变量注入，不硬编码
- 分享链接：Token随机生成，不可枚举

---

## 部署架构

```
用户浏览器
    │
    ▼
┌─────────────────┐
│   Nginx (HTTPS) │
│   静态资源+反向代理│
└────────┬────────┘
         │ /api  → Spring Boot (:3001)
         │ /     → Vue SPA dist
         ▼
┌─────────────────┐
│   MySQL 8.0     │
│   (:3306)       │
└─────────────────┘
```
