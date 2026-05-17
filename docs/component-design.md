# 组件设计文档

## 1. 组件分层设计

项目采用**三层组件架构**：

```
views/          → 页面级视图（路由入口，组合组件，管理数据获取）
components/     → 可复用组件
  ├── common/   → 通用组件（跨前台/后台共享）
  ├── front/    → 前台展示组件（HomePage 动态模块）
  └── admin/    → 后台共享组件（PageHeader, ConfirmDialog）
```

### 组件职责划分

| 层级 | 职责 | 禁止事项 |
|------|------|----------|
| **Views** | 路由入口、数据获取（API 调用）、状态管理、组件组合 | 不封装可复用 UI 逻辑 |
| **Components/front** | 独立功能模块的自包含 UI | 不直接操作路由、不处理认证 |
| **Components/common** | 跨场景复用的 UI 原子 | 不耦合业务逻辑 |
| **Components/admin** | 后台共享 UI 模式 | 不含页面级业务逻辑 |

## 2. 前台组件详解

### 2.1 HomePage（views/front/HomePage.vue）

**职责**：前台首页，动态加载并渲染启用的功能模块。

**核心机制**：
- 调用 `getFrontendModules()` 获取模块列表 + `getSiteConfig()` 获取站点配置
- 通过 `moduleComponentMap` 将 `moduleKey` 映射到具体组件
- 使用 `v-for` + `<component :is>` 动态渲染
- `useIntersectionObserver` 实现模块滚动渐入动画

**Props 分发策略**（`getModuleProps()`）：
```ts
show_about    → { aboutContent, extraConfig }
show_blog     → { maxItems, showSummary }
show_datetime → { format }
show_projects → { maxItems }
show_music_player → { maxItems }
```

**状态覆盖**：
- `loading: true` → LoadingSpinner 全屏加载
- `error != ''` → ErrorMessage 带重试按钮
- 数据就绪 → 动态模块列表 + 页脚

### 2.2 HeroBanner（components/front/HeroBanner.vue）

**职责**：页面顶部横幅区域，展示头像、站点标题和描述。

**Props**：
```ts
interface Props {
  avatarUrl?: string | null   // 头像图片 URL
  siteTitle?: string           // 站点标题（默认："个人网站"）
  siteDescription?: string     // 站点描述（默认："分享技术与思考"）
}
```

**设计要点**：
- 极光渐变背景动画（`aurora-bg` CSS animation）
- 所有 props 均有默认值，即使 API 失败也能正常渲染
- 头像加载失败时显示 SVG 占位图标
- `showScrollHint: true` 显示向下滚动提示箭头

### 2.3 MusicPlayer（components/front/MusicPlayer.vue）

**职责**：音乐播放器模块，支持 CD 旋转动画、进度条、歌词滚动。

**集成**：`useMusicPlayerStore()` Pinia Store

**功能**：
- 播放/暂停/上一首/下一首
- 进度条拖动（`<input type="range">`）
- 音量控制（Popover 弹出面板）
- 播放列表面板
- LRC 歌词滚动（`parseLrc()` + `findCurrentLrcIndex()`）

**响应式**：
- 桌面端：展开式播放器（CD + 歌词 + 控制栏）
- 移动端：迷你播放器条（Mini Player Bar）

**状态覆盖**：
- 加载中：骨架屏动画
- 错误：错误提示
- 空歌单：空状态提示

### 2.4 ProjectList（components/front/ProjectList.vue）

**职责**：作品/项目展示卡片网格。

**Props**：
```ts
interface Props {
  maxItems: number  // 最多显示数量（来自 extraConfig.max_items）
}
```

**设计**：
- `grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3`
- 卡片悬停放大 + 阴影动画
- 封面图 + 默认占位图
- NTag 技术栈标签
- 演示/Source 链接按钮
- 三态覆盖：加载中、错误、空列表

### 2.5 ContactForm（components/front/ContactForm.vue）

**职责**：访客留言表单。

**验证规则**：
- 姓名：必填
- 邮箱：必填 + 正则验证（`/^[^\s@]+@[^\s@]+\.[^\s@]+$/`）
- 内容：必填 + 最大 2000 字符

**提交流程**：
1. 表单验证 → 2. `submitContact(data)` API → 3. 成功提示 → 4. 重置表单

### 2.6 AboutMe / ArticleList / DateTimeWidget

