# DocFlow 执行计划

## 执行总览

- **总工期**：14 周（约 3.5 个月）
- **团队配置**：后端 2 人 + 前端/桌面端 2 人 + 全栈/DevOps 1 人 = 5 人
- **开发模式**：Scrum，两周一个 Sprint
- **代码管理**：GitHub / GitLab，主干开发 + Feature Branch，PR Review 合并

---

## Sprint 1：基础设施搭建（Week 1–2）

### 目标
完成项目骨架、开发环境、CI/CD 流水线，所有人能本地跑通全链路。

### 任务清单

#### 1.1 项目初始化
- [ ] 创建 GitHub 仓库 `docflow`，配置 Branch Protection
- [ ] 初始化 Spring Boot 多模块工程 `docflow-server/`（Gradle）
  - 模块：`common`, `auth`, `document`, `conversion`, `share`, `storage`, `api`
  - 引入依赖：Spring Boot 3.5, Spring Security, Spring Data JPA, Flyway, Lombok, MapStruct
- [ ] 初始化前端 Monorepo `docflow-frontend/`（pnpm + Turborepo）
  - 包：`@docflow/ui`, `@docflow/core`, `@docflow/shared`
  - 应用：`apps/web`, `apps/desktop-tauri`
- [ ] 编写 `.editorconfig`, `.gitignore`, `CODEOWNERS`

#### 1.2 Docker Compose 开发环境
- [ ] 编写 `compose.yaml`，包含：postgres, redis, rabbitmq, minio, gotenberg
- [ ] 编写 `Dockerfile`（Spring Boot 多阶段构建）
- [ ] 验证所有容器启动正常，Gotenberg `http://localhost:3000` 可达

#### 1.3 CI/CD 流水线
- [ ] GitHub Actions：PR 触发 `build → test → lint`
  - 后端：`./gradlew check`
  - 前端：`pnpm lint && pnpm typecheck && pnpm test`
- [ ] 配置 Renovate / Dependabot 依赖自动更新
- [ ] 配置 Codecov 测试覆盖率报告

#### 1.4 数据库初始化
- [ ] Flyway 迁移脚本 V1：users, documents, folders, conversions, share_links 表
- [ ] 初始化种子数据（测试用户、样例文档）

### 交付物
- 可本地一键启动的开发环境
- CI 绿灯
- 数据库 Schema 就绪

---

## Sprint 2：认证模块（Week 3–4）

### 目标
实现手机号验证码登录、微信和支付宝 OAuth 登录，以及强制手机号绑定。

### 任务清单

#### 2.1 手机号验证码登录
- [ ] 集成阿里云短信服务 SDK（`docflow-auth` 模块）
- [ ] `POST /api/v1/auth/send-code` 下发验证码（Redis 存储，5 分钟过期，60s 重发限制）
- [ ] `POST /api/v1/auth/login/phone` 验证码校验 → 签发 JWT（Access + Refresh）
- [ ] `POST /api/v1/auth/refresh` Token 刷新
- [ ] `POST /api/v1/auth/logout` 登出（Redis 黑名单）

#### 2.2 微信登录
- [ ] 接入微信开放平台 OAuth2（`/authorize` → 回调 → `access_token` → `userinfo`）
- [ ] `POST /api/v1/auth/login/wechat` 使用授权码换取用户信息
- [ ] 检查 `wechat_union_id` 是否关联了手机号 → 决定是否跳转绑定页

#### 2.3 支付宝登录
- [ ] 接入支付宝开放平台 OAuth2
- [ ] `POST /api/v1/auth/login/alipay` 使用授权码换取用户信息
- [ ] 检查 `alipay_user_id` 是否关联了手机号 → 决定是否跳转绑定页

#### 2.4 手机号绑定（强制）
- [ ] `POST /api/v1/auth/bind-phone` 绑定手机号（发送验证码 + 校验）
- [ ] Spring Security Filter：检查 Token 中 `hasPhone == true`，否则拒绝非绑定接口访问
- [ ] 前端路由守卫：登录后无手机号 → 强制跳 `/#/bind-phone`

