# TECH-DESIGN.md — Resume Builder 简历生成系统

## Architecture
```
┌─────────────┐     ┌─────────────┐     ┌──────────┐
│  Frontend   │────▶│  Backend    │────▶│  MySQL   │
│  Vue3 SPA   │ API │  Spring Boot│ JPA │  8.0     │
│  :3000      │     │  :3001      │     │  :3306   │
└─────────────┘     └─────────────┘     └──────────┘
                          │
                    ┌─────┴──────┐
                    │  LLM API   │ (预留，当前mock)
                    └────────────┘
```

## Tech Stack
| Layer     | Technology                              |
|-----------|-----------------------------------------|
| Frontend  | Vue 3 + Vite 5 + Tailwind CSS 3 + Pinia |
| Backend   | Java 17 + Spring Boot 3 + Spring Security |
| Database  | MySQL 8.0                               |
| Auth      | JWT (jjwt 0.12)                         |
| PDF       | Browser print (window.print)            |
| Deploy    | Docker + Nginx                          |

## Data Flow
1. 用户填写表单 → 前端实时渲染预览
2. 自动保存（1.5s debounce）→ 后端 CRUD API
3. 切换模板/主题 → 动态组件渲染
4. 导出 PDF → window.print() 触发浏览器打印
5. 分享 → 生成唯一 token → 公开链接展示

## API Design (12 endpoints)
| Method   | Path                    | Auth | Description    |
|----------|-------------------------|------|----------------|
| POST     | /api/auth/register      | No   | 用户注册        |
| POST     | /api/auth/login         | No   | 用户登录        |
| GET      | /api/resume/list        | Yes  | 简历列表        |
| GET      | /api/resume/{id}        | Yes  | 简历详情        |
| POST     | /api/resume             | Yes  | 创建简历        |
| PUT      | /api/resume/{id}        | Yes  | 更新简历        |
| DELETE   | /api/resume/{id}        | Yes  | 删除简历        |
| POST     | /api/resume/{id}/share  | Yes  | 创建分享链接    |
| GET      | /api/share/{token}      | No   | 查看分享简历    |
| GET      | /api/templates          | No   | 模板列表        |
| POST     | /api/ai/generate        | Yes  | AI生成简历      |
| POST     | /api/ai/polish          | Yes  | AI润色内容      |

## Database Schema
### users
| Column     | Type         | Constraints              |
|------------|--------------|--------------------------|
| id         | BIGINT       | PK, AUTO_INCREMENT       |
| username   | VARCHAR(50)  | UNIQUE, NOT NULL         |
| password   | VARCHAR(255) | NOT NULL (BCrypt)        |
| email      | VARCHAR(100) | UNIQUE                   |
| avatar     | VARCHAR(255) |                          |
| created_at | DATETIME     |                          |
| updated_at | DATETIME     |                          |

### resumes
| Column       | Type         | Constraints              |
|--------------|--------------|--------------------------|
| id           | BIGINT       | PK, AUTO_INCREMENT       |
| user_id      | BIGINT       | FK → users, NOT NULL     |
| title        | VARCHAR(200) | NOT NULL                 |
| data_json    | TEXT         | NOT NULL (JSON格式简历)  |
| template_name| VARCHAR(50)  | DEFAULT 'standard'       |
| theme_color  | VARCHAR(30)  | DEFAULT 'blue'           |
| created_at   | DATETIME     |                          |
| updated_at   | DATETIME     |                          |

### shares
| Column     | Type         | Constraints              |
|------------|--------------|--------------------------|
| id         | BIGINT       | PK, AUTO_INCREMENT       |
| resume_id  | BIGINT       | FK → resumes, NOT NULL   |
| token      | VARCHAR(64)  | UNIQUE, NOT NULL         |
| view_count | INT          | DEFAULT 0                |
| is_active  | BOOLEAN      | DEFAULT true             |
| created_at | DATETIME     |                          |

## Key Design Decisions
1. **JSON存储简历数据** — 灵活适配不同模板字段，避免频繁表结构变更
2. **前端模板渲染** — Tailwind CSS 纯前端渲染，无需后端模板引擎
3. **自动保存** — 1.5s debounce，用户无感知
4. **PDF导出** — 使用浏览器原生 print，保证所见即所得
5. **AI预留** — 当前 mock 实现，接口设计已完成，接入 LLM 只需替换 AiController 中的实现
