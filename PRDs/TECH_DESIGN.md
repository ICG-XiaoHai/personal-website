# 技术设计文档 – 个人网站

| 文档版本 | 修改日期   | 修改人        | 说明                             |
| -------- | ---------- | ------------- | -------------------------------- |
| V1.0     | 2026-05-15 | AI 全栈工程师 | 初稿，基于 PRD V2.1 与数据库 DDL |
| V1.1     | 2026-05-16 | AI 全栈工程师 | V2.0 功能设计说明（仪表盘/日志/友链）；已知陷阱表更新；前端结构图更新 |
| V1.2     | 2026-05-17 | AI 全栈工程师 | 全面更新前端结构图（.js→.ts + 35+ 文件）；修正 §4.8）章节编号乱序；更新API 端点表（30+ 端→43 端点）；补充账号设置账号设置/dashboard/log/friend 端点 |

---

## 1. 技术栈选择

### 1.1 前端

| 类别           | 技术                            | 说明                               |
| -------------- | ------------------------------- | ---------------------------------- |
| 框架           | Vue 3 (Composition API)         | 现代化响应式框架                   |
| 语言           | TypeScript（推荐） / JavaScript | 增强代码健壮性                     |
| 构建工具       | Vite                            | 极速开发与构建                     |
| UI 库          | Inspira UI (Vue 移植版)         | 提供朴素风格 + 酷炫动效组件        |
| 样式方案       | Tailwind CSS                    | 与 Inspira UI 原生搭配             |
| 状态管理       | Pinia                           | 管理音乐播放器、模块配置等全局状态 |
| HTTP 客户端    | Axios                           | 封装 API 请求                      |
| 路由           | Vue Router 4                    | SPA 路由，支持转场动画             |
| 编辑器（后台） | md-editor-v3 或 v-md-editor     | Markdown 编辑与预览                |
| 歌词解析       | 自定义 LRC 解析器               | 轻量无依赖                         |
| 音频控制       | HTML5 Audio API                 | 原生播放控制                       |

### 1.2 后端

| 类别     | 技术                    | 说明                              |
| -------- | ----------------------- | --------------------------------- |
| 语言     | Java 17                 | LTS 版本                          |
| 框架     | Spring Boot 2.7.x / 3.x | 快速构建 REST API                 |
| 安全框架 | Spring Security + JWT   | 认证与授权                        |
| ORM      | MyBatis-Plus            | 简化数据库操作，灵活 SQL          |
| 数据库   | MySQL 8.0               | 关系型存储                        |
| 连接池   | HikariCP                | Spring Boot 默认，高性能          |
| 文件存储 | 本地文件系统            | 开发 / 上线初期使用（可配置路径） |
| API 文档 | Knife4j (Swagger 增强)  | 自动生成接口文档                  |
| 工具库   | Lombok, Hutool          | 简化代码，常用工具                |
| 日志     | SLF4J + Logback         | 默认日志框架                      |

### 1.3 部署与运维

| 类别       | 技术                       | 说明                                |
| ---------- | -------------------------- | ----------------------------------- |
| 容器化     | Docker                     | 统一环境                            |
| Web 服务器 | Nginx                      | 反向代理 + 静态资源（前端构建产物） |
| 进程管理   | Docker Compose（可选）     | 编排后端 + MySQL + Nginx            |
| 操作系统   | Linux (Ubuntu 20.04/22.04) | 推荐腾讯云/阿里云轻量服务器         |

### 1.4 开发工具

- IDE：IntelliJ IDEA（后端）+ VS Code（前端）
- 版本控制：Git
- 接口测试：Postman / Apifox

---

## 2. 项目结构

