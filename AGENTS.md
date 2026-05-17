# AGENTS.md – 个人网站项目规范

> 本文件供 AI 编码助手（Qoder）使用，记录项目的技术选型、代码规范、构建命令、文档索引等关键上下文信息。

---

## 项目概述

一款**个人品牌网站**，前后端分离架构：

- **前台**：游客可见，支持模块化动态布局（站长可在后台开启/关闭/排序任意模块）
- **后台**：站长专属，提供内容管理（文章、作品、歌曲）、模块配置、站点设置
- **视觉风格**：天蓝色（`#38bdf8`）+ 石板灰配色，朴素简洁 + 细腻动效
- **内置音乐播放器**：CD 旋转动画、歌词滚动、进度拖拽，类似网易云音乐风格

### 版本规划

| 版本 | 范围 |
|------|------|
| **MVP (V1.0)** | 后台认证 + 文章管理 + 模块配置 + 基础设置；前台横幅/关于/文章/时钟/页脚 |
| **V1.5** | 音乐播放器（硬编码歌曲）+ 作品管理 + 留言管理 + 文件上传 |
| **V2.0** | 歌曲管理后台 + 仪表盘 + 操作日志 + 友链模块 + 留言展示（Phase 0-7 ✅ 全部完成） |

---

## 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| 前端框架 | Vue 3 (Composition API) + TypeScript | — |
| 构建工具 | Vite | — |
| UI 样式 | Tailwind CSS | 配合天蓝色主题 |
| 动效组件 | Inspira UI (Vue 移植版) | AuroraBackground, Spotlight, MorphingText 等 |
| 状态管理 | Pinia | 管理音乐播放器 + 模块配置 |
| 路由 | Vue Router 4 | SPA 路由 + 转场动画 |
| 后端框架 | Spring Boot 2.7+ / 3.x (Java 17) | RESTful API |
| ORM | MyBatis-Plus | — |
| 数据库 | MySQL 8.0 | 字符集 `utf8mb4` / 排序规则 `utf8mb4_unicode_ci` |
| 认证 | Spring Security + JWT | 无状态认证，Token 有效期 24h |
| 文件存储 | 本地文件系统 | `/uploads/images/`、`/uploads/music/` |
| 部署 | Docker + Nginx + MySQL | 生产环境容器化 |

---

## 目录结构

