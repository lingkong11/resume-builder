# Resume Builder 简历生成系统

> 一个现代化的简历构建工具，支持实时预览、多模板切换、自动保存和PDF导出。

[![Java](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green)](https://spring.io/)
[![Vue](https://img.shields.io/badge/Vue-3-42b883)](https://vuejs.org/)
[![License](https://img.shields.io/badge/License-MIT-blue)]()

## ✨ 功能特性

- 📝 **智能表单** - 分模块填写（基本信息/教育/工作/项目/技能）
- 🎨 **多模板切换** - 经典/现代/创意三种风格
- 🌙 **主题切换** - 浅色/深色模式
- 💾 **自动保存** - 1.5秒防抖自动保存到后端
- 📄 **PDF导出** - 浏览器原生打印，无需后端渲染
- 🔐 **JWT认证** - 完整的登录/注册/Token刷新
- 🐳 **Docker部署** - 一键启动前后端+数据库

## 🏗️ 架构

```
┌─────────────┐     ┌─────────────┐     ┌──────────┐
│  Frontend   │────▶│  Backend    │────▶│  MySQL   │
│  Vue3 SPA   │ API │ Spring Boot │ JPA │  8.0     │
│  :3000      │     │  :3001      │     │  :3306   │
└─────────────┘     └─────────────┘     └──────────┘
```

## 🚀 快速开始

### Docker 一键启动

```bash
docker-compose up -d
```

访问 http://localhost:3000

### 本地开发

**后端**
```bash
cd backend
./mvnw spring-boot:run
```

**前端**
```bash
cd frontend
npm install
npm run dev
```

## 📁 项目结构

```
resume-builder/
├── backend/           # Spring Boot 后端
│   ├── src/main/java/
│   │   └── com/resumebuilder/
│   │       ├── config/      # 配置类
│   │       ├── controller/  # API接口
│   │       ├── service/     # 业务逻辑
│   │       ├── repository/  # 数据访问
│   │       ├── entity/      # 实体类
│   │       ├── dto/         # 数据传输
│   │       └── security/    # JWT认证
│   └── pom.xml
├── frontend/          # Vue 3 前端
│   ├── src/
│   │   ├── components/  # 组件
│   │   ├── views/       # 页面
│   │   ├── stores/      # Pinia状态
│   │   └── api/         # API封装
│   └── package.json
├── docker-compose.yml
└── README.md
```

## 🔧 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3 + Vite 5 + Tailwind CSS 3 + Pinia |
| 后端 | Java 17 + Spring Boot 3.2 + Spring Security |
| 数据库 | MySQL 8.0 |
| 认证 | JWT (jjwt 0.12) |
| 部署 | Docker + Nginx |

## 📝 API 文档

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/auth/register | POST | 用户注册 |
| /api/auth/login | POST | 用户登录 |
| /api/resume | GET/POST/PUT | 简历CRUD |
| /api/template | GET | 获取模板列表 |

## 🧪 测试

```bash
# 后端测试
cd backend && ./mvnw test

# 前端测试
cd frontend && npm run test
```

## 📄 文档

- [技术设计文档](TECH-DESIGN.md)
- [测试报告](TEST-REPORT.md)
- [工作日志](WORKLOG.md)

## 📜 License

MIT