### 2.1 后端项目结构（Spring Boot + Maven）

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/example/personalweb/
│   │   │   ├── controller/          # 控制器层（REST API）
│   │   │   │   ├── admin/           # 后台管理接口（需认证）
│   │   │   │   └── front/           # 前台公开接口
│   │   │   ├── service/             # 业务逻辑层
│   │   │   │   ├── impl/            # 服务实现类
│   │   │   ├── mapper/              # MyBatis-Plus Mapper 接口
│   │   │   ├── entity/              # 数据库实体类（对应表）
│   │   │   ├── dto/                 # 数据传输对象（请求/响应）
│   │   │   ├── config/              # 配置类（Security, WebMvc, Swagger）
│   │   │   ├── utils/               # 工具类（JWT, 文件上传, 验证码）
│   │   │   ├── exception/           # 全局异常处理
│   │   │   └── PersonalWebApplication.java  # 启动类
│   │   └── resources/
│   │       ├── application.yml      # 主配置文件
│   │       ├── application-dev.yml  # 开发环境
│   │       ├── application-prod.yml # 生产环境
│   │       ├── mapper/              # MyBatis XML 映射文件（如需）
│   │       └── db/                  # 数据库初始化脚本（DDL + 初始数据）
│   └── test/                        # 单元测试
├── uploads/                         # 文件上传目录（本地存储）
│   ├── images/
│   └── music/
├── pom.xml                          # Maven 依赖
└── README.md
```

### 2.2 前端项目结构（Vue 3 + Vite + TypeScript）

```
frontend/
├── public/                          # 静态资源（favicon等）
├── src/
│   ├── assets/                      # 样式、图片等资源
│   │   ├── styles/
│   │   │   ├── tailwind.css         # Tailwind 入口
│   │   │   └── global.css           # 自定义全局样式（动画、天蓝主题）
│   ├── types/                       # TypeScript 类型定义
│   │   └── index.ts
│   ├── components/                  # 可复用组件
│   │   ├── common/                  # 通用组件（Header, Footer, Loading）
│   │   │   ├── AppHeader.vue
│   │   │   ├── AppFooter.vue
│   │   │   ├── LoadingSpinner.vue
│   │   │   ├── EmptyState.vue
│   │   │   └── ErrorMessage.vue
│   │   ├── front/                   # 前台专用组件
│   │   │   ├── HeroBanner.vue
│   │   │   ├── AboutMe.vue
│   │   │   ├── ArticleList.vue
│   │   │   ├── ProjectList.vue
│   │   │   ├── ContactForm.vue
│   │   │   ├── DateTimeWidget.vue
│   │   │   ├── FriendLinks.vue
│   │   │   └── MusicPlayer.vue      # 音乐播放器（核心）
│   │   └── admin/                   # 后台专用组件
│   │       ├── ConfirmDialog.vue
│   │       └── PageHeader.vue
│   ├── views/                       # 页面视图
│   │   ├── front/                   # 前台页面
│   │   │   ├── HomePage.vue         # 首页（模块动态渲染）
│   │   │   ├── ArticleDetail.vue    # 文章详情页
│   │   │   └── NotFound.vue         # 404 页面
│   │   └── admin/                   # 后台页面
│   │       ├── Login.vue
│   │       ├── AdminLayout.vue
│   │       ├── Dashboard.vue
│   │       ├── ArticleManage.vue
│   │       ├── ArticleEdit.vue
│   │       ├── CategoryManage.vue
│   │       ├── ProjectManage.vue
│   │       ├── ModuleConfig.vue
│   │       ├── MusicManage.vue
│   │       ├── MessageManage.vue
│   │       ├── OperationLog.vue
│   │       ├── FriendManage.vue
│   │       ├── AccountSettings.vue
│   │       └── Settings.vue
│   ├── router/                      # 路由配置
│   │   └── index.ts                 # 路由定义及守卫
│   ├── stores/                      # Pinia 状态管理
│   │   ├── modules/
│   │   │   ├── auth.ts              # 认证状态
│   │   │   ├── musicPlayer.ts       # 播放器状态（当前歌曲、播放状态、进度）
│   │   │   └── frontendModules.ts   # 前台模块配置缓存
│   │   └── index.ts
│   ├── api/                         # API 请求封装
│   │   ├── request.ts               # Axios 实例（拦截器）
│   │   ├── article.ts
│   │   ├── module.ts
│   │   ├── music.ts
│   │   ├── project.ts
│   │   ├── contact.ts
│   │   ├── upload.ts
│   │   ├── siteConfig.ts
│   │   ├── category.ts
│   │   ├── auth.ts
│   │   ├── dashboard.ts
│   │   ├── log.ts
│   │   ├── friend.ts
│   │   ├── account.ts
│   │   └── index.ts                 # 统一导出
│   ├── utils/                       # 工具函数
│   │   ├── lrcParser.ts             # LRC 歌词解析与时间同步
│   │   ├── dateTime.ts
│   │   ├── moduleConfig.ts          # extraConfig JSON 解析
│   │   └── storage.ts
│   ├── App.vue
│   └── main.ts
├── index.html
├── vite.config.ts
├── tailwind.config.ts
├── .env.development
├── .env.production
└── package.json
```

---

## 3. 数据模型

数据库完整 DDL 已单独提供（`database.md`），此处仅列出核心实体及关系概要。

| 实体     | 对应表                   | 关键字段                                      | 关联                   |
| -------- | ------------------------ | --------------------------------------------- | ---------------------- |
| 模块配置 | `frontend_module_config` | module_key, enabled, sort_order, extra_config | -                      |
| 文章分类 | `category`               | id, name, slug                                | 一对多 → article       |
| 文章     | `article`                | id, title, content, status, category_id       | 多对一 → category      |
| 作品     | `project`                | id, name, cover_image, enabled                | -                      |
| 歌曲     | `music_song`             | id, title, artist, audio_url, lrc_content     | -                      |
| 站点配置 | `site_config`            | config_key, config_value                      | -                      |
| 管理员   | `admin_user`             | id, username, password_hash                   | 一对多 → operation_log |
| 留言     | `contact_message`        | id, name, email, content, status              | -                      |
| 操作日志 | `operation_log`          | id, admin_user_id, operation, detail          | 多对一 → admin_user    |

**ER 图示意**（文字描述）：

- `category` ←→ `article`：一对多（一个分类有多篇文章）
- `admin_user` ←→ `operation_log`：一对多（一个管理员有多条操作日志）
- 其余表相互独立（无外键依赖），便于扩展。

---

## 4. 关键技术点（难点与解决方案）

### 4.1 前台模块动态渲染

**问题**：前台需要根据后台配置的 `enabled` 和 `sort_order` 动态渲染组件，且配置变更后实时生效。

**方案**：
- 前端请求 `GET /api/frontend/modules` 获取配置数组。
- 使用 Vue 的 `<component :is="componentMap[moduleKey]" />` 动态渲染。
- 配合 `v-for` 按 `sort_order` 排序渲染。
- 配置缓存：使用 Pinia 存储，页面刷新时重新请求；后台保存配置后，可主动触发前端重新拉取（WebSocket 或简单轮询，MVP 可手动刷新）。

**代码示例**（简化）：

```vue
<template>
  <div v-for="mod in enabledModules" :key="mod.moduleKey">
    <component :is="moduleComponents[mod.moduleKey]" :config="mod" />
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { useModuleStore } from '@/stores/modules';
const moduleStore = useModuleStore();
const enabledModules = computed(() => moduleStore.enabledSortedModules);
const moduleComponents = {
  show_about: AboutMe,
  show_blog: ArticleList,
  show_music_player: MusicPlayer,
  // ...
};
</script>
```

### 4.2 音乐播放器：CD 旋转 + 歌词滚动同步

**难点**：
- CD 碟片播放时匀速旋转，暂停时停止动画。
- 歌词 LRC 解析与 `currentTime` 同步，高亮当前行并自动滚动。
- 进度条拖拽时精准跳转。

**方案**：
- CD 动画：绑定 `class="{ 'rotating': isPlaying }"`，CSS `animation: spin 8s linear infinite;`。
- 歌词解析：编写 `parseLrc(lrcText)` 函数，返回 `[{ time, text }]` 数组。监听 `audio` 的 `timeupdate` 事件，找出当前行，设置高亮并调用 `container.scrollTo({ top, behavior: 'smooth' })` 在容器内滚动。
  - **⚠️ 警告**：必须使用 `container.scrollTo()` 而非 `scrollIntoView()`，后者会滚动整个页面导致页面位置跳动。计算公式：`container.scrollTop + activeRect.top - containerRect.top - containerRect.height/2 + activeRect.height/2`。
- 进度条：使用 `<input type="range">`，绑定 `@input` 事件更新 `audio.currentTime`，并用 `requestAnimationFrame` 节流更新 UI 进度显示。
- 注意：音频跨域问题（若使用外链），需后端配置 CORS 或使用同源文件。

### 4.3 后台 Markdown 编辑器集成

**难点**：安全存储 HTML，防止 XSS；预览与编辑同步。

**方案**：
- 使用 `md-editor-v3`（Vue 3 版本），支持实时预览、图片上传。
- 图片上传：调用后端 `/api/admin/upload`，返回 URL 后自动插入。
- 内容存储：数据库保存原始 Markdown，前端展示时使用 `marked` 或 `v-md-editor` 的预览组件渲染为 HTML，并启用 DOMPurify 过滤 XSS。

### 4.4 文件上传（图片、音频）

**难点**：限制文件类型和大小，防止恶意文件，存储路径规划。

**方案**：
- 后端使用 `MultipartFile` 接收，校验文件扩展名和 MIME 类型。
- 存储路径：`/uploads/images/`（按日期分目录），`/uploads/music/`。
- 返回可访问的 URL（如 `/uploads/images/2026/05/xxx.jpg`）。
- Nginx 配置静态资源映射，或 Spring Boot 配置 `addResourceHandlers`。
- 安全：限制上传大小（Spring 配置 `max-file-size`），扫描病毒可略（个人网站）。

### 4.5 认证与授权（JWT + Spring Security）

**难点**：前后端分离下的无状态认证，接口权限控制。

**方案**：
- 用户登录：`/api/admin/login` 验证用户名密码，生成 JWT 返回。
- 客户端存储：存放在 `localStorage` 或 `cookie`（HttpOnly 更安全，但实现复杂）。建议 `localStorage` + 请求头 `Authorization: Bearer <token>`。
- Spring Security 配置：禁用 session，设置 `JwtAuthenticationFilter` 拦截请求，解析 token 并设置 `SecurityContext`。
- 权限控制：使用 `@PreAuthorize("hasRole('ADMIN')")` 注解或基于路径的配置。
- 登出：前端删除 token 即可，后端可维护 token 黑名单（可选，MVP 不做）。

### 4.6 模块配置的扩展配置（extra_config）处理

**难点**：不同模块有不同的配置项（如文章列表的最大条数，音乐播放器是否自动播放），需要动态读取 JSON 并影响组件行为。

**方案**：
- 后端 DTO：`ModuleUpdateRequest.extraConfig` 使用 `Object` 类型接收前端 JSON 对象（非 `String`，避免 Jackson 反序列化失败）。
- 后端 Service：通过 `ObjectMapper.writeValueAsString()` 将 Object 序列化为 JSON 字符串后存入数据库实体（实体层 `extraConfig` 为 `String` 类型，对应数据库 `json` 字段）。
- 前端：组件接收 `config` prop（包含 `extraConfig`），根据 key 取值并提供默认值。
- 后台管理：针对不同 module_key，前端动态渲染不同的配置表单（如数字输入、开关等）。可在前端维护一个配置模板映射。
- **注意**：`enabled` 字段在后端实体为 `Integer`（0/1），Jackson 序列化前端收到的是数字而非布尔值，前端 `ModuleConfig.vue` 加载时需显式转为 boolean（`!!(m as any).enabled`）。

### 4.7 动画与转场的性能优化

**难点**：大量 CSS 动画可能影响页面渲染性能，尤其在滚动监听和歌词同步时。

**方案**：
- 使用 `will-change` 属性提示浏览器优化。
- 歌词滚动同步使用 `requestAnimationFrame` 而非 `setInterval`。
- 滚动入场动画：使用 `Intersection Observer` API（VueUse 封装），避免滚动事件密集触发。
  - **⚠️ 关键警告**：使用 `useIntersectionObserver` 时，必须传入独立的 `ref<HTMLElement | null>` 对象。禁止使用 `reactive()` + getter 函数模式——VueUse 的 `unrefElement` 不会递归执行 getter，导致 Observer 监听的是函数而非 DOM 元素。
  - **⚠️ 禁止 fallbackTimer**：不得使用 `setTimeout` 强制显示所有模块，这会完全破坏滚动入场动画效果。必须仅依赖 IntersectionObserver。
  - 推荐配置：`threshold: 0.1`，CSS `transition-all duration-500 ease-out`。
- 为动画元素添加 `transform: translateZ(0)` 开启 GPU 加速。
- 检测 `prefers-reduced-motion`，若用户要求减少动画，则禁用所有动画效果。

### 4.8 Naive UI 后台管理的 Provider 组件要求

**难点**：Naive UI 的 `useMessage()`、`useNotification()`、`useDialog()` 等 composable 需要对应的 Provider 组件存在于祖先组件树中，否则在运行时会抛出错误导致页面空白。

**方案**：
- **`App.vue`（全局）**：必须包裹 `<n-config-provider>` → `<n-message-provider>` → `<n-dialog-provider>`。前台组件（如 `ContactForm` 使用 `useMessage()`）依赖这些全局 Provider。
- **`AdminLayout.vue`（后台）**：需额外包裹 `<n-notification-provider>`。
- **完整层级**：`<n-config-provider>` → `<n-notification-provider>` → `<n-message-provider>` → `<n-dialog-provider>` → 页面内容。
- 不能仅依赖 `<n-config-provider>`，它只提供主题配置，不提供消息/通知/对话框的注入上下文。
- **⚠️ 注意**：`useMessage()` / `useNotification()` / `useDialog()` 必须在 `<script setup>` 顶层调用，但必须确保 Provider 在组件挂载前已存在（在祖先组件中声明）。

### 4.9 Router 滚动行为（scrollBehavior）设计

**问题**：刷新页面时浏览器默认恢复滚动位置，可能与模块渐进入场动画冲突。

**方案**（[router/index.ts](file:///d:/vibecoding_projects/personal-website%20-%20trae-cn%20+%20dsv4pro/frontend/src/router/index.ts#L88-L95)）：
```ts
scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition  // SPA 内导航（前进/后退）：恢复位置
    }
    return { top: 0 }       // 首次加载/刷新：回到顶部
}
```
- 刷新/首次加载时强制回到顶部，确保 IntersectionObserver 正常触发渐入动画。
- SPA 内导航（前进/后退按钮）保留 `savedPosition` 恢复滚动位置。

### 4.10 无需 Redis 的防暴力破解

**方案**：
- 使用内存缓存：`ConcurrentHashMap` 记录 `username -> failedCount + 锁定到期时间`。
- 重启服务器会丢失计数，但对于个人网站可接受。
- 或使用数据库表 `login_attempt` 记录，但会增加复杂度和查询开销。推荐内存缓存简单实现。

---

## 5. 接口设计约定（概要）

### 5.1 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

| code 范围 | 含义                |
| --------- | ------------------- |
| 200       | 成功                |
| 400       | 请求参数错误        |
| 401       | 未认证或 token 失效 |
| 403       | 无权限              |
| 404       | 资源不存在          |
| 500       | 服务器内部错误      |

### 5.2 主要 API 端点（示例）

| 方法   | 路径                                 | 说明                           | 认证 |
| ------ | ------------------------------------ | ------------------------------ | ---- |
| GET    | `/api/front/modules`                 | 获取前台启用的模块列表         | 否   |
| GET    | `/api/front/articles`                | 获取已发布文章列表（分页）     | 否   |
| GET    | `/api/front/articles/{id}`           | 获取文章详情                   | 否   |
| GET    | `/api/front/projects`                | 获取作品列表                   | 否   |
| GET    | `/api/front/music/playlist`          | 获取启用的歌曲列表             | 否   |
| POST   | `/api/front/contact`                 | 提交留言                       | 否   |
| GET    | `/api/front/contact/messages`        | 获取已审核留言列表（分页）     | 否   |
| GET    | `/api/front/site-config`             | 获取站点基础信息               | 否   |
| GET    | `/api/front/friends`                 | 获取友链列表                   | 否   |
| POST   | `/api/admin/login`                   | 管理员登录                     | 否   |
| GET    | `/api/admin/account`                 | 获取当前管理员账号信息         | 是   |
| PUT    | `/api/admin/account/username`        | 修改用户名                     | 是   |
| PUT    | `/api/admin/account/password`        | 修改密码                       | 是   |
| GET    | `/api/admin/dashboard`               | 仪表盘统计                     | 是   |
| GET    | `/api/admin/logs`                    | 操作日志列表（分页）           | 是   |
| GET    | `/api/admin/modules`                 | 获取所有模块配置               | 是   |
| PUT    | `/api/admin/modules/{moduleKey}`     | 更新模块配置                   | 是   |
| PUT    | `/api/admin/modules/sort`            | 模块排序                       | 是   |
| GET    | `/api/admin/articles`                | 文章列表（含草稿，分页）       | 是   |
| POST   | `/api/admin/articles`                | 创建文章                       | 是   |
| PUT    | `/api/admin/articles/{id}`           | 更新文章                       | 是   |
| DELETE | `/api/admin/articles/{id}`           | 删除文章                       | 是   |
| GET    | `/api/admin/categories`              | 所有分类                       | 是   |
| POST   | `/api/admin/categories`              | 创建分类                       | 是   |
| PUT    | `/api/admin/categories/{id}`         | 更新分类                       | 是   |
| DELETE | `/api/admin/categories/{id}`         | 删除分类                       | 是   |
| GET    | `/api/admin/projects`                | 作品列表（分页）               | 是   |
| POST   | `/api/admin/projects`                | 创建作品                       | 是   |
| PUT    | `/api/admin/projects/{id}`           | 更新作品                       | 是   |
| DELETE | `/api/admin/projects/{id}`           | 删除作品                       | 是   |
| GET    | `/api/admin/music/songs`             | 歌曲列表（分页）               | 是   |
| POST   | `/api/admin/music/songs`             | 添加歌曲                       | 是   |
| PUT    | `/api/admin/music/songs/{id}`        | 更新歌曲                       | 是   |
| DELETE | `/api/admin/music/songs/{id}`        | 删除歌曲                       | 是   |
| GET    | `/api/admin/messages`                | 留言列表（分页）               | 是   |
| PUT    | `/api/admin/messages/{id}/review`    | 审核留言                       | 是   |
| DELETE | `/api/admin/messages/{id}`           | 删除留言                       | 是   |
| GET    | `/api/admin/friends`                 | 友链列表（分页）               | 是   |
| POST   | `/api/admin/friends`                 | 创建友链                       | 是   |
| PUT    | `/api/admin/friends/{id}`            | 更新友链                       | 是   |
| DELETE | `/api/admin/friends/{id}`            | 删除友链                       | 是   |
| POST   | `/api/admin/upload`                  | 上传文件（图片/音频）          | 是   |

---

## 6. 开发与部署建议

### 6.1 本地开发环境

- 后端：`application-dev.yml` 配置 MySQL 连接（`localhost:3306`），文件上传路径为 `./uploads`。
- 前端：Vite 代理配置将 `/api` 请求代理到 `http://localhost:8080`。
- 同时启动后端（`mvn spring-boot:run`）和前端（`npm run dev`）。

### 6.2 生产环境部署

- 前端构建：`npm run build` 生成 `dist` 目录。
- 后端打包：`mvn clean package` 生成 `jar` 文件。
- 使用 Nginx：
  - 所有静态资源（前端 dist）由 Nginx 直接返回。
  - API 请求反向代理到后端 jar 运行的端口（如 8080）。
  - 音乐、图片等上传文件目录 `/uploads` 也由 Nginx 提供静态访问。
- 使用 Docker Compose 编排（可选），包含 MySQL、后端应用、Nginx。

### 6.3 安全加固清单

- 生产环境数据库密码使用环境变量，不写在配置文件中。
- 修改 `admin` 默认密码。
- 后台路径可考虑非标准路径（如 `/my-secret-admin`），增加一层隐藏。
- 启用 HTTPS（使用 Let's Encrypt 免费证书）。
- Nginx 配置限制上传文件大小，防止大文件攻击。

---

**文档结束**