```
personal-website/
├── AGENTS.md                    # 本文件
├── PRDs/
│   ├── PRD.md                   # 产品需求文档
│   ├── database.md              # 数据库 DDL 文档
│   ├── TECH_DESIGN.md           # 技术设计文档
│   ├── API.md                   # 接口开发文档（全量 API 定义）
│   └── init.sql                 # 数据库初始化脚本
│
├── backend/                     # Spring Boot 后端
│   ├── src/main/java/com/example/personalweb/
│   │   ├── controller/
│   │   │   ├── admin/           # 后台管理接口（需 JWT）
│   │   │   └── front/           # 前台公开接口
│   │   ├── service/ + impl/
│   │   ├── mapper/              # MyBatis-Plus Mapper
│   │   ├── entity/              # 数据库实体
│   │   ├── dto/                 # 数据传输对象
│   │   ├── config/              # Security, WebMvc, Swagger
│   │   ├── utils/               # JWT, 文件上传等工具
│   │   ├── exception/           # 全局异常处理
│   │   └── PersonalWebApplication.java
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── application-dev.yml
│   │   ├── application-prod.yml
│   │   ├── mapper/              # MyBatis XML（可选）
│   │   └── db/                  # SQL 初始化脚本
│   ├── uploads/
│   │   ├── images/
│   │   └── music/
│   └── pom.xml
│
├── frontend/                    # Vue 3 前端
│   ├── src/
│   │   ├── assets/styles/
│   │   │   ├── tailwind.css     # Tailwind 入口
│   │   │   └── global.css       # 自定义全局样式（动画、主题）
│   │   ├── components/
│   │   │   ├── common/          # Header, Footer, Loading
│   │   │   ├── front/           # 前台组件
│   │   │   │   ├── HeroBanner.vue
│   │   │   │   ├── AboutMe.vue
│   │   │   │   ├── ArticleList.vue
│   │   │   │   ├── ProjectList.vue
│   │   │   │   ├── ContactForm.vue
│   │   │   │   ├── DateTimeWidget.vue
│   │   │   │   ├── FriendLinks.vue
│   │   │   │   └── MusicPlayer.vue
│   │   │   └── admin/           # 后台组件（ConfirmDialog, PageHeader）
│   │   ├── views/
│   │   │   ├── front/           # 前台页面
│   │   │   │   ├── HomePage.vue
│   │   │   │   ├── ArticleDetail.vue
│   │   │   │   └── NotFound.vue
│   │   │   └── admin/           # 后台页面
│   │   │       ├── Login.vue
│   │   │       ├── AdminLayout.vue
│   │   │       ├── Dashboard.vue
│   │   │       ├── ArticleManage.vue
│   │   │       ├── ArticleEdit.vue
│   │   │       ├── CategoryManage.vue
│   │   │       ├── ProjectManage.vue
│   │   │       ├── ModuleConfig.vue
│   │   │       ├── MusicManage.vue
│   │   │       ├── MessageManage.vue
│   │   │       ├── OperationLog.vue
│   │   │       ├── FriendManage.vue
│   │   │       ├── AccountSettings.vue
│   │   │       └── Settings.vue
│   │   ├── types/
│   │   │   └── index.ts         # 共享 TypeScript 类型定义
│   │   ├── router/
│   │   │   └── index.ts
│   │   ├── stores/
│   │   │   ├── modules/
│   │   │   │   ├── auth.ts
│   │   │   │   ├── musicPlayer.ts
│   │   │   │   └── frontendModules.ts
│   │   │   └── index.ts
│   │   ├── api/
│   │   │   ├── request.ts       # Axios 实例 + 拦截器
│   │   │   ├── article.ts
│   │   │   ├── module.ts
│   │   │   ├── music.ts
│   │   │   ├── project.ts
│   │   │   ├── contact.ts
│   │   │   ├── upload.ts
│   │   │   ├── siteConfig.ts
│   │   │   ├── auth.ts
│   │   │   ├── category.ts
│   │   │   ├── dashboard.ts     # V2.0 仪表盘
│   │   │   ├── log.ts           # V2.0 操作日志
│   │   │   ├── friend.ts        # V2.0 友链
│   │   │   ├── account.ts       # 账号设置
│   │   │   └── index.ts         # 统一导出
│   │   ├── utils/
│   │   │   ├── lrcParser.ts
│   │   │   ├── dateTime.ts
│   │   │   ├── moduleConfig.ts
│   │   │   └── storage.ts
│   │   ├── App.vue
│   │   └── main.ts
├── index.html
├── vite.config.ts
├── tailwind.config.ts
├── .env.development
└── .env.production
```

---

## 数据库

| 表名 | 说明 |
|------|------|
| `frontend_module_config` | 前台模块配置（`module_key`, `enabled`, `sort_order`, `extra_config` JSON） |
| `category` | 文章分类 |
| `article` | 文章（Markdown 内容，支持草稿/发布） |
| `project` | 作品/项目 |
| `music_song` | 音乐歌曲（LRC 歌词） |
| `site_config` | 站点配置（键值对） |
| `admin_user` | 管理员（bcrypt 密码） |
| `contact_message` | 留言（审核流） |
| `operation_log` | 操作日志（V2.0 已实现） |
| `friend` | 友链（V2.0 新增） |

> 数据库初始化脚本：`PRDs/init.sql`
>
> 字符集：`utf8mb4`，排序规则：`utf8mb4_unicode_ci`

---

## 构建与运行命令

### 后端

```bash
# 开发环境启动
cd backend
mvn spring-boot:run

# 打包
mvn clean package -DskipTests
```

### 前端

```bash
cd frontend
npm install        # 安装依赖
npm run dev        # 开发模式（Vite 热更新，端口 5173）
npm run build      # 构建生产版本 → dist/
npm run lint       # ESLint 检查
```

### Vite 代理配置

开发时，`vite.config.ts` 将 `/api` 请求代理到 `http://localhost:8080`（后端端口）。

---

