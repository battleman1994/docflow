# DocFlow 文档管理系统 — 方案设计文档

## 1. 项目概述

### 1.1 项目名称
**DocFlow** — 基于 Gotenberg 的全平台文档管理与转换系统

### 1.2 项目背景
Gotenberg 是一个成熟的开源文档转 PDF 引擎，提供 HTML/URL/Markdown/Office 文档（100+ 格式）转 PDF，以及 PDF 合并、拆分、水印、加密、元数据读写等核心能力。基于 Gotenberg 构建 DocFlow，可实现一站式文档管理、在线预览、格式转换与协作。

### 1.3 核心目标
- 全平台覆盖：Web 端 + macOS 桌面端 + Windows 桌面端
- 多方式登录：手机号验证码、微信扫码、支付宝扫码，强制绑定手机号
- 文档全生命周期管理：上传 → 预览 → 转换 → 编辑 → 分享 → 归档
- 高性能转换引擎：借助 Gotenberg 实现毫秒级文档格式转换

---

## 2. Gotenberg 能力分析

Gotenberg（v8）提供以下核心 API 路由：

### 2.1 文档转换接口

| 路由 | 功能 |
|------|------|
| `POST /forms/chromium/convert/url` | URL → PDF |
| `POST /forms/chromium/convert/html` | HTML → PDF |
| `POST /forms/chromium/convert/markdown` | Markdown → PDF |
| `POST /forms/chromium/screenshot/url` | URL 截图 |
| `POST /forms/chromium/screenshot/html` | HTML 截图 |
| `POST /forms/chromium/screenshot/markdown` | Markdown 截图 |
| `POST /forms/libreoffice/convert` | Office 文档 → PDF（100+ 格式） |
| `POST /forms/pdfengines/convert` | PDF → PDF/A, PDF/UA |

### 2.2 PDF 操控接口

| 路由 | 功能 |
|------|------|
| `POST /forms/pdfengines/merge` | 合并多个 PDF |
| `POST /forms/pdfengines/split` | 拆分 PDF（按页/区间） |
| `POST /forms/pdfengines/flatten` | 扁平化表单 |
| `POST /forms/pdfengines/rotate` | 旋转页面 |
| `POST /forms/pdfengines/encrypt` | 加密 PDF |
| `POST /forms/pdfengines/watermark` | 添加水印 |
| `POST /forms/pdfengines/stamp` | 添加图章叠加 |
| `POST /forms/pdfengines/embed` | 嵌入文件 |
| `POST /forms/pdfengines/metadata/read` | 读取元数据 |
| `POST /forms/pdfengines/metadata/write` | 写入元数据 |
| `POST /forms/pdfengines/bookmarks/read` | 读取书签 |
| `POST /forms/pdfengines/bookmarks/write` | 写入书签 |

### 2.3 技术特性
- **语言**：Go 1.26，Echo Web 框架
- **部署**：Docker 容器化，`docker run gotenberg/gotenberg:8`
- **扩展**：模块化架构（类似 CaddyServer），支持自定义模块
- **可观测**：OpenTelemetry 追踪 + Prometheus 指标
- **安全**：Basic Auth、TLS、IP 黑白名单、下载域名过滤

---

## 3. 系统架构

### 3.1 总体架构

