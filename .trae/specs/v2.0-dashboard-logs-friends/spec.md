# V2.0 歌曲管理后台 + 仪表盘 + 操作日志 + 友链模块 Spec

> 基于 [AGENTS.md](file:///d:/vibecoding_projects/personal-website%20-%20trae-cn%20+%20dsv4pro/AGENTS.md#L20-L22) 版本规划，依托 [PRD.md](file:///d:/vibecoding_projects/personal-website%20-%20trae-cn%20+%20dsv4pro/PRDs/PRD.md#L107-L111) V2.0 范围定义。

## Why

V1.5 已完成音乐播放器（前台展示）、作品管理（前后端）、留言管理（审核流）、文件上传。V2.0 需要交付：

1. **歌曲管理后台**：站长可在后台增删改查歌曲（音频上传、LRC 歌词编辑），`AdminMusicController` 后端 API 已就绪，前端 `MusicManage.vue` 当前为占位页面，需完整实现。
2. **仪表盘**：登录后首页展示核心数据统计（文章数、作品数、待审留言数、最后登录时间），后端 API 需新建，前端 `Dashboard.vue` 当前为占位页面。
3. **操作日志**：自动记录管理员关键操作（删除文章/作品/歌曲、模块开关等），后端 API 需新建 + 在现有 Controller 中埋点，前端需新建 `OperationLog.vue` 管理页面。
4. **友链模块**：前台展示友情链接列表，后台管理友链数据（增删改查），后端 API、Entity、Mapper 需新建，前端需新建 `FriendLinks.vue` 前台组件 + `FriendManage.vue` 管理页面。

## What Changes

### 数据库新增 (1 表)

- `friend` 表（DDL）：id, name, url, avatar, description, sort_order, enabled, created_at, updated_at

### 后端新增/修改 (8 文件)

| 文件 | 类型 | 说明 |
|------|------|------|
| `session/friend/Friend.java` | 新建 | 友链实体 |
| `mapper/FriendMapper.java` | 新建 | 友链 Mapper |
| `service/FriendService.java` + `impl/FriendServiceImpl.java` | 新建 | 友链 CRUD 服务 |
| `controller/admin/AdminFriendController.java` | 新建 | 友链后台 CRUD |
| `controller/front/FrontFriendController.java` | 新建 | 友链前台列表 |
| `controller/admin/AdminDashboardController.java` | 新建 | 仪表盘统计 |
| `controller/admin/AdminLogController.java` | 新建 | 操作日志查询 |
| 现有 Admin*Controller.java（6 个） | 修改 | 关键操作埋点写入 operation_log |

### 前端新增/修改 (10 文件)

| 文件 | 类型 | 说明 |
|------|------|------|
| `api/dashboard.ts` | 新建 | `getStats()` |
| `api/log.ts` | 新建 | `getLogs(page, size, operation?)` |
| `api/friend.ts` | 新建 | `getFriends()` + 后台 CRUD |
| `views/admin/MusicManage.vue` | 重写 | 从占位改为完整 CRUD（NDataTable + NModal 表单 + 文件上传） |
| `views/admin/Dashboard.vue` | 重写 | 从占位改为统计卡片（文章/作品/待审留言/最后登录） |
| `views/admin/OperationLog.vue` | 新建 | 操作日志列表 + type 筛选 + 分页 |
| `views/admin/FriendManage.vue` | 新建 | 友链管理 CRUD（NDataTable + NModal + NPopconfirm） |
| `components/front/FriendLinks.vue` | 新建 | 前台友链组件（卡片列表 + 链接跳转） |
| `views/front/HomePage.vue` | 修改 | FriendLinks 替换 `FRIENDS_PLACEHOLDER`，`moduleComponentMap` 新增 `show_friends` → `FriendLinks` |
| `router/index.ts` | 修改 | 新增 `/admin/logs`、`/admin/friends` 路由 |

## Impact

- **数据库**：新增 `friend` 表，更新 `PRDs/init.sql` 和 `PRDs/database.md`
- **后端 API**：新增 4 个 Controller（Dashboard、Log、AdminFriend、FrontFriend），修改 6 个现有 Controller（埋点）
- **前端 Views**：重写 2 个（Dashboard、MusicManage），新建 2 个（OperationLog、FriendManage）
- **前端 Components**：新建 1 个（FriendLinks）
- **前端 API 层**：新建 3 个（dashboard.ts、log.ts、friend.ts）
- **前端 HomePage**：新增 `show_friends` 动态模块映射

---

## ADDED Requirements

### Requirement: V2.0 数据库前置准备（Phase 0）
系统 SHALL 在 V2.0 开发前创建 `friend` 表，新增的 SQL DDL 同步写入 `PRDs/init.sql` 和 `PRDs/database.md`。

#### Scenario: 数据库准备就绪
- **WHEN** 执行更新后的 `init.sql`
- **THEN** `friend` 表创建成功，`operation_log` 表无需修改（V1.0 已预留）

---

### Requirement: 友链后端 API（Phase 1）
系统 SHALL 提供友链的完整后端 CRUD API。后台接口需 JWT 认证，前台接口无需认证。

#### 数据模型
```sql
CREATE TABLE `friend` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '友链名称',
  `url` varchar(255) NOT NULL COMMENT '链接地址',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序',
  `enabled` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='友链表';
```

#### API 接口清单

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/api/front/friends` | 获取已启用的友链列表 | 否 |
| GET | `/api/admin/friends` | 获取所有友链（含禁用） | 是 |
| POST | `/api/admin/friends` | 创建友链 | 是 |
| PUT | `/api/admin/friends/{id}` | 更新友链 | 是 |
| DELETE | `/api/admin/friends/{id}` | 删除友链 | 是 |

#### Scenario: 游客查看友链
- **WHEN** 游客访问前台，`show_friends` 模块启用
- **THEN** `GET /api/front/friends` 返回已启用的友链列表，按 sort_order 排序

#### Scenario: 管理员管理友链
- **WHEN** 管理员进入 FriendManage 页面
- **THEN** 页面加载所有友链（含禁用），支持增删改查

---

### Requirement: 仪表盘后端 API（Phase 1）
系统 SHALL 提供仪表盘统计数据 API，返回 articleCount / projectCount / pendingMessageCount / lastLoginTime。

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/api/admin/dashboard` | 仪表盘统计数据 | 是 |

**实现细节**：
- `articleCount`：`SELECT COUNT(*) FROM article WHERE status = 1`
- `projectCount`：`SELECT COUNT(*) FROM project WHERE enabled = 1`
- `pendingMessageCount`：`SELECT COUNT(*) FROM contact_message WHERE status = 0`
- `lastLoginTime`：从登录逻辑中获取（可维护一个静态变量记录最后登录时间）

#### Scenario: 管理员登录后查看仪表盘
- **WHEN** 管理员成功登录并导航到 Dashboard 页面
- **THEN** 显示文章数量、作品数量、待审留言数、最后登录时间

---

### Requirement: 操作日志后端（Phase 1）
系统 SHALL 提供操作日志查询 API，并在关键管理操作中自动记录日志。

#### API 接口清单

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/api/admin/logs` | 操作日志列表（分页 + 类型筛选） | 是 |

**埋点位置**（在现有 Controller 的删除/修改方法中添加）：

| Controller | 操作 | log detail |
|------------|------|------------|
| AdminArticleController.delete | DELETE_ARTICLE | `{"articleId": 1, "title": "xxx"}` |
| AdminProjectController.delete | DELETE_PROJECT | `{"projectId": 1}` |
| AdminMusicController.delete | DELETE_MUSIC | `{"musicId": 1}` |
| AdminModuleController.update | UPDATE_MODULE | `{"moduleKey": "show_blog", "enabled": true}` |
| AdminMessageController.delete | DELETE_MESSAGE | `{"messageId": 1}` |
| AdminFriendController.delete | DELETE_FRIEND | `{"friendId": 1}` |

**日志记录工具**：创建 `utils/LogUtils.java` 提供静态方法 `record(operation, detail, request)`，从 SecurityContextHolder 获取当前管理员 ID，从 request 获取 IP。

#### Scenario: 操作自动记录
- **WHEN** 管理员删除一篇文章
- **THEN** `operation_log` 表中新增一条记录：operation=DELETE_ARTICLE，detail 包含文章 ID 和标题

---

### Requirement: 歌曲管理后台前端（Phase 3）
系统 SHALL 实现 `MusicManage.vue`（当前为占位），对接已有的 `AdminMusicController` 后端 API。功能需包含 NDataTable 列表、NModal 增改表单（歌曲名/艺术家/封面URL/音频URL/LRC歌词/时长/排序/启用开关）、音频上传集成、NPopconfirm 删除、分页、三态覆盖。

#### Scenario: 管理员管理歌曲
- **WHEN** 管理员进入 MusicManage 页面
- **THEN** NDataTable 展示歌曲列表（含专辑封面缩略图/歌曲名/艺术家/时长），支持创建/编辑/删除

#### Scenario: 音频文件上传
- **WHEN** 管理员在编辑弹窗中点击"上传音频"按钮
- **THEN** 触发 `api/upload.ts` 的 `uploadFile(selectedAudio, 'music')` → 自动填充 audioUrl 字段

---

### Requirement: 仪表盘前端（Phase 3）
系统 SHALL 实现 `Dashboard.vue`（当前为占位），调用 `GET /api/admin/dashboard` 获取统计数据。页面需展示 4 张统计卡片（articleCount / projectCount / pendingMessageCount / lastLoginTime），每张卡片含图标、数值、标签文字，响应式网格布局（2 列桌面 / 1 列移动端），loading/error/empty 三态覆盖。

#### Scenario: 管理员查看仪表盘
- **WHEN** 管理员成功登录后自动跳转到 Dashboard
- **THEN** 页面显示文章数/作品数/待审留言数/最后登录时间，暗色模式适配

---

### Requirement: 操作日志前端（Phase 3）
系统 SHALL 新建 `OperationLog.vue`，调用 `GET /api/admin/logs` 获取日志列表。功能需包含 NDataTable 列表（列：ID, 操作类型 NTAG, 详情, IP, 时间）、NSelect operation type 筛选、分页 (size=20)、只读无增删改。

#### Scenario: 管理员查看操作日志
- **WHEN** 管理员导航到 OperationLog 页面
- **THEN** 列表展示所有操作日志，分页可用，可按操作类型筛选

---

### Requirement: 友链前台组件（Phase 4）
系统 SHALL 新建 `FriendLinks.vue` 前台组件，调用 `GET /api/front/friends` 获取已启用的友链列表。展示为网格卡片列表（头像 + 名称 + 描述 + 点击跳转），支持空状态（无友链时显示提示），暗色模式适配。

#### Scenario: 游客浏览友链
- **WHEN** 访问首页且 `show_friends` 模块启用
- **THEN** 显示已启用的友链卡片列表，点击跳转到对应链接

---

### Requirement: 友链管理前端（Phase 3）
系统 SHALL 新建 `FriendManage.vue`，实现友链的完整 CRUD。功能需包含 NDataTable 列表（列：头像/名称/URL/描述/enabled NSwitch/sortOrder/操作）、NModal 增改表单（所有字段完整）、NPopconfirm 删除确认、分页、三态覆盖。

#### Scenario: 管理员管理友链
- **WHEN** 管理员进入 FriendManage 页面
- **THEN** NDataTable 展示所有友链，支持创建/编辑/删除，enabled 开关可直接切换

---

### Requirement: HomePage 友链占位替换（Phase 4）
系统 SHALL 将 HomePage.vue 中 `show_friends` 模块的占位组件替换为 `FriendLinks`。

```ts
show_friends → FriendLinks
```

#### Scenario: 首页友链模块完整渲染
- **WHEN** `show_friends` 模块启用且后端有已启用的友链数据
- **THEN** FriendLinks 展示友链卡片列表

---

### Requirement: Router 路由扩展（Phase 3）
系统 SHALL 在 router/index.ts 中添加以下路由：

```ts
/admin/dashboard → Dashboard.vue（已存在路由，替换组件）
/admin/music     → MusicManage.vue（已存在路由，替换组件）
/admin/logs      → OperationLog.vue（新增）
/admin/friends   → FriendManage.vue（新增）
```

---

### Requirement: 构建与类型验证（Phase 5）
系统 SHALL 通过完整的类型检查和构建验证。

#### Scenario: 零错误构建
- **WHEN** 运行 `npx vue-tsc --noEmit`
- **THEN** 零 TypeScript 错误

#### Scenario: 生产构建成功
- **WHEN** 运行 `npm run build`
- **THEN** 构建成功，产物大小合理

---

## Implementation Plan（实施阶段）

| Phase | 内容 | 工期 |
|-------|------|------|
| **Phase 0: 数据库** | 创建 `friend` 表、更新 `init.sql` + `database.md` | 0.5 天 |
| **Phase 1: 后端 API** | 友链 CRUD + 仪表盘 + 操作日志查询 + 埋点 | 1 天 |
| **Phase 2: 前端 API 层** | 新建 `dashboard.ts`、`log.ts`、`friend.ts` | 0.5 天 |
| **Phase 3: 管理页面** | MusicManage（重写）+ Dashboard（重写）+ OperationLog（新建）+ FriendManage（新建）+ Router 扩展 | 2 天 |
| **Phase 4: 前台组件** | FriendLinks.vue + HomePage 占位替换 | 0.5 天 |
| **Phase 5: 构建验证** | `vue-tsc --noEmit` + `vite build` + 文档更新 | 0.5 天 |
| **总计** | — | **5 天** |

---

## Design Decisions

### DD-1: 操作日志埋点策略
**决策**：在现有 Controller 方法中添加日志写入代码（注入 `OperationLogMapper` + `LogUtils`），不通过 AOP 切面（简化实现，减少 Spring 配置复杂度）。

### DD-2: 仪表盘数据来源
**决策**：`AdminDashboardController` 通过注入各 Mapper 直接查询 COUNT，不使用缓存（数据量小，查询开销可接受）。

### DD-3: 友链排序
**决策**：Admin 接口返回全部（含禁用），Front 接口仅返回 `enabled=1` 并按 `sort_order ASC` 排序。

### DD-4: 歌曲管理（MusicManage）
**决策**：`AdminMusicController` 后端 API 已在 V1.5 就绪，V2.0 仅需重新实现前端 `MusicManage.vue`（当前为占位）。UI 设计需与 `ProjectManage.vue` 保持一致（NDataTable + NModal + NPopconfirm + 文件上传）。

### DD-5: 前端代码复用
**决策**：所有管理页面必须复用已有的三态覆盖模式（LoadingSpinner + ErrorMessage + EmptyState），暗色模式适配所有新建页面，上传功能复用已有的 `api/upload.ts`。