## API 设计约定

> 完整接口定义见 `PRDs/API.md`

### 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

### 分页格式

```json
{
  "code": 200, "message": "success",
  "data": {
    "records": [...],
    "total": 100,
    "page": 1,
    "size": 10,
    "pages": 10
  }
}
```

### 认证方式

- 登录：`POST /api/admin/login` → 返回 JWT Token
- 前端存 `localStorage`
- 请求头：`Authorization: Bearer <token>`
- 后台接口（除登录外）全部需要 JWT 认证

### 路径前缀

| 前缀 | 说明 | 认证 |
|------|------|------|
| `/api/front/*` | 前台公开接口 | 否 |
| `/api/admin/*` | 后台管理接口 | 是（JWT） |

### HTTP 状态码

| code | 含义 |
|------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未认证或 Token 过期 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

### 主要接口速览

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/front/modules` | 获取启用的前台模块列表 |
| GET | `/api/front/articles?page=1&size=10` | 已发布文章列表 |
| GET | `/api/front/articles/{id}` | 文章详情 |
| GET | `/api/front/music/playlist` | 歌曲播放列表 |
| GET | `/api/front/projects` | 作品列表 |
| POST | `/api/front/contact` | 提交留言 |
| GET | `/api/front/contact/messages` | 已审核留言列表 |
| GET | `/api/front/site-config` | 站点基础信息 |
| GET | `/api/front/friends` | 友链列表（V2.0） |
| POST | `/api/admin/login` | 管理员登录 |
| GET | `/api/admin/dashboard` | 仪表盘统计（V2.0） |
| GET | `/api/admin/logs` | 操作日志（V2.0） |
| GET | `/api/admin/modules` | 所有模块配置（含禁用） |
| PUT | `/api/admin/modules/{moduleKey}` | 更新模块配置 |
| PUT | `/api/admin/modules/sort` | 批量更新模块排序 |
| POST/GET/PUT/DELETE | `/api/admin/articles` | 文章 CRUD |
| POST/GET/PUT/DELETE | `/api/admin/categories` | 分类 CRUD |
| POST/GET/PUT/DELETE | `/api/admin/projects` | 作品 CRUD |
| POST/GET/PUT/DELETE | `/api/admin/music/songs` | 歌曲 CRUD |
| POST/GET/PUT/DELETE | `/api/admin/friends` | 友链 CRUD（V2.0） |
| GET | `/api/admin/account` | 获取当前管理员账号信息 |
| PUT | `/api/admin/account/username` | 修改管理员用户名 |
| PUT | `/api/admin/account/password` | 修改管理员密码 |
| POST | `/api/admin/upload` | 文件上传（图片/音频） |
| GET/PUT/DELETE | `/api/admin/messages` | 留言管理 |

---

## 视觉规范

### 配色方案（天蓝色 + 石板灰）

| 角色 | 亮色模式 | 暗色模式 | 用途 |
|------|----------|----------|------|
| 主色（天蓝） | `#38bdf8` | `#7dd3fc` | 链接、按钮、图标、进度条 |
| 背景色 | `#f8fafc` | `#0f172a` | 页面背景 |
| 卡片背景 | `#ffffff` | `#1e293b` | 模块卡片 |
| 主要文字 | `#0f172a` | `#f1f5f9` | 标题、正文 |
| 次要文字 | `#475569` | `#94a3b8` | 日期、摘要 |
| 边框 | `#e2e8f0` | `#334155` | 卡片边框 |
| 强调点缀 | `#f59e0b` | `#fbbf24` | 新消息标记 |

### 设计原则

- 70% 中性色、25% 天蓝色、5% 琥珀色点缀
- 卡片圆角 `1rem`，按钮圆角 `0.5rem`
- 字体：英文 `Inter`，中文 `Noto Sans SC`，行高 `1.75`
- 图标：Lucide 或 Heroicons 线性图标
- 卡片阴影：默认 `0 4px 12px rgba(0,0,0,0.03)`，悬停加深

### 动画规范

