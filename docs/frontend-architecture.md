# 前端架构说明

## 1. 技术栈概览

| 类别 | 技术 | 版本 | 用途 |
|------|------|------|------|
| 框架 | Vue 3 | 3.4.27 | 响应式 UI 框架，Composition API + `<script setup>` |
| 构建工具 | Vite | 5.2.12 | 开发服务器 + 生产构建 |
| 类型系统 | TypeScript | 5.4.5 | 静态类型检查 |
| UI 组件库 | Naive UI | 2.44.1 | 管理后台 UI 组件（NDataTable, NModal, NInput 等） |
| CSS 框架 | Tailwind CSS | 3.4.4 | 原子化 CSS，`dark:` 前缀实现暗色模式 |
| 状态管理 | Pinia | 2.1.7 | 全局状态管理（auth, modules, musicPlayer） |
| 路由 | Vue Router | 4.3.2 | SPA 路由，支持路由守卫 |
| HTTP 客户端 | Axios | 1.7.2 | HTTP 请求，拦截器注入 JWT Token |
| 工具库 | VueUse | 14.3.0 | Composition API 工具集（useIntersectionObserver 等） |
| Markdown | marked + DOMPurify | 18.0.3 / 3.4.3 | Markdown 渲染 + XSS 防护 |
| 富文本编辑器 | md-editor-v3 | 6.5.0 | Markdown 编辑器（后台文章编辑） |

## 2. 项目目录结构

```
frontend/src/
├── main.ts                  # 应用入口：创建 Vue 实例，注册 Router、Pinia
├── App.vue                  # 根组件：NConfigProvider + NMessageProvider + NDialogProvider
├── api/                     # API 层
│   ├── request.ts           # Axios 实例 + 请求/响应拦截器（JWT注入、统一错误处理）
│   ├── index.ts             # API 模块汇总导出
│   ├── auth.ts              # 登录认证 API
│   ├── article.ts           # 文章 API（前台 + 后台）
│   ├── category.ts          # 分类 API
│   ├── module.ts            # 前台模块配置 API
│   ├── siteConfig.ts        # 站点配置 API
│   ├── project.ts           # 作品/项目 API
│   ├── music.ts             # 音乐/歌曲 API
│   ├── contact.ts           # 留言/消息 API
│   └── upload.ts            # 文件上传 API
├── components/              # 可复用组件
│   ├── common/              # 通用组件（AppHeader, AppFooter, LoadingSpinner, ErrorMessage, EmptyState）
│   ├── front/               # 前台模块组件（HeroBanner, AboutMe, ArticleList, DateTimeWidget, MusicPlayer, ProjectList, ContactForm）
│   └── admin/               # 后台共享组件（PageHeader, ConfirmDialog）
├── composables/             # Vue Composition API 封装
│   ├── useDarkMode.ts       # 暗色模式切换
│   ├── useMarkdown.ts       # Markdown 渲染（marked + DOMPurify）
│   └── useNaiveTheme.ts     # Naive UI 主题集成
├── stores/                  # Pinia 状态管理
│   ├── index.ts             # Store 汇总导出
│   └── modules/
│       ├── auth.ts          # 认证状态（token, user, login/logout）
│       ├── frontendModules.ts # 前台模块配置状态
│       └── musicPlayer.ts   # 音乐播放器状态
├── router/                  # 路由配置
│   └── index.ts             # 所有路由定义 + 导航守卫
├── types/                   # TypeScript 类型定义
│   └── index.ts             # 全部接口类型（ApiResponse, 实体类型, 表单类型）
├── utils/                   # 工具函数
│   ├── dateTime.ts          # 日期时间格式化
│   ├── lrcParser.ts         # LRC 歌词解析
│   ├── moduleConfig.ts      # extraConfig JSON 解析
│   └── storage.ts           # localStorage 封装
├── views/                   # 页面级视图
│   ├── front/               # 前台页面（HomePage, ArticleDetail, NotFound）
│   └── admin/               # 后台页面（AdminLayout, Login, Dashboard, 各管理页面）
└── assets/
    └── styles/
        ├── main.css         # Tailwind 入口 + 全局样式
        └── transitions.css  # 全局过渡动画
```

## 3. 数据流架构

```
┌─────────────┐     Axios Request     ┌──────────────┐
│   Views     │ ─────────────────────→│  API Layer   │
│  (Pages)    │ ←─────────────────────│  (api/*.ts)  │
│             │     Axios Response    │              │
└──────┬──────┘                       └──────┬───────┘
       │                                     │  调用
       │ 使用                                │
       ↓                                     ↓
┌─────────────┐                     ┌──────────────┐
│  Components │ ←──── props ────────│ Backend API  │
│  (components│ ←──── v-bind ───────│  /api/...    │
│   /front/)  │                     │              │
└──────┬──────┘                     └──────┬───────┘
       │                                     │
       │ 读取/写入                            │ JPA/MyBatis-Plus
       ↓                                     ↓
┌─────────────┐                     ┌──────────────┐
│   Pinia     │                     │   Database   │
│   Stores    │                     │   MySQL      │
└─────────────┘                     └──────────────┘
```

### 关键数据流

