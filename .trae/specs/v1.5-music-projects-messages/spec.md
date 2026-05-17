# V1.5.1 音乐播放器 + 作品管理 + 留言管理 + 文件上传 Spec

> **修订记录**：V1.5.1 补充 extraConfig 数据流修复（后端 JSON 字符串 → 前端 `JSON.parse`）、`autoSave` 回滚修复、新建 `utils/moduleConfig.ts` 共享工具。

## Why

V1.0 MVP 已完成前台首页动态渲染、文章管理、站点设置和模块配置。V1.5 需要交付音乐播放器（CD 旋转 + 歌词滚动）、作品管理（展示 + 后台 CRUD）、留言管理（审核流）。后端 API 已全部就绪，前端需新建 4 个组件 + 2 个管理页面 + 3 个 API 文件。

**前置修复 A**（IntersectionObserver）：当前 HomePage.vue 存在 `useIntersectionObserver` 误用 bug（`unrefElement` 将 getter 函数当作最终值、不递归执行），导致所有动态模块处于 `opacity-0` 不可见状态。V1.5 开发前必须先修复此 bug，否则所有新增模块同样无法展示。

**前置修复 B**（extraConfig 数据流，✅ 已完成）：后端 `FrontendModuleConfig.extraConfig` 字段为 `String` 类型（存储 JSON 字符串），Jackson 序列化后 Axios 收到的值是 JS `string` 而非 `object`。前端代码直接调用 `Object.keys(string)` 和 `...string` 导致解析为垃圾对象，所有 `extraConfig` 属性（如 `max_items`）恒为 `undefined`，需统一通过 `JSON.parse` 处理。

## What Changes

- **修复前端 (1 文件)**：HomePage.vue — `reactive()` → `ref()` 修复 IntersectionObserver 不生效导致动态模块 invisible
- **修复前端 extraConfig 数据流 (3 文件，✅ 已完成)**：`utils/moduleConfig.ts`（新建）、`views/admin/ModuleConfig.vue`（fetchModules 解析 + autoSave 回滚）、`views/front/HomePage.vue`（fetchData 解析）
- **新建前端 API (3 文件)**：`api/music.ts`、`api/project.ts`、`api/contact.ts`
- **新建前端 (4 组件)**：MusicPlayer.vue、ProjectList.vue、ProjectManage.vue（重写）、MessageManage.vue（重写）
- **修改前端 (1 页面)**：HomePage.vue — `show_music_player`/`show_projects`/`show_contact` 占位替换 + ContactForm 内联
- **集成前端 (1 组件)**：文件上传按钮集成到 ArticleEdit、ProjectManage
- **后续验证 (1 工具)**：`utils/lrcParser.ts` 已预置，需验证；`stores/modules/musicPlayer.ts` 已预置，需对接
- **共享工具 (1 文件，✅ 已完成)**：`utils/moduleConfig.ts` — `parseExtraConfig()` 统一解析后端返回的 JSON 字符串

## Impact

- Affected specs: v1-phase4-7-frontend（V1.0 前台）
- Affected code (前端): components/front/MusicPlayer.vue, components/front/ProjectList.vue, views/admin/ProjectManage.vue, views/admin/MessageManage.vue, views/front/HomePage.vue, views/admin/ModuleConfig.vue, utils/moduleConfig.ts, api/music.ts, api/project.ts, api/contact.ts
- Affected code (后端): 全部已就绪，无需修改

---

## ADDED Requirements

### Requirement: 首页 IntersectionObserver 修复（前置 A）
系统 SHALL 修复 HomePage.vue 中 `useIntersectionObserver` 的误用，将 `reactive<Record>` + getter 模式改为每个模块独立 `ref<HTMLElement | null>` 模式，确保所有动态模块（含 V1.5 新增）正确显示。

#### Scenario: 修复后动态模块可见
- **WHEN** 用户访问首页且后端返回模块列表
- **THEN** 所有启用模块（HeroBanner + 动态模块）全部可见，滚动入场动画生效

### Requirement: extraConfig 数据流修复（前置 B，✅ 已完成）
系统 SHALL 统一处理后端返回的 `extraConfig` JSON 字符串，确保管理员界面和前台页面均能正确读取配置值。后端实体 `FrontendModuleConfig.extraConfig` 为 `String` 类型，Jackson 序列化为 JSON 字符串，前端必须通过 `JSON.parse` 转换为对象后再使用。

#### 数据流规范
```
后端 DB(JSON String) → Entity(String) → Jackson序列化 → Axios(JS String)
  → parseExtraConfig() → JS Object → 组件使用
```

#### 前端处理要求
- `utils/moduleConfig.ts` 提供 `parseExtraConfig(raw: any): Record<string, any> | null` 共享工具函数
- 函数需兼容处理三种输入：`null`/`undefined`（返回 `null`）、`string`（`JSON.parse`）、`object`（原样返回）
- `JSON.parse` 异常时返回 `null`，不抛错
- 所有从后端 API 获取模块列表的位置必须调用 `parseExtraConfig()` 处理后再合并默认值

