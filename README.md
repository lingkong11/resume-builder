# 简历助手系统 V2.0

> 作者：Lion  
> 版本：V2.0  
> 更新日期：2026-04-11

---

## 产品定位

围绕求职用户三大痛点提供闭环解决方案：
- **痛点1**：简历不会写 → PDF上传解析 + 智能优化
- **痛点2**：面试不会表达 → 高频面试题 + 标准回答建议
- **痛点3**：不知道怎么准备 → 多维度简历诊断评分

---

## 功能矩阵

| 功能 | 说明 |
|------|------|
| 📄 简历管理 | 创建、编辑、删除简历，8种模板实时预览 |
| 📤 PDF上传 | 前端解析PDF，提取结构化信息，自动填充简历 |
| ✨ 简历优化 | LLM驱动，润色表达，量化成果 |
| 📊 简历诊断 | 多维度评分（结构/关键词/表达力/竞争力） |
| 🎯 面试问题 | 基于简历智能预测HR高频问题 |
| 💡 回答建议 | STAR法则结构化回答 + 示例答案 |
| 🔗 分享管理 | 一键生成分享链接 |
| 🤖 模型切换 | 支持 OpenAI / DeepSeek / Mock 自由切换 |

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue3 + Vite5 + Tailwind CSS3 + Pinia + pdf.js |
| 后端 | Spring Boot 3 + Spring Security + JWT |
| 数据库 | MySQL 8.0 |
| LLM | 策略模式工厂（OpenAI / DeepSeek / Mock） |

---

## 快速开始

### 前置要求
- JDK 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8.0

### 1. 克隆 & 构建

```bash
cd backend
mvn clean package -DskipTests
```

### 2. 配置数据库

```sql
CREATE DATABASE resume_builder CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 配置 LLM（可选）

设置环境变量或修改 `application.yml`：

```bash
# OpenAI
export OPENAI_API_KEY=sk-xxxx

# DeepSeek
export DEEPSEEK_API_KEY=sk-xxxx
```

不配置则自动降级到 Mock 模式（演示数据）。

### 4. 启动后端

```bash
mvn spring-boot:run
# 端口：8080
```

### 5. 启动前端

```bash
cd frontend
npm install
npm run dev
# 端口：5173
```

### 6. Docker 部署

```bash
docker-compose up -d
```

---

## API 文档

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/login | 用户登录 |
| GET | /api/resume/list | 简历列表 |
| GET | /api/resume/{id} | 简历详情 |
| POST | /api/resume | 创建简历 |
| PUT | /api/resume/{id} | 更新简历 |
| DELETE | /api/resume/{id} | 删除简历 |
| POST | /api/resume/{id}/share | 创建分享链接 |
| POST | /api/resume/optimize | 简历优化 |
| POST | /api/resume/score | 简历诊断评分 |
| POST | /api/interview/questions | 生成面试问题 |
| POST | /api/interview/answers | 生成回答建议 |
| GET | /api/llm/models | 可用模型列表 |
| PUT | /api/llm/config | 切换LLM Provider |

---

## 目录结构

```
resume-builder/
├── backend/
│   └── src/main/java/com/resumebuilder/
│       ├── controller/    # REST控制器
│       ├── service/      # 业务逻辑
│       ├── llm/          # LLM适配层
│       │   └── provider/ # OpenAI/DeepSeek/Mock实现
│       ├── entity/       # JPA实体
│       ├── repository/   # 数据访问
│       ├── dto/          # 数据传输对象
│       ├── security/     # JWT安全
│       └── exception/    # 全局异常处理
├── frontend/
│   └── src/
│       ├── api/          # API封装
│       ├── stores/       # Pinia状态
│       ├── views/        # 页面视图
│       ├── components/   # 公共组件
│       └── templates/    # 简历模板
├── docs/                 # 文档
├── docker-compose.yml    # Docker部署
└── TECH-DESIGN.md        # 技术设计文档
```

---

## LLM 模型切换指南

### 配置文件（application.yml）

```yaml
llm:
  enabled: true
  default-provider: deepseek  # 切换默认模型
  providers:
    openai:
      api-key: ${OPENAI_API_KEY:}
      base-url: https://api.openai.com/v1
      model: gpt-4o
    deepseek:
      api-key: ${DEEPSEEK_API_KEY:}
      base-url: https://api.deepseek.com/v1
      model: deepseek-chat
```

### 添加新 Provider

1. 在 `llm/provider/` 下新建类，实现 `LlmProvider` 接口
2. 在 `LlmFactory` 中注册新 Provider
3. 在 `application.yml` 中添加配置

---

## MinIO 文件存储（PDF 上传/预览/下载）

### 安装 MinIO（单二进制，无需 Docker）

```powershell
# 下载（约 100MB）
Invoke-WebRequest -Uri "https://dl.min.io/server/minio/release/windows-amd64/minio.exe" -OutFile "D:\Install\minio.exe"

# 启动（后台运行）
D:\Install\minio.exe server D:\minio-data --console-address ":9001"

# 访问控制台：http://localhost:9001
# 账号：minioadmin / 密码：minioadmin
# 创建 Bucket：resumes
```

### 配置环境变量

```bash
set MINIO_ENDPOINT=http://localhost:9000
set MINIO_ACCESS_KEY=minioadmin
set MINIO_SECRET_KEY=minioadmin
set MINIO_BUCKET=resumes
```

或修改 `backend/src/main/resources/application.yml`：

```yaml
minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket-name: resumes
```

> **技术实现**: 后端使用纯 JDK `HttpClient` + AWS S3 Signature V4 签名协议，不依赖任何 MinIO SDK，零额外依赖。

---

## 首页（落地页）

访问 `http://localhost:5173/`（未登录用户）可直接看到：
- Hero 介绍区
- 6 大核心特性卡片
- 使用流程（3 步）
- 定价方案（免费/专业/企业）
- CTA 行动号召
- 页脚

已登录用户访问 `/` 自动跳转 Dashboard。

---

## 测试

```bash
cd backend
mvn test
```

覆盖率目标：≥80%（Service层和LLM层重点覆盖）

---

## License

MIT License - Lion