| 场景 | 动画 | 参数 |
|------|------|------|
| 页面切换 | 淡入淡出 + 向上微移 | 200ms |
| 模块滚动入场 | 淡入 + 向上滑动 | 300ms，stagger |
| 卡片悬停 | 上浮 + 阴影加深 | 150ms, `translateY(-4px)` |
| CD 旋转 | 匀速旋转 | 8s/圈，linear infinite |
| 缓动函数 | `cubic-bezier(0.2, 0.9, 0.4, 1.1)` | — |
| 无障碍 | 检测 `prefers-reduced-motion` | 关闭动画 |

---

## 代码规范

### 后端

- 分层：Controller → Service(Impl) → Mapper
- 响应封装统一使用 `Result<T>`（含 `code` / `message` / `data`）
- 异常使用全局 `@RestControllerAdvice` 处理
- 实体类字段使用 camelCase，与数据库蛇形字段通过 MyBatis-Plus 自动映射

### 前端

- 组件使用 Vue 3 `<script setup>` + TypeScript
- 状态管理使用 Pinia（`stores/modules/`）
- API 请求统一通过 `api/request.ts`（Axios 拦截器处理 Token 和错误）
- 歌词解析使用自定义 `utils/lrcParser.ts`（无第三方依赖）
- 音乐播放器状态使用 Pinia store 管理（当前歌曲、播放状态、进度）
- **Naive UI Provider 要求**：`App.vue` 必须全局包裹 `<n-config-provider>` → `<n-message-provider>` → `<n-dialog-provider>`，否则前台组件（如 `ContactForm`）使用 `useMessage()` 将抛出运行时错误。`AdminLayout.vue` 需额外包裹 `<n-notification-provider>`。各 Provider 的层级关系为：`<n-config-provider>` → `<n-notification-provider>` → `<n-message-provider>` → `<n-dialog-provider>` → 页面内容。
- **`enabled` 字段处理**：后端实体 `enabled` 为 `Integer`（0/1），API 返回数字而非布尔值。前端接收后需显式转为 boolean（`!!value` 或 `value === 1`），否则 Naive UI 的 `n-switch` / `n-checkbox` 等组件可能出现状态渲染异常。
- **`extraConfig` JSON 字符串处理**：后端 `FrontendModuleConfig.extraConfig` 为 `String` 类型，Jackson 序列化后前端收到的是 JSON 字符串而非对象。使用前必须通过 `parseExtraConfig()` 工具函数解析（兼容 `null`/`string`/`object` 三种输入）。
- **IntersectionObserver 注意**：使用 VueUse 的 `useIntersectionObserver` 时，必须传入独立的 `ref<HTMLElement | null>`，禁止使用 `reactive()` + getter 函数模式。`threshold` 建议设为 `0.1`。禁止使用 `setTimeout` 强制显示模块，这会破坏滚动入场动画效果。
- **歌词滚动方案**：使用 `container.scrollTo({ top, behavior: 'smooth' })` 在容器内滚动，禁止使用 `scrollIntoView()` 以免滚动整个页面。

---

## 已知陷阱与错误预防

> 记录开发过程中已修复的关键错误，避免重复踩坑。

