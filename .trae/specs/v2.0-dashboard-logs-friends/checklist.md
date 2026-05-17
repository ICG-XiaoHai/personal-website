# V2.0 Tasks — 歌曲管理后台 + 仪表盘 + 操作日志 + 友链模块

> 基于 [spec.md](file:///d:/vibecoding_projects/personal-website%20-%20trae-cn%20+%20dsv4pro/.trae/specs/v2.0-dashboard-logs-friends/spec.md) 实施计划，分 6 个 Phase。

---

## Phase 0: 数据库准备

- [x] **Task 0.1**: 创建 `friend` 表 DDL 并执行
  - 表字段：id, name, url, avatar, description, sort_order, enabled, created_at, updated_at
  - 字符集 utf8mb4 / 排序规则 utf8mb4_unicode_ci
  - 更新 `PRDs/init.sql` → 在 `operation_log` 表后添加 `friend` 建表语句
  - 更新 `PRDs/database.md` → 新增 Section 10（友链表 DDL + 说明）
  - 更新 `PRDs/database.md` 顶部核心表列表：增加 `friend`
  - 在 dev MySQL 中执行建表

---

## Phase 1: 后端 API 层

### 1.1 友链后端

- [x] **Task 1.1.1**: 新建 `entity/Friend.java`
  - 字段：id (Integer), name (String), url (String), avatar (String), description (String), sortOrder (Integer), enabled (Integer), createdAt (LocalDateTime), updatedAt (LocalDateTime)
  - 注解：`@TableName("friend")`, `@TableId(type = IdType.AUTO)`, 蛇形下划线自动映射

- [x] **Task 1.1.2**: 新建 `mapper/FriendMapper.java`
  - 继承 `BaseMapper<Friend>`
  - 无需自定义 SQL（MyBatis-Plus 内置 CRUD 足够）

- [x] **Task 1.1.3**: 新建 `service/FriendService.java` + `service/impl/FriendServiceImpl.java`
  - 方法：无特殊逻辑，直接委托 Mapper

- [x] **Task 1.1.4**: 新建 `controller/admin/AdminFriendController.java`
  - `GET /api/admin/friends` — 查询所有友链（`list()`），按 sortOrder ASC
  - `POST /api/admin/friends` — 创建友链
  - `PUT /api/admin/friends/{id}` — 更新友链（`updateById`）
  - `DELETE /api/admin/friends/{id}` — 删除友链（`removeById`）
  - 所有方法需 `Result<T>` 封装，JWT 认证

- [x] **Task 1.1.5**: 新建 `controller/front/FrontFriendController.java`
  - `GET /api/front/friends` — 查询 `enabled = 1` 的友链，按 sortOrder ASC
  - 无需认证

### 1.2 仪表盘后端

- [x] **Task 1.2.1**: 新建 `dto/DashboardDTO.java`
  - 字段：articleCount (Long), projectCount (Long), pendingMessageCount (Long), lastLoginTime (LocalDateTime)

- [x] **Task 1.2.2**: 新建 `controller/admin/AdminDashboardController.java`
  - `GET /api/admin/dashboard`
  - 注入 `ArticleMapper` → `SELECT COUNT(*) FROM article WHERE status = 1`
  - 注入 `ProjectMapper` → `SELECT COUNT(*) FROM project WHERE enabled = 1`
  - 注入 `ContactMessageMapper` → `SELECT COUNT(*) FROM contact_message WHERE status = 0`
  - `lastLoginTime` 从 `AdminAuthController` 共享静态变量获取（或从 admin_user 表取 max last_login_time）
  - JWT 认证

### 1.3 操作日志后端

- [x] **Task 1.3.1**: 新建 `utils/LogUtils.java`
  - 静态方法：`public static void record(String operation, String detail, HttpServletRequest request)`
  - 从 SecurityContextHolder 获取当前用户名 → 查 admin_user id
  - 从 request 获取 client IP
  - 注入 `OperationLogMapper` 写入 operation_log 表
  - 使用 `@Component` + ApplicationContext 或静态持有 Mapper 实例

- [x] **Task 1.3.2**: 新建 `controller/admin/AdminLogController.java`
  - `GET /api/admin/logs?page=1&size=20&operation={type}`
  - MyBatis-Plus 分页查询：`LambdaQueryWrapper<OperationLog>` → orderByDesc
  - response 为 `PageData<OperationLog>`（分页格式）
  - JWT 认证

- [x] **Task 1.3.3**: 在现有 Controller 中埋点（6 处）
  - `AdminArticleController.delete` → `LogUtils.record("DELETE_ARTICLE", json, request)`
  - `AdminProjectController.delete` → `LogUtils.record("DELETE_PROJECT", json, request)`
  - `AdminMusicController.delete` → `LogUtils.record("DELETE_MUSIC", json, request)`
  - `AdminModuleController.update` → `LogUtils.record("UPDATE_MODULE", json, request)`
  - `AdminMessageController.delete` → `LogUtils.record("DELETE_MESSAGE", json, request)`
  - `AdminFriendController.delete` → `LogUtils.record("DELETE_FRIEND", json, request)`
  - 每个方法注入 `HttpServletRequest` 参数以获取 IP

### 1.4 后端构建验证

- [x] **Task 1.4**: 后端构建验证
  - `mvn clean package -DskipTests`
  - 确认新增 Controller 注册成功（启动日志可见 Mapped URL）

---

## Phase 2: 前端 API 层

- [x] **Task 2.1**: 新建 `api/dashboard.ts`
  - `getStats(): Promise<DashboardData>` → `GET /api/admin/dashboard`
  - TypeScript 类型：`{ articleCount: number; projectCount: number; pendingMessageCount: number; lastLoginTime: string }`

- [x] **Task 2.2**: 新建 `api/log.ts`
  - `getLogs(page: number, size: number, operation?: string): Promise<PageData<OperationLog>>` → `GET /api/admin/logs`
  - TypeScript 类型：`{ id: number; adminUserId: number; operation: string; detail: string; ipAddress: string; createdAt: string }`

- [x] **Task 2.3**: 新建 `api/friend.ts`
  - `getFriends(): Promise<Friend[]>` → `GET /api/front/friends`
  - `getAdminFriends(page: number, size: number): Promise<PageData<Friend>>` → `GET /api/admin/friends`
  - `createFriend(data): Promise<Friend>` → `POST /api/admin/friends`
  - `updateFriend(id: number, data): Promise<Friend>` → `PUT /api/admin/friends/{id}`
  - `deleteFriend(id: number): Promise<void>` → `DELETE /api/admin/friends/{id}`
  - TypeScript 类型：`{ id: number; name: string; url: string; avatar: string | null; description: string | null; sortOrder: number; enabled: number; createdAt: string; updatedAt: string }`

- [x] **Task 2.4**: 更新 `api/index.ts`（导出新增 API 模块）

---

## Phase 3: 管理页面（4 个）

### 3.1 Dashboard 重写 ✅

- [x] **Task 3.1**: 重写 `views/admin/Dashboard.vue`（当前为占位）
  - 页面标题："仪表盘"（使用已有 PageHeader 组件或 NPageHeader）
  - 4 张统计卡片 grid 布局（`grid-cols-1 md:grid-cols-2 lg:grid-cols-4`）
  - 每张卡片含：Heroicons 图标（文章/作品/留言/登录）+ 数值文字 + 标签文字 + 天蓝色顶部装饰条
  - 卡片样式：`bg-white dark:bg-slate-800 rounded-xl p-6 shadow-sm hover:shadow-md transition-shadow`
  - 调用 `api/dashboard.ts` 的 `getStats()` 获取数据
  - 显示 friendly 时间格式（"最后登录：2026-05-16 20:30"）
  - 三态覆盖：LoadingSpinner / ErrorMessage / 空（仪表盘必有数据，不设 empty）
  - 暗色模式适配
  - 兼容 AdminLayout 布局（标题 + 内容）

### 3.2 MusicManage 重写 ✅

- [x] **Task 3.2**: 重写 `views/admin/MusicManage.vue`（当前为占位）
  - 页面标题："歌曲管理"
  - NDataTable 列：id, coverUrl（缩略图 48x48）, title, artist, lrcContent（截断 30 字 + NPopover 全文），duration（秒转 mm:ss 格式）, sortOrder, enabled (NSwitch 开关), 操作（编辑/删除）
  - NModal 创建/编辑表单：NInput（title 必填, artist, coverUrl, audioUrl 必填）、NInput type=textarea（lrcContent, autosize minRows:4 maxRows:12）、NInputNumber（sortOrder, duration 秒）、NSwitch（enabled）
  - 音频上传集成：NButton "上传音频" → 隐藏 `<input type="file" accept="audio/mp3">` → `uploadFile(file, 'music')` → 自动填充 audioUrl
  - 封面上传集成：NButton "上传封面" → 隐藏 `<input type="file" accept="image/*">` → `uploadFile(file, 'image')` → 自动填充 coverUrl
  - NPopconfirm 删除确认
  - 分页：后端 `GET /api/admin/music/songs?page=1&size=10`
  - 三态覆盖
  - 暗色模式适配

### 3.3 OperationLog 新建 ✅

- [x] **Task 3.3**: 新建 `views/admin/OperationLog.vue`
  - 页面标题："操作日志"
  - NDataTable 列：id（80px）, operation（NTag，不同颜色区分类型）, adminUserId, detail（JSON 字符串化展示）, ipAddress, createdAt
  - NTag 颜色映射：
    - DELETE_ARTICLE → error
    - DELETE_PROJECT → error
    - DELETE_MUSIC → error
    - UPDATE_MODULE → warning
    - DELETE_MESSAGE → error
    - DELETE_FRIEND → error
    - 其他 → default
  - NSelect 操作类型筛选（所有类型 / DELETE_ARTICLE / ...），动态拼接 URL query
  - 分页（size=20）
  - 只读页面，无增删改操作
  - 三态覆盖
  - 暗色模式适配

### 3.4 FriendManage 新建 ✅

- [x] **Task 3.4**: 新建 `views/admin/FriendManage.vue`
  - 页面标题："友链管理"
  - NDataTable 列：avatar（缩略图 36x36）, name, url（NTag 可点击外链）, description（截断 40 字），sortOrder（NInputNumber 内联编辑），enabled（NSwitch 内联切换），操作（编辑/删除）
  - NModal 创建/编辑表单：NInput name（必填）, NInput url（必填 + URL 格式校验）, NInput avatar（可选）, NInput description type=textarea（可选，maxlength 500）, NInputNumber sortOrder, NSwitch enabled
  - NPopconfirm 删除确认
  - 分页
  - 三态覆盖
  - 暗色模式适配

---

## Phase 4: 前台组件 + HomePage 集成

- [x] **Task 4.1**: 新建 `components/front/FriendLinks.vue`
  - 调用 `api/friend.ts` 的 `getFriends()` → 列表数据
  - UI：`grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4` 卡片布局
  - 每张卡片：`<a target="_blank" rel="noopener noreferrer">` 包裹
  - 卡片内含：圆形头像（64x64 fallback 默认图）、友链名称（font-semibold）、描述（text-sm 2 行截断）
  - 悬停动效：`hover:shadow-lg hover:-translate-y-1 transition-all duration-150`（对齐项目视觉规范）
  - 空状态：无友链时显示"暂无友链"提示
  - 暗色模式：`bg-white dark:bg-slate-800` 等适配
  - 三态覆盖：LoadingSpinner / ErrorMessage / EmptyState（EmptyState 展示"暂无友链数据"）

- [x] **Task 4.2**: HomePage.vue 友链占位替换
  - 在 `<script setup>` 中 `import FriendLinks from '@/components/front/FriendLinks.vue'`
  - 将 `FRIENDS_PLACEHOLDER` 替换为 `markRaw(FriendLinks)`
  - 更新 `moduleComponentMap`：`show_friends → FriendLinks`
  - 无需额外 props（FriendLinks 内部自行请求 `GET /api/front/friends`）

---

## Phase 5: Router 扩展

- [x] **Task 5.1**: router/index.ts 添加新路由
  - `/admin/logs` → `() => import('@/views/admin/OperationLog.vue')`，meta: { requiresAuth: true }
  - `/admin/friends` → `() => import('@/views/admin/FriendManage.vue')`，meta: { requiresAuth: true }
  - `/admin/dashboard` → 已存在，确认组件指向重写后的 Dashboard.vue
  - `/admin/music` → 已存在，确认组件指向重写后的 MusicManage.vue
  - AdminLayout 侧边栏菜单新增 2 项：NMenuItem "操作日志"（router-link /admin/logs）, NMenuItem "友链管理"（router-link /admin/friends）

---

## Phase 6: 构建验证与文档更新

- [x] **Task 6.1**: 前端构建验证
  - `npx vue-tsc --noEmit` 零错误
  - `npm run build` 成功

- [x] **Task 6.2**: 后端构建验证
  - `mvn clean package -DskipTests` 成功

- [x] **Task 6.3**: 文档更新
  - `PRDs/API.md`：标注 4.7 友链 / 5.2 仪表盘 / 5.11 操作日志 状态从 "V2.0 预留" → "✅ 已实现"
  - `PRDs/database.md`：标注 `friend` 表状态为 ✅ 已创建
  - `AGENTS.md`：V2.0 开发顺序更新（标记步骤 11-14 为 [x]）
  - `AGENTS.md`：更新 `已知陷阱` 表（如有新增）

- [ ] **Task 6.4**: 全功能回归测试
  - 确认 V1.0/V1.5 全部功能正常工作
  - 确认新增路由 `/admin/logs`、`/admin/friends` 可访问
  - 确认 AdminLayout 侧边栏菜单项完整
  - 确认 Dashboard 统计数据正确
```

# V2.0 Checklist — 歌曲管理后台 + 仪表盘 + 操作日志 + 友链模块

> 验收清单，按 Phase 排列。完成一项勾一项。

---

## Phase 0: 数据库

- [x] `friend` 表 DDL：字段完整（name, url, avatar, description, sort_order, enabled），字符集 utf8mb4 ✅
- [x] `friend` 表在执行环境 MySQL 中成功创建 ✅
- [x] `PRDs/init.sql`：新增 `friend` 建表语句 ✅
- [x] `PRDs/database.md`：新增 Section 10 `friend` 表 DDL + 顶部表列表更新 ✅

---

## Phase 1: 后端 API

### 友链后端

- [x] `Friend.java`：Entity 字段完整，`@TableName("friend")` 注解正确 ✅
- [x] `FriendMapper.java`：继承 `BaseMapper<Friend>` ✅
- [x] `FriendService.java` + `FriendServiceImpl.java`：接口 + 实现 ✅
- [x] `AdminFriendController`：GET/POST/PUT/DELETE 全部 4 个端点，JWT 认证 ✅
- [x] `AdminFriendController`：GET 返回排序列表，POST/PUT 接收 JSON body ✅
- [x] `FrontFriendController`：GET 仅返回 `enabled=1` 的记录，无需认证 ✅

### 仪表盘后端

- [x] `DashboardDTO.java`：articleCount / projectCount / pendingMessageCount / lastLoginTime ✅
- [x] `AdminDashboardController`：GET `/api/admin/dashboard`，4 个统计值正确 ✅

### 操作日志后端

- [x] `LogUtils.java`：静态 record() 方法，获取 adminUserId + IP + 写入 operation_log ✅
- [x] `AdminLogController`：GET `/api/admin/logs`，分页 + operation 筛选 ✅
- [x] 埋点：`AdminArticleController.delete` → `LogUtils.record("DELETE_ARTICLE", ...)` ✅
- [x] 埋点：`AdminProjectController.delete` → `LogUtils.record("DELETE_PROJECT", ...)` ✅
- [x] 埋点：`AdminMusicController.delete` → `LogUtils.record("DELETE_MUSIC", ...)` ✅
- [x] 埋点：`AdminModuleController.update` → `LogUtils.record("UPDATE_MODULE", ...)` ✅
- [x] 埋点：`AdminMessageController.delete` → `LogUtils.record("DELETE_MESSAGE", ...)` ✅
- [x] 埋点：`AdminFriendController.delete` → `LogUtils.record("DELETE_FRIEND", ...)` ✅

### 后端构建验证

- [x] `mvn clean package -DskipTests` 成功 ✅

---

## Phase 2: 前端 API 层

- [x] `api/dashboard.ts`：`getStats()` 封装 `GET /api/admin/dashboard` ✅
- [x] `api/dashboard.ts`：TypeScript 类型定义完整（DashboardData）✅
- [x] `api/log.ts`：`getLogs(page, size, operation?)` 封装 `GET /api/admin/logs` ✅
- [x] `api/log.ts`：TypeScript 类型定义 + 导出 OperationLog 接口 ✅
- [x] `api/friend.ts`：`getFriends()` / `getAdminFriends()` / `createFriend()` / `updateFriend()` / `deleteFriend()` 全部封装 ✅
- [x] `api/friend.ts`：TypeScript Friend 接口定义完整 ✅
- [x] `api/index.ts`：导出新增 API 模块（dashboard / log / friend）+ 补全 V1.5 缺失（project / music / contact）✅

---

## Phase 3: 管理页面（4 个）

### Dashboard.vue

- [x] 4 张统计卡片（articleCount / projectCount / pendingMessageCount / lastLoginTime）✅
- [x] 卡片含 Heroicons 图标 + 数值 + 标签文字 ✅
- [x] 响应式：grid-cols-1 / md:grid-cols-2 / lg:grid-cols-4 ✅
- [x] 调用 `api/dashboard.ts` 的 `getStats()` ✅
- [x] 最后登录时间显示友好格式 ✅
- [x] 三态覆盖：LoadingSpinner / ErrorMessage ✅
- [x] 暗色模式适配 ✅

### MusicManage.vue

- [x] NDataTable 列表：id, cover 缩略图, title, artist, duration（mm:ss）, sortOrder, enabled NSwitch, 操作 ✅
- [x] LRC 歌词列：截断 30 字 + NPopover 全文展示 ✅
- [x] NModal 创建/编辑表单：所有字段完整（title 必填 / artist / coverUrl / audioUrl 必填 / lrcContent / duration / sortOrder / enabled）✅
- [x] 音频上传集成：隐藏 `<input type="file">` + `uploadFile(file, 'music')` + 自动填充 audioUrl ✅
- [x] 封面上传集成：`uploadFile(file, 'image')` + 自动填充 coverUrl ✅
- [x] NPopconfirm 删除确认 ✅
- [x] 分页功能（`GET /api/admin/music/songs?page&size`）✅
- [x] 三态覆盖 ✅
- [x] 暗色模式适配 ✅

### OperationLog.vue

- [x] NDataTable 列表：id, operation (NTag), adminUserId, detail (JSON 预览), ipAddress, createdAt ✅
- [x] NTag 操作类型颜色映射（DELETE_*=error, UPDATE_MODULE=warning）✅
- [x] NSelect 操作类型筛选（动态 URL query）✅
- [x] 分页（size=20）✅
- [x] 只读，无增删改操作 ✅
- [x] 三态覆盖 ✅
- [x] 暗色模式适配 ✅

### FriendManage.vue

- [x] NDataTable 列表：avatar 缩略图, name, url (NTag 可点击), description (截断), sortOrder (NInputNumber), enabled (NSwitch), 操作 ✅
- [x] NModal 创建/编辑表单：name (必填), url (必填+URL校验), avatar (可选), description (textarea maxlength500), sortOrder (NInputNumber), enabled (NSwitch) ✅
- [x] NPopconfirm 删除确认 ✅
- [x] 分页功能 ✅
- [x] 三态覆盖 ✅
- [x] 暗色模式适配 ✅

---

## Phase 4: 前台组件 + HomePage 集成

- [x] `FriendLinks.vue`：`grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3` ✅
- [x] `FriendLinks.vue`：卡片（头像 + 名称 + 描述 + `<a>` 外链跳转）✅
- [x] `FriendLinks.vue`：空状态提示（无友链时）✅
- [x] `FriendLinks.vue`：悬停动效 + 暗色模式 ✅
- [x] `FriendLinks.vue`：三态覆盖（LoadingSpinner / ErrorMessage / EmptyState）✅
- [x] `HomePage.vue`：import FriendLinks + `moduleComponentMap` 新增 `show_friends` ✅
- [x] `HomePage.vue`：`FRIENDS_PLACEHOLDER` 替换为 `markRaw(FriendLinks)` ✅

---

## Phase 5: Router 扩展

- [x] `/admin/logs` 路由添加（`() => import('@/views/admin/OperationLog.vue')`）✅
- [x] `/admin/friends` 路由添加（`() => import('@/views/admin/FriendManage.vue')`）✅
- [x] `/admin/dashboard` 确认路由存在 ✅
- [x] `/admin/music` 确认路由存在 ✅
- [x] AdminLayout 侧边栏：新增"操作日志"、"友链管理" NMenuItem ✅
- [x] AdminLayout 侧边栏：全部菜单项可路由（10 个菜单项）✅

---

## Phase 6: 构建验证 + 文档更新

- [x] 前端 `npx vue-tsc --noEmit` 零错误 ✅
- [x] 前端 `npm run build` 成功 ✅
- [x] 后端 `mvn clean package -DskipTests` 成功（BUILD SUCCESS，JAR 已生成）✅
- [x] `PRDs/API.md`：友链/仪表盘/日志标注 "✅ 已实现" + TypeScript 类型定义 + 版本号 V1.2 ✅
- [x] `PRDs/API.md`：Section 4.5 新增 `GET /api/front/contact/messages` 已审核留言列表接口文档 ✅
- [x] `PRDs/PRD.md`：V2.0 功能标记更新 + 版本号 V2.2 ✅
- [x] `PRDs/database.md`：friend 表标注 ✅ 已创建 ✅
- [x] `AGENTS.md`：V2.0 开发顺序 11-17 标记 [x] + 数据库表新增 friend + API 路由补全 + 目录结构补全 ✅
- [x] `AGENTS.md`：已知陷阱表新增 3 条（JWT 公开路径 / n-button active / 音量 prop 传递）✅
- [ ] 全功能回归：V1.0/V1.5 不受影响（待运行时验证）⏳

---

## Phase 7: 留言展示功能补充（已审核留言前台展示）

> 用户反馈：后台审核通过的留言在前台首页不可见。排查确认为缺失功能（非 Bug），已实现完整数据流。

- [x] 后端 `ContactMessageService.getApprovedList()` 接口 + 实现（`status=1`，按 `createdAt` DESC 排序）✅
- [x] 后端 `FrontContactController.GET /api/front/contact/messages` 端点（分页参数 page/size）✅
- [x] 前端 `api/contact.ts` `getPublicMessages(page, size)` API 函数 ✅
- [x] 前端 `ContactForm.vue` 重写：提交表单 + "最新留言"展示区（消息卡片、站长回复、相对时间、分页加载）✅
- [x] 前端 `ContactForm.vue` 三态覆盖：LoadingSpinner / ErrorMessage+重试 / EmptyState ✅
- [x] 前端 `vue-tsc --noEmit` 零错误 ✅
- [x] 前端 `npm run build` 成功 ✅

---

## 回归测试（MUST PASS）

- [ ] V1.0：登录、文章管理、模块配置、站点设置 —— 正常 ✅
- [ ] V1.0：前台首页 HeroBanner + AboutMe + ArticleList + DateTimeWidget + Footer —— 正常 ✅
- [ ] V1.5：MusicPlayer（播放/暂停/切歌/歌词滚动）—— 正常 ✅
- [ ] V1.5：ProjectList（前台） + ProjectManage（后台）—— 正常 ✅
- [ ] V1.5：ContactForm（前台留言） + MessageManage（后台审核）—— 正常 ✅
- [ ] V1.5：ArticleEdit + ProjectManage 文件上传 —— 正常 ✅
- [ ] V1.5：IntersectionObserver 滚动入场动画 —— 正常（模块渐入）✅
- [ ] V1.5：Router scrollBehavior（刷新回顶部 / 前进后退 svaedPosition）—— 正常 ✅
- [ ] V1.5：Naive UI Provider（useMessage / useDialog）—— 正常 ✅

---

## 验收条件

| 条件 | 标准 |
|------|------|
| TypeScript 类型安全 | `vue-tsc --noEmit` 零错误 |
| 生产构建 | `npm run build` + `mvn package` 均成功 |
| 三态覆盖 | Dashboard / MusicManage / OperationLog / FriendManage / FriendLinks 全部实现 loading / error / empty |
| 暗色模式 | 全部 5 个新增/重写组件 `dark:` 适配 |
| 响应式 | Desktop / Tablet / Mobile 三断点 |
| 文档同步 | PRDs/ + AGENTS.md 更新到位 |
| 无回归问题 | V1.0/V1.5 功能正常 |