1. **HomePage 模块加载**：
   - `onMounted()` → `fetchData()` → `Promise.all([getFrontendModules(), getSiteConfig()])`
   - API 返回数据 → `parseExtraConfig()` 解析 JSON 字符串 → 存入 `modules` ref
   - `enabledModules` computed 过滤 `enabled: true` 并按 `sortOrder` 排序
   - 模板 `v-for` 遍历 → `moduleComponentMap.get(mod.moduleKey)` 动态渲染组件
   - `getModuleProps()` 按 `moduleKey` 分发 props（如 `maxItems`, `showSummary`）

2. **IntersectionObserver 渐入动画**：
   - 为每个模块创建 `ref<HTMLElement | null>` → `useIntersectionObserver` 监听
   - Observer 回调设置 `moduleVisible[key] = true` → CSS `opacity-0 → opacity-100` 动画
   - **回退机制**：`watch(enabledModules)` + `nextTick()` + `setTimeout(1.5s)` 确保模块最终可见

3. **管理员认证流程**：
   - 登录 → `authStore.login()` → POST `/api/admin/auth/login` → 获取 JWT Token
   - Token 存入 `localStorage` → Axios 请求拦截器自动附加 `Authorization: Bearer <token>`
   - 路由守卫 `beforeEnter` 检查 Token → 无 Token 跳转登录页
   - 401 响应 → 拦截器清除 Token → 跳转登录页

## 4. 路由设计

```
/                          → HomePage       （前台首页，动态模块渲染）
/article/:id               → ArticleDetail  （文章详情页）
/admin/login               → Login          （管理员登录）
/admin                     → AdminLayout    （后台布局壳）
  ├── /admin/dashboard     → Dashboard      （仪表盘）
  ├── /admin/articles      → ArticleManage  （文章管理）
  ├── /admin/articles/edit → ArticleEdit    （文章编辑）
  ├── /admin/articles/:id  → ArticleEdit    （文章编辑）
  ├── /admin/categories    → CategoryManage （分类管理）
  ├── /admin/modules       → ModuleConfig   （模块配置）
  ├── /admin/projects      → ProjectManage  （项目管理）
  ├── /admin/music         → MusicManage    （音乐管理）
  ├── /admin/messages      → MessageManage  （留言管理）
  ├── /admin/settings      → Settings       （站点设置）
  └── /:pathMatch(.*)*     → NotFound       （404 页面）
```

### 路由守卫策略
- **前台路由**：无需认证
- **后台路由**（`/admin/*`）：
  - 登录页 `/admin/login`：无需认证，已登录自动跳转 `/admin/dashboard`
  - 其他后台路由：`meta.requiresAuth: true`，`beforeEnter` 检查 `localStorage.token`

## 5. 状态管理架构

采用 **Pinia** 模块化管理：

| Store | 职责 | 关键 State |
|-------|------|------------|
| `useAuthStore` | 管理员认证状态 | `token`, `username`, `avatar` |
| `useFrontendModulesStore` | 前台模块配置缓存 | `modules[]`, `siteConfig` |
| `useMusicPlayerStore` | 音乐播放器全局状态 | `currentSong`, `isPlaying`, `progress`, `volume`, `playlist[]` |

### Pinia 使用规范
```ts
// stores/modules/example.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useExampleStore = defineStore('example', () => {
  // 使用 Composition API 风格
  const data = ref<MyType[]>([])
  const loading = ref(false)

  const processedData = computed(() => data.value.filter(...))

  async function fetchData() { /* ... */ }

  return { data, loading, processedData, fetchData }
})
```

## 6. 构建与部署

### 开发环境
```bash
# 前端开发服务器（端口 5173，代理 /api 到 localhost:8080）
cd frontend && npm run dev

# 后端 Spring Boot（端口 8080）
cd backend && mvn spring-boot:run
```

### 生产构建
```bash
cd frontend
npm run build  # 输出到 dist/ 目录，由后端 WebMvcConfig 托管
```

### Vite 代理配置
```ts
// vite.config.ts
server: {
  port: 5173,
  proxy: {
    '/api': { target: 'http://localhost:8080', changeOrigin: true },
    '/uploads': { target: 'http://localhost:8080', changeOrigin: true }
  }
}
```

生产环境中，后端 `WebMvcConfig` 直接托管 `dist/` 静态资源，无需代理。

## 7. 主题与样式架构

### Tailwind CSS 配置
- `darkMode: 'class'`：通过 HTML `class="dark"` 切换暗色模式
- 自定义颜色：
  - `primary`: sky-400（浅色）/ sky-300（暗色）
  - `accent`: amber-500（浅色）/ amber-400（暗色）
- 自定义动画：`spin-slow`, `fade-in-up`, `fade-in`
- 插件：`@tailwindcss/typography`（文章排版）

### 暗色模式切换
- `useDarkMode.ts` composable：监听 `prefers-color-scheme` 媒体查询 + `localStorage` 持久化
- `useNaiveTheme.ts` composable：同步 Naive UI 组件库主题

### CSS 命名约定
- 优先使用 Tailwind 原子类
- 复杂动画使用 `<style scoped>` 内联（如 `aurora-bg` 极光背景）
- 避免深层嵌套选择器