| 陷阱 | 症状 | 根因 | 解决方案 | 预防 |
|------|------|------|----------|------|
| IntersectionObserver 不生效 | 动态模块全部 `opacity-0` 不可见 | `reactive()` + getter 传给 VueUse，`unrefElement` 不递归执行 getter | 使用独立 `ref<HTMLElement \| null>` 对象 | 参考 `HomePage.vue` 中的 `moduleRefs` Record 模式 |
| extraConfig JSON 解析失败 | `max_items` 始终为默认值，`Object.keys(string)` 返回字符索引 | 后端 Jackson 将 `String` 字段序列化为 JSON 字符串 | 使用 `parseExtraConfig()` 工具函数统一解析 | 前后端对接时明确字段类型 |
| useMessage 无 Provider 报错 | `ContactForm` setup 执行失败 | `<n-message-provider>` 不在祖先组件树 | App.vue 全局包裹三层 Provider | 使用 Naive UI composable 前确认 Provider |
| 页面自动滚动到音乐模块 | 刷新后自动跳到音乐播放器区域 | `scrollIntoView()` 没有指定边界容器，滚动整个页面 | 改为 `container.scrollTo()` 在容器内滚动 | 局部滚动必须指定容器 |
| 滚动动画失效（模块直接显示） | 刷新后所有模块无渐入动画 | `setTimeout` 强制显示覆盖了 IntersectionObserver | 仅依赖 IntersectionObserver，移除 fallbackTimer | 不使用 timer 覆盖核心交互逻辑 |
| MySQL 连接失败（500 错误） | `CommunicationsException: Communications link failure` | MySQL 服务未运行或配置错误 | 检查服务状态、验证配置 | 确认 MySQL 已安装运行 |
| JWT 过期 Token 阻断前台 | 首页 `/api/front/*` 返回 401，游客无法访问 | `JwtAuthenticationFilter` 对所有请求验证 Token，过期直接返回 401，发生在 `permitAll()` 规则之前 | 新增 `isPublicPath()` 方法，公开路径 Token 失效时清除认证上下文后继续传递请求 | JWT 过滤器需区分公开/保护路径 |
| Naive UI n-button active 变白 | 播放按钮点击后整体变白，悬停恢复 | `n-button` 的 `:active` 伪类有内置背景色覆盖逻辑，`!bg-primary` 被优先级更高的 Naive UI 样式覆盖 | 替换为原生 `<button>` + Tailwind 样式，完全控制所有交互状态 | 需要自定义 active 样式的按钮优先使用原生元素 |
| 音乐播放器默认音量不生效 | 首页播放器初始音量始终为 0.6，忽略后台设置 | `HomePage.vue` 未向 `MusicPlayer` 传递 `defaultVolume` prop，组件内硬编码 `0.6` | `HomePage.vue` `getModuleProps()` 新增 `defaultVolume` 参数传递 → `MusicPlayer.vue` `onMounted` 应用 | 后台配置值必须通过完整 prop 链路传递到目标组件 |
| 后台分页数据不显示 | 音乐/作品/留言管理后台显示"暂无数据"，但前台正常展示 | Service 层直接返回 MyBatis-Plus `Page<T>` 或 `List<T>`，而非 `PageResult<T>`；`Page` 对象序列化后字段名为 `current` 而非 `page`，与前端 `PageData` 接口不匹配 | 所有后台分页接口统一使用 `PageResult<T>` 封装，字段名保持 `records`/`total`/`page`/`size`/`pages` | 新增分页接口时，Service 层必须返回 `PageResult`，禁止直接返回 MyBatis-Plus `Page` 或 `List` |
| 音乐管理分页状态异常 | 歌曲列表分页组件总页数不更新，切换页码无响应 | `MusicManage.vue` 使用独立的 `totalCount` ref 管理分页总数，与其他管理页面模式不一致 | 统一使用 `pagination.total` 管理分页状态，与 `FriendManage.vue`/`ProjectManage.vue` 保持一致 | 后台管理页面分页状态统一使用 `pagination = { page, size, total }` reactive 对象 |
| 文件上传 Content-Type 边界丢失 | 上传任何文件时后端无法解析 multipart 数据，返回 500 或文件为空 | `upload.ts` 手动设置 `Content-Type: multipart/form-data`，覆盖了 Axios 自动生成的 `boundary` 参数 | 删除 `headers: { 'Content-Type': 'multipart/form-data' }`，Axios 会自动为 FormData 设置正确的 Content-Type（含 boundary） | 上传 FormData 时永远不要手动覆盖 Content-Type 请求头 |
| 文件上传 Axios 超时（15s） | 上传大于 30MB 的文件时请求超时，浏览器显示 Network Error | `request.ts` 全局 `timeout: 15000` 对于 100MB 上传场景不够 | `uploadFile()` 中传入 `timeout: 0`（无超时）或 `timeout: 300000`（5分钟）；Vite 代理配置增加 `timeout: 300000` | 文件上传 API 必须覆盖默认超时，Vite 代理需同步配置超时 |
| 上传同名文件覆盖 | 上传同名音频文件两次，第二次覆盖第一次 | `FileServiceImpl` 使用原始文件名存储，同名文件直接覆盖 | 上传前检查目标文件是否存在；若存在，在文件名后追加 `_1`、`_2` 等序号，保留原始文件名信息 | 使用原始文件名存储时必须增加重名检测逻辑 |
| 业务错误 401 不自动清除 Token | Token 过期后后端返回业务 code 401，前端不跳转登录页 | `request.ts` 中业务错误 `code !== 200` 只 reject Error，不触发 HTTP 401 分支的 token 清除逻辑 | 在 `handleBusinessError` 中增加 code 401 的 token 清除 + 跳转逻辑 | 业务错误码和 HTTP 状态码的处理需要统一 |