#### 2.5 前端登录页面
- [ ] 登录页面 UI（`@docflow/ui` 组件库）
- [ ] 手机号登录表单 + 验证码倒计时
- [ ] 微信/支付宝登录按钮（二维码弹窗 / 跳转）
- [ ] Zustand auth store：token 持久化、自动刷新

### 交付物
- 三种登录方式全覆盖
- 未绑定手机号用户被拦截在绑定页
- 登录页 UI 完成

---

## Sprint 3：文档管理核心（Week 5–7）

### 目标
实现文档上传、列表、预览、文件夹管理，核心 MVP 闭环。

### 任务清单

#### 3.1 文档上传
- [ ] MinIO 集成（`docflow-storage` 模块）
- [ ] `POST /api/v1/documents` 多文件上传（分片上传 > 10MB）
- [ ] 文件格式校验（白名单 + Magic Number）
- [ ] 生成缩略图（图片 / PDF 首页）

#### 3.2 文档 CRUD
- [ ] `GET /api/v1/documents` 列表（分页、排序、按格式/文件夹/日期筛选）
- [ ] `GET /api/v1/documents/:id` 详情
- [ ] `PATCH /api/v1/documents/:id` 更新标题/标签/文件夹
- [ ] `DELETE /api/v1/documents/:id` 软删除 → 回收站
- [ ] `GET /api/v1/documents/trash` 回收站列表
- [ ] `POST /api/v1/documents/:id/restore` 恢复

#### 3.3 文件夹管理
- [ ] `POST /api/v1/folders` 创建
- [ ] `GET /api/v1/folders/tree` 树形结构
- [ ] `PATCH /api/v1/folders/:id` 重命名/移动
- [ ] `DELETE /api/v1/folders/:id` 删除（级联移动子文件到回收站）

#### 3.4 文档预览
- [ ] PDF 预览：集成 PDF.js，支持翻页、缩放、搜索
- [ ] Office 文档：Gotenberg 实时转 PDF → PDF.js 预览
- [ ] 图片预览：图片查看器（缩放、旋转、全屏）
- [ ] 文本/Markdown 预览：Monaco Editor 高亮渲染

#### 3.5 前端主界面
- [ ] 文件管理器布局：左侧文件夹树 + 右侧文件列表
- [ ] 文件列表视图：网格/列表切换、排序、多选
- [ ] 右键菜单：预览、下载、重命名、移动、删除、分享
- [ ] 拖拽上传区域（支持批量）
- [ ] 全局搜索（文件名、标签、全文 OCR 后续）

### 交付物
- 文档管理 MVP 可用
- 支持上传、预览、组织、回收站
- Web 端主界面完成

---

## Sprint 4：转换引擎集成（Week 8–9）

### 目标
集成 Gotenberg，实现各类文档格式互转。

### 任务清单

#### 4.1 Gotenberg 集成层
- [ ] `docflow-conversion` 模块：Gotenberg HTTP Client（Retrofit / RestClient）
- [ ] 格式映射表：源格式 × 目标格式 → Gotenberg 路由 + 参数
- [ ] 转换任务实体 + Flyway 迁移
- [ ] `POST /api/v1/conversions` 发起转换（异步）
- [ ] RabbitMQ 生产者：投递转换消息
- [ ] RabbitMQ 消费者：下载源文件 → 调用 Gotenberg → 上传结果 → 更新状态
- [ ] WebSocket 推送转换进度到前端

#### 4.2 转换 API
- [ ] `GET /api/v1/conversions` 用户的任务列表
- [ ] `GET /api/v1/conversions/:id` 状态查询
- [ ] `POST /api/v1/conversions/batch` 批量转换
- [ ] 转换失败自动重试（最多 3 次，指数退避）

#### 4.3 前端转换界面
- [ ] 文件详情页"格式转换"按钮
- [ ] 目标格式选择器（根据源格式动态可用选项）
- [ ] 转换进度展示（进度条 + WebSocket 实时更新）
- [ ] 转换完成后下载