```
┌─────────────────────────────────────────────────────────────┐
│                     客户端层 (Client Layer)                   │
├──────────────┬──────────────┬─────────────────────────────────┤
│  macOS App   │  Windows App │  Web App (Browser)              │
│  (Tauri)     │  (Tauri)     │  (React SPA)                    │
│  Rust+React  │  Rust+React  │  React + shadcn/ui              │
└──────────────┴──────────────┴─────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    API 网关层 (Gateway)                       │
│                    Nginx / Spring Cloud Gateway               │
│          限流 · 鉴权 · 路由 · 日志 · 跨域                      │
└─────────────────────────────────────────────────────────────┘
                              │
              ┌───────────────┼───────────────┐
              ▼               ▼               ▼
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────────┐
│  认证服务        │ │  业务服务        │ │  转换服务            │
│  (Spring Boot)  │ │  (Spring Boot)  │ │  (Spring Boot)      │
│                 │ │                 │ │                     │
│ · 手机号登录     │ │ · 文档 CRUD      │ │ · Gotenberg 调度     │
│ · 微信扫码登录   │ │ · 文件夹管理     │ │ · 转换任务队列       │
│ · 支付宝登录     │ │ · 权限控制       │ │ · 格式映射          │
│ · JWT 令牌      │ │ · 搜索           │ │ · 转换状态回调       │
│ · 手机号绑定     │ │ · 分享链接       │ │ · 批量处理          │
└─────────────────┘ └─────────────────┘ └─────────────────────┘
                              │               │
              ┌───────────────┼───────────────┘
              ▼               ▼
┌──────────────────────┐ ┌──────────────────────┐
│  PostgreSQL           │ │  MinIO / S3           │
│  · 用户表             │ │  · 原始文件存储        │
│  · 文档元数据表        │ │  · 转换结果存储        │
│  · 分享记录表          │ │  · 缩略图             │
│  · 操作日志表          │ │                      │
└──────────────────────┘ └──────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│              基础设施 (Infrastructure)                        │
│                                                             │
│  ┌───────────┐  ┌───────────┐  ┌──────────────────────────┐ │
│  │  Redis    │  │ RabbitMQ  │  │  Docker: Gotenberg        │ │
│  │  · 会话   │  │  · 异步   │  │  · 文档转换引擎           │ │
│  │  · 缓存   │  │  · 队列   │  │  · Chromium + LibreOffice│ │
│  │  · 限流   │  │           │  │  · PDF 引擎              │ │
│  └───────────┘  └───────────┘  └──────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

### 3.2 技术选型

| 层次 | 技术 | 选型理由 |
|------|------|---------|
| **桌面端** | Tauri v2 (Rust + React) | 比 Electron 小 20x 体积，Rust 系统调用安全，单一 React UI 代码库共享 |
| **Web 端** | React 19 + Vite + shadcn/ui | 组件化生态成熟，与 Tauri 共 享 UI 层，shadcn/ui 设计质量高 |
| **路由** | React Router v7 | 声明式路由，支持 SPA 和 SSR |
| **状态管理** | Zustand | 轻量、TS 友好、无 Provider 包裹 |
| **后端** | Spring Boot 3.5 + Java 21 | 企业级生态，安全框架成熟，多模块架构支持好 |
| **认证** | Spring Security + OAuth2 | 微信/支付宝登录均基于 OAuth2 协议 |
| **ORM** | Spring Data JPA (Hibernate) | 类型安全，迁移工具 Flyway |
| **数据库** | PostgreSQL 16 | JSONB 支持、全文搜索、ACID |
| **缓存** | Redis 7 | 会话管理、验证码存储、热点数据缓存 |
| **消息队列** | RabbitMQ | 转换任务异步化、削峰填谷、失败重试 |
| **对象存储** | MinIO (兼容 S3) | 自建成本低、S3 API 标准、支持公有云迁移 |
| **文档转换** | Gotenberg v8 (Docker) | 成熟稳定、API 简洁、100+ 格式支持 |
| **部署** | Docker Compose → K8s | 渐进式：开发用 Compose，生产迁移 K8s |

---

## 4. 功能模块设计

### 4.1 用户认证模块

```
注册流程：
  选择登录方式（手机号 / 微信 / 支付宝）
  → 授权认证 → 检查是否绑定手机号
  → 未绑定 → 跳转手机号绑定页 → 验证码校验 → 完成绑定
  → 已绑定 → 直接登录 → 签发 JWT
```

**关键设计**：
- 微信登录通过微信开放平台 OAuth2，支付宝通过支付宝开放平台 OAuth2
- 手机号登录采用阿里云短信 / 腾讯云短信服务下发验证码（有效期 5 分钟）
- 所有账号（无论首次登录方式）**强制绑定手机号**作为主键标识
- JWT Token 含 `userId + phone`，有效期 7 天，RefreshToken 30 天
- 第三方登录后若未绑定手机号，前端拦截路由，仅允许访问绑定页面

**数据模型**：
```sql
CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    phone       VARCHAR(20) UNIQUE NOT NULL,  -- 手机号（主标识）
    nickname    VARCHAR(64),
    avatar_url  VARCHAR(512),
    wechat_union_id  VARCHAR(128) UNIQUE,     -- 微信 UnionID
    alipay_user_id   VARCHAR(128) UNIQUE,     -- 支付宝 UserID
    created_at  TIMESTAMPTZ DEFAULT NOW(),
    updated_at  TIMESTAMPTZ DEFAULT NOW()
);
```

### 4.2 文档管理模块

**核心实体**：
- **Document**：文档（标题、格式、大小、创建者、文件夹、标签）
- **Folder**：文件夹（树形结构）
- **Conversion**：转换任务（源格式 → 目标格式、状态、结果文件）
- **ShareLink**：分享链接（DocID、过期时间、权限：只读/可编辑）

**主要 API**：
```
POST   /api/v1/documents         上传文档
GET    /api/v1/documents         文档列表（分页、排序、筛选）
GET    /api/v1/documents/:id     文档详情
PATCH  /api/v1/documents/:id     更新文档信息
DELETE /api/v1/documents/:id     删除文档（软删除 → 回收站）