| 组件 | Props | 数据来源 |
|------|-------|----------|
| AboutMe | `aboutContent`, `extraConfig` | `siteConfig.about_content` |
| ArticleList | `maxItems`, `showSummary` | 调用文章列表 API |
| DateTimeWidget | `format` | 客户端实时时间 |

## 3. 后台组件详解

### 3.1 AdminLayout（views/admin/AdminLayout.vue）

**职责**：后台管理布局壳，侧边栏 + 顶部栏 + 内容区。

**Provider 包裹**：
- `NConfigProvider`（Naive UI 主题）
- `NMessageProvider`（全局消息提示）
- `NDialogProvider`（全局对话框）

### 3.2 通用管理页面模式

所有后台管理页面遵循统一模式：

```ts
// 标准三态管理
const loading = ref(true)
const error = ref('')
const data = ref<ItemType[]>([])

// 分页
const pagination = reactive({
  page: 1, pageSize: 10, total: 0
})

// 数据获取
async function fetchData() {
  loading.value = true; error.value = ''
  try {
    const res = await apiCall(pagination.page, pagination.pageSize)
    data.value = res.data.data.records
    pagination.total = res.data.data.total
  } catch (err) {
    error.value = getErrorMessage(err)
  } finally {
    loading.value = false
  }
}
```

### 3.3 后台管理页面一览

| 页面 | NDataTable 列 | CRUD 操作 | 特殊功能 |
|------|--------------|-----------|----------|
| ArticleManage | 标题、分类、标签、状态、发布时间 | 新增/编辑/删除 | 置顶开关 |
| ArticleEdit | - | 创建/编辑 | Markdown 编辑器、文件上传 |
| CategoryManage | 名称、Slug、文章数、排序 | 新增/编辑/删除 | 排序调整 |
| ModuleConfig | 模块名、启用、排序、额外配置 | 切换启用/更新 | 拖拽排序 |
| ProjectManage | 封面、名称、技术栈、排序、启用 | 新增/编辑/删除 | 文件上传 |
| MusicManage | 标题、歌手、排序、启用 | 新增/编辑/删除 | 歌词编辑 |
| MessageManage | 姓名、邮箱、内容、状态 | 审核/回复/删除 | 状态筛选 |
| Settings | - | 批量保存 | 站点所有配置项 |

## 4. 通用组件

### 4.1 LoadingSpinner

```ts
interface Props {
  text?: string      // 加载提示文字
  size?: 'sm' | 'md' | 'lg'
}
```

### 4.2 ErrorMessage

```ts
interface Props {
  message: string
  retry?: boolean    // 是否显示重试按钮
}
interface Emits {
  retry: []
}
```

### 4.3 EmptyState

```ts
interface Props {
  title?: string
  description?: string
  icon?: string
}
```

### 4.4 AppFooter

```ts
interface Props {
  copyright?: string | null
  beianInfo?: string | null   // ICP 备案信息
  githubUrl?: string | null
}
```

### 4.5 AppHeader

前台顶部导航栏，包含站点 Logo、导航链接、暗色模式切换按钮。

## 5. 组件开发规范

### 5.1 文件结构
```vue
<template>
  <!-- 模板 -->
</template>

<script setup lang="ts">
// 1. 导入（Vue → 第三方 → 项目内部）
// 2. Props 定义
// 3. Emits 定义
// 4. 响应式状态（ref, reactive, computed）
// 5. 函数/方法
// 6. 生命周期（onMounted, watch 等）
</script>

<style scoped>
/* 仅在 Tailwind 无法满足需求时使用 */
</style>
```

### 5.2 Props 规范
- 使用 TypeScript interface 定义
- 提供默认值（使用 `withDefaults`）
- 可选 props 使用 `?` 标记
- 布尔 props 使用 `??` 而非 `||`（避免 `false` 被错误替换）

### 5.3 三态覆盖原则
每个涉及数据获取的组件必须覆盖三种状态：
1. **加载态**：`v-if="loading"` → LoadingSpinner / NSkeleton
2. **错误态**：`v-else-if="error"` → ErrorMessage / NResult
3. **空数据态**：`v-else-if="!data.length"` → EmptyState
4. **正常态**：`v-else` → 实际内容

### 5.4 暗色模式支持
- 所有背景色添加 `dark:` 变体：`bg-white dark:bg-slate-800`
- 所有文字色添加 `dark:` 变体：`text-slate-900 dark:text-slate-100`
- 所有边框色添加 `dark:` 变体：`border-slate-200 dark:border-slate-700`