### 交付物
- Gotenberg 集成完成
- 转换矩阵覆盖 80% 常用路径
- 异步转换 + 实时状态推送

---

## Sprint 5：PDF 编辑功能（Week 10–11）

### 目标
基于 Gotenberg PDF Engine 实现常用 PDF 编辑能力。

### 任务清单

#### 5.1 PDF 合并/拆分
- [ ] 合并：多选 PDF → 拖拽排序 → 调用 `POST /forms/pdfengines/merge`
- [ ] 拆分：选择拆分模式（按页/按区间）→ 调用 `POST /forms/pdfengines/split`

#### 5.2 PDF 操作
- [ ] 旋转页面：指定页码范围 + 旋转角度
- [ ] 添加水印：文字水印（自定义文本、字体、大小、透明度、位置、旋转角度）
- [ ] 添加图章：图片水印/覆盖（上传图片、位置、缩放）
- [ ] 加密：设置用户密码 + 所有者密码
- [ ] 元数据编辑：读取/修改标题、作者、主题、关键词
- [ ] 书签管理：读取/添加/删除书签

#### 5.3 前端 PDF 编辑界面
- [ ] PDF 编辑器页：工具栏（合并、拆分、旋转、水印、加密等）
- [ ] 拖拽排序合并界面
- [ ] 水印配置面板（实时预览）
- [ ] PDF.js 缩略图侧栏 + 大图查看

### 交付物
- PDF 编辑功能完整可用
- 可视化水印配置器
- 合并/拆分拖拽交互

---

## Sprint 6：分享与协作（Week 12）

### 目标
实现文档分享功能，支持访问控制和过期管理。

### 任务清单

#### 6.1 分享链接
- [ ] `POST /api/v1/shares` 创建分享（设置权限、密码、过期时间、最大访问次数）
- [ ] `GET /api/v1/shares` 我的分享列表
- [ ] `DELETE /api/v1/shares/:id` 撤销分享
- [ ] `GET /api/v1/public/shares/:token` 公开访问（无需登录，校验密码/权限/过期）
- [ ] 分享详情页：文档预览 + 下载按钮（受权限控制）

#### 6.2 前端分享界面
- [ ] 分享设置弹窗：权限选择、密码、过期时间
- [ ] 分享链接生成 + 一键复制
- [ ] 我的分享管理页
- [ ] 公开分享访问页（响应式）

### 交付物
- 分享创建、管理、公开访问闭环
- 支持密码保护和过期控制

---

## Sprint 7：桌面端开发（Week 13–14）

### 目标
基于 Tauri v2 打包 macOS 和 Windows 桌面端，提供原生体验。

### 任务清单

#### 7.1 Tauri 集成
- [ ] 初始化 Tauri v2 项目（`apps/desktop-tauri/src-tauri/`）
- [ ] 复用 `@docflow/ui` + `@docflow/core` 所有组件和逻辑
- [ ] Tauri 配置：窗口大小、标题、图标、权限声明
- [ ] Rust 端系统能力：原生文件对话框、拖拽导入、系统通知

#### 7.2 桌面端特有功能
- [ ] 本地文件拖拽上传（不通过浏览器文件选择器）
- [ ] 系统原生通知（转换完成、分享被访问等）
- [ ] 本地 SQLite 缓存（离线最近浏览列表）
- [ ] 自动更新（Tauri updater plugin）
- [ ] 自定义标题栏（macOS 交通灯兼容）

#### 7.3 打包与签名
- [ ] macOS：`tauri build --target universal-apple-darwin` → DMG + 签名 + 公证
- [ ] Windows：`tauri build --target x86_64-pc-windows-msvc` → MSI/NSIS 安装包
- [ ] CI 矩阵构建（macOS Runner + Windows Runner）

### 交付物
- macOS DMG 安装包
- Windows MSI 安装包
- 自动更新通道就绪

---

## Sprint 8：测试、优化与发布（Week 15–16）

### 目标
全面测试、性能优化、安全审计，达到生产就绪状态。

### 任务清单

