# DocFlow — 全平台文档管理系统

基于 [Gotenberg](https://github.com/gotenberg/gotenberg) 构建的企业级文档管理平台，支持 Web、macOS、Windows 三端，覆盖文档上传、预览、格式转换、PDF 编辑与安全分享。

## 技术栈

| 层次 | 技术 |
|------|------|
| **桌面端** | Tauri v2 (Rust + React) |
| **Web 前端** | React 19 + TypeScript + Vite + shadcn/ui |
| **后端** | Spring Boot 3.5 + Java 21 |
| **数据库** | PostgreSQL 16 |
| **缓存** | Redis 7 |
| **消息队列** | RabbitMQ |
| **对象存储** | MinIO (S3 兼容) |
| **文档转换引擎** | Gotenberg v8 (Docker) |
| **认证** | Spring Security + OAuth2 (微信/支付宝) + JWT |

## 核心功能

- **文档管理** — 上传、文件夹组织、搜索、回收站
- **格式转换** — 100+ 格式互转（Office / HTML / Markdown / URL → PDF 等）
- **PDF 编辑** — 合并、拆分、水印、加密、元数据读写、书签管理
- **在线预览** — PDF.js 渲染，Office 文档实时转 PDF 预览
- **多方式登录** — 手机号验证码、微信扫码、支付宝扫码，强制手机号绑定
- **分享协作** — 分享链接创建，支持密码、过期时间、权限控制
- **全平台** — Web 端 + macOS 桌面端 + Windows 桌面端

## 项目结构

```
docflow/
├── docflow-server/              # Spring Boot 后端（多模块）
│   ├── docflow-common/          # 公共：工具类、异常、常量
│   ├── docflow-auth/            # 认证：登录、JWT、手机号绑定
│   ├── docflow-document/        # 文档：CRUD、文件夹
│   ├── docflow-conversion/      # 转换：Gotenberg 集成、任务调度
│   ├── docflow-share/           # 分享：链接管理、访问控制
│   ├── docflow-storage/         # 存储：MinIO 适配
│   └── docflow-api/             # 聚合启动模块
├── docflow-frontend/            # 前端 Monorepo（pnpm + Turborepo）
│   ├── apps/
│   │   ├── web/                 # Web 端 React SPA
│   │   └── desktop-tauri/       # Tauri 桌面端
│   └── packages/
│       ├── ui/                  # 共享 UI 组件库
│       ├── core/                # 公共业务逻辑
│       └── shared/              # 类型定义、常量
├── gotenberg/                   # Gotenberg 源码（参考）
├── docs/
│   ├── SOLUTION_DESIGN.md       # 方案设计文档
│   └── EXECUTION_PLAN.md        # 执行计划
├── compose.yaml                 # Docker Compose 开发环境
└── README.md
```

## 快速开始

### 前置条件

- JDK 21+
- Node.js 22+
- pnpm 9+
- Docker & Docker Compose
- Rust (仅桌面端开发需要)

### 1. 启动基础设施

```bash
docker compose up -d
```

启动 PostgreSQL、Redis、RabbitMQ、MinIO、Gotenberg。

### 2. 启动后端

```bash
cd docflow-server
./gradlew :docflow-api:bootRun
```

API 服务运行在 `http://localhost:8080`，Swagger UI 在 `http://localhost:8080/swagger-ui.html`。

### 3. 启动前端

```bash
cd docflow-frontend
pnpm install
pnpm dev
```

Web 端运行在 `http://localhost:5173`。

### 4. 启动桌面端（可选）

```bash
cd docflow-frontend/apps/desktop-tauri
pnpm tauri dev
```

## Gotenberg 集成 API

DocFlow 封装了 Gotenberg 的完整能力，详见 [方案设计文档](docs/SOLUTION_DESIGN.md#2-gotenberg-能力分析)。

主要转换路由：

| 路由 | 功能 |
|------|------|
| `POST /forms/chromium/convert/url` | URL → PDF |
| `POST /forms/chromium/convert/html` | HTML → PDF |
| `POST /forms/chromium/convert/markdown` | Markdown → PDF |
| `POST /forms/libreoffice/convert` | Office 文档 → PDF |
| `POST /forms/pdfengines/merge` | 合并 PDF |
| `POST /forms/pdfengines/split` | 拆分 PDF |
| `POST /forms/pdfengines/watermark` | 添加水印 |
| `POST /forms/pdfengines/encrypt` | 加密 PDF |

## 文档

- [方案设计文档](docs/SOLUTION_DESIGN.md) — 系统架构、技术选型、功能模块设计
- [执行计划](docs/EXECUTION_PLAN.md) — Sprint 分解、任务清单、里程碑

## 许可

MIT License

---

*Powered by [Gotenberg](https://gotenberg.dev) · Built with Tauri + React + Spring Boot*