POST   /api/v1/folders           创建文件夹
GET    /api/v1/folders           文件夹树
PATCH  /api/v1/folders/:id       重命名/移动
DELETE /api/v1/folders/:id       删除文件夹

POST   /api/v1/conversions       发起转换任务
GET    /api/v1/conversions/:id   查询转换状态

POST   /api/v1/shares             创建分享链接
GET    /api/v1/shares/:token      通过 Token 访问
DELETE /api/v1/shares/:id         撤销分享
```

### 4.3 文档转换模块

**转换流程**：
```
用户发起转换请求
  → 转换服务接收，落地为 Conversion 任务（status=PENDING）
  → 推送 RabbitMQ 消息
  → 消费者从 MinIO 下载源文件
  → 调用 Gotenberg API（multipart/form-data）
  → Gotenberg 返回 PDF 流
  → 消费者上传结果到 MinIO
  → 更新 Conversion 状态为 COMPLETED
  → WebSocket 推送通知到前端
```

**支持的转换矩阵**：

| 源格式 → | PDF | DOCX | HTML | Markdown | PNG |
|----------|-----|------|------|----------|-----|
| PDF      | —   | —    | —    | —        | ✓   |
| DOCX     | ✓   | —    | ✓    | ✓        | ✓   |
| XLSX     | ✓   | —    | —    | —        | —   |
| PPTX     | ✓   | —    | —    | —        | ✓   |
| HTML     | ✓   | —    | —    | ✓        | ✓   |
| Markdown | ✓   | ✓    | ✓    | —        | ✓   |
| URL      | ✓   | —    | —    | —        | ✓   |
| 图片     | ✓   | —    | —    | —        | —   |

### 4.4 PDF 编辑模块

基于 Gotenberg 的 PDF 操控能力：
- **合并 PDF**：选择多个 PDF，拖拽排序后合并
- **拆分 PDF**：按页码范围或固定页数拆分
- **旋转**：单页/整文档旋转 90°/180°/270°
- **水印**：文字水印或图片水印，支持透明度、位置、旋转角度
- **加密**：设置用户密码和所有者密码
- **元数据**：读写标题、作者、主题、关键词等元信息
- **书签**：添加/编辑 PDF 导航书签

### 4.5 在线预览模块

- **PDF 预览**：基于 PDF.js（Mozilla 开源库），支持缩略图、搜索、批注
- **Office 预览**：通过 Gotenberg 将 Office 文档实时转为 PDF 再借助 PDF.js 预览
- **图片预览**：浏览器原生支持，加工具栏（缩放、旋转、下载）
- **文本/Markdown 预览**：CodeMirror / Monaco Editor 高亮渲染

### 4.6 分享与协作

```
ShareLink 实体：
  · token        分享令牌（UUID，短链）
  · document_id  关联文档
  · permission   VIEW / COMMENT / EDIT
  · password     访问密码（可选）
  · expires_at   过期时间（可选）
  · max_views    最大访问次数（可选）
  · created_by   创建者