#### 8.1 测试
- [ ] 后端单元测试覆盖率 > 80%（JUnit 5 + Mockito）
- [ ] 后端集成测试（Testcontainers：PostgreSQL + MinIO + Gotenberg）
- [ ] 前端组件测试（Vitest + React Testing Library）
- [ ] E2E 测试（Playwright，核心流程 × 3 浏览器）
- [ ] 压力测试（k6 / JMeter：文件上传、并发转换）

#### 8.2 性能优化
- [ ] 数据库索引优化（慢查询分析 EXPLAIN ANALYZE）
- [ ] Redis 缓存策略：热门文档元数据、用户信息
- [ ] 前端打包优化：Code Splitting、Lazy Loading、图片懒加载
- [ ] Gotenberg 连接池调优

#### 8.3 安全审计
- [ ] OWASP ZAP 扫描
- [ ] 依赖漏洞扫描（`./gradlew dependencyCheckAnalyze` + `pnpm audit`）
- [ ] 文件上传安全：类型伪造测试、病毒扫描（ClamAV）
- [ ] JWT 安全：过期、篡改、重放攻击测试
- [ ] SQL 注入、XSS、CSRF 渗透测试

#### 8.4 文档与发布
- [ ] API 文档（SpringDoc OpenAPI / Swagger UI）
- [ ] 用户使用手册
- [ ] 部署文档（Docker Compose + K8s）
- [ ] CHANGELOG v1.0.0
- [ ] GitHub Release 发布

### 交付物
- 测试报告（覆盖率 > 80%）
- 性能测试报告（P99 延迟 < 2s）
- 安全审计报告（0 高危漏洞）
- v1.0.0 正式发布

---

## 关键依赖与前置条件

| 依赖项 | 获取方式 | 提前量 |
|--------|---------|--------|
| 阿里云短信服务 | 阿里云控制台申请签名 + 模板 | 提前 2 周（审核） |
| 微信开放平台 | 企业认证 + 网站应用创建 | 提前 3 周（审核） |
| 支付宝开放平台 | 企业认证 + 应用创建 | 提前 2 周（审核） |
| macOS 代码签名证书 | Apple Developer Program ($99/年) | 提前 1 周 |
| Windows 代码签名证书 | 购买 EV Code Signing Certificate | 提前 1 周 |
| 服务器资源 | 云服务器（4C8G × 3）+ 域名备案 | 提前 4 周 |

---

## 日常开发规范

### Git 提交规范（Conventional Commits）
```
feat(auth): add WeChat OAuth2 login
fix(conversion): fix Gotenberg timeout handling
refactor(ui): extract file upload to shared component
docs: update API documentation
test(document): add integration tests for file upload
```

### 代码审查清单
- [ ] 单元测试覆盖新增代码
- [ ] 无硬编码配置（走 application.yml + 环境变量）
- [ ] 错误日志包含上下文（用户ID、请求ID）
- [ ] API 变更同步更新 OpenAPI 文档
- [ ] 数据库迁移脚本可回滚
- [ ] 前端组件支持无障碍（a11y）

### 分支策略
```
main            → 生产分支，仅通过 PR 合并
├── develop     → 开发主分支
├── feat/xxx    → 功能分支（从 develop 切出 → PR 回 develop）
├── fix/xxx     → 修复分支
└── release/x.x → 发布分支（从 develop 切出 → PR 回 main + develop）
```

---

## 进度跟踪

| Sprint | 日期 | 状态 | 实际完成 |
|--------|------|------|---------|
| Sprint 1 | Week 1–2 | 🔲 待开始 | — |
| Sprint 2 | Week 3–4 | 🔲 待开始 | — |
| Sprint 3 | Week 5–7 | 🔲 待开始 | — |
| Sprint 4 | Week 8–9 | 🔲 待开始 | — |
| Sprint 5 | Week 10–11 | 🔲 待开始 | — |
| Sprint 6 | Week 12 | 🔲 待开始 | — |
| Sprint 7 | Week 13–14 | 🔲 待开始 | — |
| Sprint 8 | Week 15–16 | 🔲 待开始 | — |

---

*文档版本: v1.0 | 最后更新: 2026-05-09*