#### Scenario: 管理员修改 max_items 后刷新看到最新值
- **WHEN** 管理员在 ModuleConfig 页面将文章模块 `max_items` 从 6 改为 10 并保存
- **THEN** 页面刷新后 `n-input-number` 显示 10（非 6 或空白）

#### Scenario: 前台页面根据配置显示正确数量
- **WHEN** 前台首页加载且 `show_blog.extraConfig.max_items = 10`
- **THEN** ArticleList 调用 `GET /api/front/articles?size=10`，展示 10 篇文章

#### Scenario: 保存失败时 UI 回滚
- **WHEN** 管理员修改 extraConfig 后因网络或服务端错误保存失败
- **THEN** 开关状态和 extraConfig 值自动回滚到保存前的状态，并显示错误提示

### Requirement: 音乐播放器前台组件
系统 SHALL 提供 MusicPlayer.vue 前台组件，调用 `GET /api/front/music/playlist` 获取歌曲列表，实现 CD 碟片旋转动画（播放时 8s/圈，暂停时停止并变暗）、项目名称/艺术家/封面展示、进度条拖拽、播放/暂停/上一首/下一首控制，以及 LRC 格式歌词解析与滚动高亮（点击歌词行跳转对应时间）。Pinia musicPlayer store 已预置，直接对接。

#### Scenario: 播放歌曲
- **WHEN** 用户点击播放按钮
- **THEN** CD 碟片开始旋转，歌曲开始播放，歌词滚动同步高亮当前行

#### Scenario: 暂停歌曲
- **WHEN** 用户点击暂停按钮
- **THEN** CD 碟片停止旋转并变暗，歌曲暂停

#### Scenario: 歌词点击跳转
- **WHEN** 用户点击某行歌词
- **THEN** 音频跳转到对应时间点继续播放

#### Scenario: 进度条拖拽
- **WHEN** 用户拖拽进度条滑块
- **THEN** 音频时间实时跟随，CD 状态、歌词位置同步更新

#### Scenario: 切歌
- **WHEN** 用户点击上一首/下一首
- **THEN** 切换到播放列表中上一首或下一首歌曲（循环）

### Requirement: 作品管理前端
系统 SHALL 提供 ProjectList.vue 组件和 ProjectManage.vue 管理页面。后台 CRUD 后端 API 已就绪（`/api/admin/projects`、`/api/front/projects`），前端需新建 `api/project.ts` 封装请求。

#### Scenario: 游客浏览作品
- **WHEN** 来访者访问首页且 `show_projects` 处于启用状态
- **THEN** ProjectList 展示已启用作品，每项含封面图/名称/描述/技术栈标签/项目链接

#### Scenario: 管理员管理作品
- **WHEN** 管理员进入 ProjectManage 页面
- **THEN** NDataTable 展示作品列表，支持创建/编辑（NModal 表单）/删除

### Requirement: 留言管理前端
系统 SHALL 提供 ContactForm（内联于 HomePage）和 MessageManage.vue 管理页面。后端 API 已就绪（`POST /api/front/contact`、`/api/admin/messages`），前端需新建 `api/contact.ts` 封装请求。

#### Scenario: 游客提交留言
- **WHEN** 访客填写姓名/邮箱/留言内容并提交
- **THEN** 表单通过 API 提交，成功后显示提示并清空表单

#### Scenario: 管理员审核留言
- **WHEN** 管理员在 MessageManage 中审核留言（通过/拒绝 + 可选回复）
- **THEN** 留言状态更新，页面列表实时刷新

### Requirement: V1.5 模块占位替换
系统 SHALL 将 HomePage.vue 中 `show_music_player`、`show_projects`、`show_contact` 三个模块从占位组件替换为真实组件，模块映射更新为：

```ts
show_music_player → MusicPlayer
show_projects → ProjectList (props: maxItems=extraConfig.max_items)
show_contact → ContactForm (内联渲染)
```

**extraConfig 取值说明**：`fetchData()` 已通过 `parseExtraConfig()` 将后端 JSON 字符串转为对象，`getModuleProps()` 中 `module.extraConfig?.max_items` 可正确读取。各模块默认值：`show_blog.max_items=6`、`show_projects.max_items=6`。

#### Scenario: 首页动态模块完整渲染
- **WHEN** 所有 V1.5 模块均已启用
- **THEN** 首页按 sortOrder 依次展示 HeroBanner → AboutMe → DateTimeWidget → MusicPlayer → ArticleList → ProjectList → ContactForm → Footer

#### Scenario: extraConfig 配置生效
- **WHEN** 管理员设置 `show_blog.max_items=10` 且 `show_projects.max_items=4`
- **THEN** 首页 ArticleList 展示 10 篇文章，ProjectList 展示 4 个作品