---

## 安全要求

- 密码 bcrypt 哈希存储
- JWT 过期时间 ≤ 24h
- 登录失败 5 次锁定 15 分钟（`ConcurrentHashMap` 内存缓存）
- 防 SQL 注入：MyBatis-Plus 参数化查询
- 防 XSS：Markdown 渲染时使用 DOMPurify 过滤
- 文件上传：图片 ≤ 5MB、音频 ≤ 100MB，图片仅允许 jpg/png/webp，音频仅允许 mp3/mp4/flac
- 后台接口全部验证 JWT

---

## 文档索引

| 文件 | 说明 |
|------|------|
| `PRDs/PRD.md` | 产品需求文档（功能列表、优先级、配色、动画规格） |
| `PRDs/database.md` | 数据库 DDL 详细设计（10 张表 + 索引） |
| `PRDs/TECH_DESIGN.md` | 技术设计文档（难点方案、接口约定、部署） |
| `PRDs/API.md` | **接口开发文档**（全量 API 定义 + 请求/响应结构 + TypeScript 类型） |
| `PRDs/init.sql` | 数据库初始化脚本（DDL + 种子数据） |

---

## 开发顺序（按版本）

### V1.0 (MVP)

1. 数据库初始化（执行 `init.sql`）
2. 后端：项目脚手架 + Spring Security + JWT + 全局异常 + 统一响应
3. 后端：文章 CRUD + 分类 CRUD + 模块配置 API + 站点设置 API
4. 前端：Vue 3 + Vite + Tailwind + Pinia + Router 脚手架
5. 前端：HomePage 动态模块渲染 + 横幅 + 关于 + 文章列表/详情 + 实时时钟 + 页脚
6. 前端：后台管理界面（登录 + 文章编辑 + 模块配置 + 站点设置）

### V1.5

7. 音乐播放器（CD 旋转 + 歌词滚动 + 进度控制）
8. 作品管理（前后端）
9. 留言管理（前后端）
10. 文件上传（前后端）

### V2.0

> Spec: `.trae/specs/v2.0-dashboard-logs-friends/spec.md`
> 状态：Phase 0-7 ✅ 全部完成 | 构建验证通过（vue-tsc ✅, vite build ✅, mvn package ✅）

11. [x] 数据库：创建 `friend` 表，更新 `init.sql` + `database.md`
12. [x] 后端：友链 CRUD API（AdminFriendController + FrontFriendController + FriendService + FriendMapper + entity）
13. [x] 后端：仪表盘 API（AdminDashboardController） + 操作日志 API（AdminLogController + LogUtils + 6 处埋点）
14. [x] 前端：API 层（dashboard.ts + log.ts + friend.ts）
15. [x] 前端：重写 Dashboard.vue（统计卡片） + MusicManage.vue（歌曲 CRUD + 音频上传）
16. [x] 前端：新建 OperationLog.vue（日志列表 + 类型筛选）+ FriendManage.vue（友链 CRUD）
17. [x] 前端：Router 扩展 + AdminLayout 菜单更新（11 个菜单项）
18. [x] 前端：新建 FriendLinks.vue（前台友链组件）+ HomePage 占位替换
19. [x] 前端：已审核留言展示（ContactForm.vue 新增"最新留言"区 + getPublicMessages API）
20. [x] 构建验证：vue-tsc ✅ + vite build ✅ + mvn package ✅

### V2.0+

21. [x] 账号设置功能：新增 AdminAccountController（3 个端点：查看信息/修改用户名/修改密码）+ AccountSettings.vue + account.ts API 层 + AccountInfo 类型定义 + Router 路由 + AdminLayout 菜单