```

---

## 5. 跨平台前端方案

### 5.1 技术架构：Tauri + React Monorepo

```
docflow-frontend/
├── apps/
│   ├── desktop-tauri/        # Tauri 桌面端（Rust + 公共 UI）
│   │   ├── src-tauri/        # Rust 后端（系统调用、本地存储）
│   │   ├── src/              # 复用 @docflow/ui 组件
│   │   └── tauri.conf.json
│   └── web/                  # Web 端（纯 React SPA）
│       ├── src/
│       └── vite.config.ts
├── packages/
│   ├── ui/                   # 共享 UI 组件库（React + shadcn/ui）
│   ├── core/                 # 公共业务逻辑（API 调用、状态管理）
│   └── shared/               # 类型定义、常量、工具函数
├── package.json              # pnpm workspace
└── turbo.json                # Turborepo 构建编排
```

### 5.2 平台差异化

| 能力 | Web 端 | 桌面端 (Tauri) |
|------|--------|----------------|
| 路由 | React Router | React Router（同一套） |
| 文件上传 | `<input type="file">` | 系统原生文件选择器 + 拖拽 |
| 本地存储 | localStorage | SQLite（通过 Rust 插件） |
| 离线支持 | Service Worker | 原生文件系统访问 |
| 系统通知 | Notification API | 系统原生通知 |
| 自动更新 | 无需（刷新即更新） | Tauri updater 插件 |
| 安装包 | N/A | macOS: DMG, Windows: MSI/NSIS |

### 5.3 UI 设计系统

基于 **shadcn/ui** 组件库 + Tailwind CSS v4：

- **主色调**：Slate 900（正文）+ Blue 600（交互）
- **字体**：Inter（UI）/ JetBrains Mono（代码）
- **布局**：左侧文件树 + 右侧内容区（经典文件管理器布局）
- **响应式断点**：Mobile (< 768px), Tablet (768-1024px), Desktop (> 1024px)

---

## 6. 后端架构

### 6.1 Spring Boot 多模块结构

```
docflow-server/
├── docflow-common/           # 公共模块：工具类、异常、常量
├── docflow-auth/             # 认证模块：登录、JWT、手机号绑定
├── docflow-document/         # 文档模块：CRUD、文件夹、标签
├── docflow-conversion/       # 转换模块：Gotenberg 集成、任务调度
├── docflow-share/            # 分享模块：链接管理、访问控制
├── docflow-storage/          # 存储模块：MinIO 适配、文件元数据
└── docflow-api/              # 聚合模块：Spring Boot 启动入口
```

### 6.2 安全设计

- **接口鉴权**：Spring Security + JWT TokenFilter
- **文件上传安全**：限制类型白名单，Magic Number 校验，病毒扫描（ClamAV）
- **API 限流**：基于 Redis + Bucket4j，按用户/IP 粒度
- **SQL 注入**：JPA 参数化查询，禁用原生 SQL
- **XSS**：输出编码，Content-Security-Policy 头
- **CSRF**：Samesite Cookie + Token Header
- **文件访问**：预签名 URL（MinIO Presigned URL），有效期 5 分钟

### 6.3 可观测性

- **日志**：SLF4J + Logback，JSON 格式输出，ELK 采集
- **指标**：Micrometer → Prometheus → Grafana 看板
- **追踪**：OpenTelemetry Agent 自动埋点 → Jaeger/Zipkin
- **健康检查**：Spring Boot Actuator `/actuator/health`

---

## 7. 部署架构

### 7.1 开发环境（Docker Compose）

```yaml
services:
  postgres:        # PostgreSQL 16
  redis:           # Redis 7
  rabbitmq:        # RabbitMQ 3.13
  minio:           # MinIO
  gotenberg:       # Gotenberg v8
  docflow-server:  # Spring Boot（热重载 DevTools）
```

### 7.2 生产环境（Kubernetes）

```
┌──────────────┐
│  Ingress     │  (Nginx Ingress Controller + cert-manager)
└──────┬───────┘
       │
┌──────┴──────────────────────────────┐
│  Deployment: docflow-server × 3     │  水平自动扩缩 HPA
│  Service (ClusterIP) :8080          │
└─────────────────────────────────────┘
       │
┌──────┴──────────────────────────────┐
│  Deployment: gotenberg × N          │  根据转换负载扩缩
│  Service (ClusterIP) :3000          │
└─────────────────────────────────────┘
       │
┌──────┴──────┬──────────────┬───────┐
│  PostgreSQL │  Redis       │  MinIO │
│  (StatefulSet)│(StatefulSet)│(StatefulSet)
└─────────────┴──────────────┴───────┘
```

---

## 8. 项目里程碑

| 里程碑 | 内容 | 预计工期 |
|--------|------|---------|
| **M1: 基础设施搭建** | 项目骨架、Docker Compose、CI/CD | 1 周 |
| **M2: 认证模块** | 手机号/微信/支付宝登录、JWT | 2 周 |
| **M3: 文档管理核心** | 上传、CRUD、文件夹、预览 | 3 周 |
| **M4: 转换引擎集成** | Gotenberg 集成、格式矩阵 | 2 周 |
| **M5: PDF 编辑** | 合并、拆分、水印、加密、元数据 | 2 周 |
| **M6: 分享与协作** | 分享链接、权限控制 | 1 周 |
| **M7: 桌面端开发** | Tauri 打包、系统集成 | 2 周 |
| **M8: 测试与发布** | 集成测试、性能测试、安全审计 | 1 周 |
| **总计** | | **14 周** |

---

## 9. 风险与应对

| 风险 | 等级 | 应对措施 |
|------|------|---------|
| Gotenberg 大文件转换超时 | 中 | RabbitMQ 异步队列 + 断点续传 + 进度回调 |
| 微信/支付宝审核周期长 | 中 | 前期用手机号验证码兜底，第三方登录可后置 |
| Tauri 移动端不支持 | 低 | 当前仅覆盖桌面端 + Web，移动端通过响应式 Web 兜底 |
| Gotenberg 单机性能瓶颈 | 低 | Docker 水平扩展，前置 Nginx 负载均衡 |
| 文档预览兼容性 | 中 | 统一走 Gotenberg 转 PDF 后通过 PDF.js 预览，规避格式差异 |

---

*文档版本: v1.0 | 最后更新: 2026-05-09*
