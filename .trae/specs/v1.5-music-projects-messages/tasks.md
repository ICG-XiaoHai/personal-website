# Tasks: V1.5 音乐播放器 + 作品管理 + 留言管理 + 文件上传

## Phase 0: 前置修复

- [x] **Task 0.1**: HomePage.vue IntersectionObserver 修复（阻塞性缺陷）✅ **已完成**
  - 将 `reactive<Record<string, HTMLElement | null>>({})` + getter 函数模式改为独立 `ref<HTMLElement | null>` 对象
  - 采用 `moduleRefs: Record<string, ReturnType<typeof ref<HTMLElement | null>>>` 结构统一管理
  - 模板中 `:ref` 使用 `setModuleRef(key, el)` 函数安全绑定
  - `moduleComponentMap` 使用稳定的 `new Map()` 实例（非 `computed`）
  - 修复后验证：所有动态模块正确显示，滚动入场动画生效

- [x] **Task 0.2**: extraConfig JSON 字符串解析修复 ✅ **已完成**
  - 根因：后端 `FrontendModuleConfig.extraConfig` 为 `String` 类型，Jackson 序列化为 JSON 字符串，前端误当作 JS Object 使用
  - `Object.keys(string)` 返回字符索引数组、`{ ...string }` 产生垃圾对象 → `mod.extraConfig.max_items` 恒为 `undefined`
  - 新建 `utils/moduleConfig.ts`：提供 `parseExtraConfig(raw)` 共享工具函数（兼容 string/object/null 三种输入）
  - 修复 `views/admin/ModuleConfig.vue` — `fetchModules()`：导入 `parseExtraConfig`，先解析 JSON 字符串再合并默认值
  - 修复 `views/admin/ModuleConfig.vue` — `autoSave()`：保存 `previousExtraConfig` 快照，失败时回滚
  - 修复 `views/front/HomePage.vue` — `fetchData()`：对每个模块调用 `parseExtraConfig()`，前台 `getModuleProps()` 可正确读取 `max_items` 等配置

## Phase 1: 后端基础设施

- [x] **Task 1.1**: 文件上传后端实现 ✅ **已完成**
  - AdminFileController + FileServiceImpl 已就绪
  - 格式校验（jpg/png/webp ≤5MB, mp3 ≤10MB）、日期分目录、UUID 命名
  - Spring multipart 配置：`max-file-size: 10MB`
  - 静态资源映射：`/uploads/**` → `file:./uploads/`

- [x] **Task 1.2**: 音乐播放列表后端 API ✅ **已完成**
  - FrontMusicController `GET /api/front/music/playlist` 已就绪
  - MusicSongService.getPublicPlaylist() 返回 enabled=1 按 sortOrder 排序

- [x] **Task 1.3**: 作品后端 CRUD ✅ **已完成**
  - AdminProjectController 完整 CRUD 已就绪
  - FrontProjectController `GET /api/front/projects?size=N` 已就绪

- [x] **Task 1.4**: 留言后端 API ✅ **已完成**
  - FrontContactController `POST /api/front/contact` 已就绪
  - AdminMessageController GET/PUT review/DELETE 已就绪

## Phase 2: 前端 API 层

- [x] **Task 2.0**: 新建缺失的 API 封装文件 ✅ **已完成**
  - 新建 `api/music.ts`：`getPlaylist()` → `GET /api/front/music/playlist`
  - 新建 `api/project.ts`：`getProjects(size)` → `GET /api/front/projects`、后台 CRUD 方法
  - 新建 `api/contact.ts`：`submitContact(name, email, content)` → `POST /api/front/contact`、后台管理方法
  - `api/upload.ts` 已存在，无需新建

## Phase 3: 音乐播放器前端

- [x] **Task 3.1**: 验证 LRC 歌词解析器（已预置）✅ **已完成**
  - `utils/lrcParser.ts` 已存在，含 `parseLrc()` 和 `findCurrentLrcIndex()`
  - 验证解析正确性：[mm:ss.xx] 格式，空歌词返回空数组不抛错

- [x] **Task 3.2**: MusicPlayer.vue 核心组件 ✅ **已完成**
  - 新建 `components/front/MusicPlayer.vue`
  - 从 `getPlaylist()`（api/music.ts）获取歌曲列表
  - CD 碟片旋转：CSS `spin 8s linear infinite`，播放时添加类，暂停时移除并降低亮度
  - 专辑封面（圆形，带反光效果阴影），默认 SVG 占位图
  - HTML5 `<audio>` 元素，ref 控制 play/pause/currentTime
  - 进度条：`<input type="range">` 绑定 currentTime/duration，拖拽时实时跳转
  - 歌词区域：解析 LRC → 根据 currentTime 找当前行 → 高亮 → `container.scrollTo({ top, behavior: 'smooth' })`（⚠️ 非 `scrollIntoView`）
  - 歌词点击行跳转：`@click` 设置 audio.currentTime
  - 播放/暂停/上一首/下一首按钮（Heroicons SVG 图标）
  - 播放列表折叠面板（显示歌曲名/艺术家，点击切换）
  - 响应式：桌面端展开完整播放器（max-w-2xl），移动端折叠为底部迷你栏
  - 暗色模式适配
  - `onUnmounted` 清理 audio 资源和事件监听
  - 对接 `stores/modules/musicPlayer.ts`（已预置，含 play/pause/next/prev/seek/volume）

- [x] **Task 3.3**: 对接 Pinia musicPlayer Store（已预置）✅ **已完成**
  - `stores/modules/musicPlayer.ts` 已存在，功能完整
  - MusicPlayer.vue 直接使用：`const store = useMusicPlayerStore()`
  - 同步状态：`store.setPlaylist()`、`store.play()`、`store.pause()`、`store.seek()`、`store.setDuration()`
  - 音频 `<audio>` 的 `@timeupdate` 更新 `store.seek(currentTime)`
  - 音频 `<audio>` 的 `@loadedmetadata` 更新 `store.setDuration(duration)`
  - `<audio>` 的 src 绑定 `store.currentSong?.audioUrl`

## Phase 4: 作品管理

- [x] **Task 4.1**: ProjectList.vue 前台组件 ✅ **已完成**
  - 新建 `components/front/ProjectList.vue`
  - 接收 `maxItems` prop（对应 extraConfig.max_items）
  - 调用 `getProjects(maxItems)`（api/project.ts）
  - 响应式网格：`grid-cols-1 md:grid-cols-2 lg:grid-cols-3`
  - 卡片内容：封面图（带 fallback）/ 项目名称 / 描述 / 技术栈标签（逗号分割为标签列表）/ 演示链接 + 源码链接按钮
  - 卡片悬停动效（上浮 + 阴影加深），与 ArticleList 风格一致
  - 暗色模式适配
  - 三种状态覆盖（loading/error/empty）

- [x] **Task 4.2**: ProjectManage.vue 后台管理页面 ✅ **已完成**
  - 重写 `views/admin/ProjectManage.vue`（当前为占位符）
  - NDataTable 展示作品列表：name, coverImage(缩略图), sortWeight, enabled(NSwitch), 操作列
  - NModal 弹窗编辑表单：NInput(name), NInput(coverImage, 配合上传按钮), NInput(description textarea), NInput(techStack), NInput(projectUrl), NInput(sourceUrl), NInputNumber(sortWeight), NSwitch(enabled)
  - 创建/编辑/删除操作，成功/失败 NNotification
  - 三种状态覆盖（loading/error/empty）

## Phase 5: 留言管理

- [x] **Task 5.1**: ContactForm 前台组件（内联于 HomePage）✅ **已完成**
  - HomePage.vue 中 `show_contact` → ContactForm 内联（NInput name + NInput email + NInput content textarea + NButton submit）
  - 调用 `submitContact()`（api/contact.ts）
  - 提交前校验（name/email/content 非空，email 格式，content ≤ 2000）
  - 提交后成功提示（NNotification），清空表单
  - 暗色模式适配

- [x] **Task 5.2**: MessageManage.vue 后台管理页面 ✅ **已完成**
  - 重写 `views/admin/MessageManage.vue`（当前为占位符）
  - NDataTable 留言列表：name, email, content(截断), status(NTag 颜色区分：待审核/已通过/已拒绝), createdAt, 操作列
  - 操作列：审核通过/拒绝 + 回复（NModal），删除
  - 分页 + status 筛选（NSelect：全部/待审核/已通过/已拒绝）
  - 三种状态覆盖（loading/error/empty）

## Phase 6: 集成与验证

- [x] **Task 6.1**: HomePage.vue 占位替换 ✅ **已完成**
  - 占位组件 `PROJECTS_PLACEHOLDER` → `ProjectList`（传 maxItems=extraConfig.max_items，`parseExtraConfig` 已预置于 `fetchData()` 中）
  - 占位组件 `MUSIC_PLAYER_PLACEHOLDER` → `MusicPlayer`
  - 占位组件 `CONTACT_PLACEHOLDER` → 内联 ContactForm
  - 更新 `moduleComponentMap` 映射
  - `getModuleProps()` switch case 已有 show_blog / show_projects 分支（含 maxItems 传递），无需额外修改

- [x] **Task 6.2**: 文件上传前端集成 ✅ **已完成**
  - ArticleEdit.vue 封面图输入框旁添加上传按钮（调用 `api/upload.ts` 的 `uploadFile()`）
  - ProjectManage.vue 编辑弹窗添加封面图上传按钮
  - NButton + 隐藏 `<input type="file">`，accept 属性限制格式

- [x] **Task 6.3**: 构建与类型验证 ✅ **已完成**
  - 前端 `npx vue-tsc --noEmit` 零错误
  - 前端 `npm run build` 成功
  - 最终验证：前端构建产物 1,447 kB（gzip: 402 kB）

# Task Dependencies

- **Task 0.1 (前置修复 A)** 阻塞所有动态模块显示，Phase 3-6 开始前必须完成
- **Task 0.2 (前置修复 B — ✅ 已完成)** extraConfig 数据流修复，Task 6.1 依赖此修复确保 `max_items` 正确传递
- Task 2.0 (API 文件) 无依赖，可与 Task 0.1 并行
- Task 3.2 (MusicPlayer) 依赖 Task 2.0 (api/music.ts) 和 Task 3.1（lrcParser 验证通过）
- Task 3.3 (Store 对接) 在 Task 3.2 内部集成
- Task 4.1 (ProjectList) 依赖 Task 2.0 (api/project.ts)
- Task 4.2 (ProjectManage) 依赖 Task 2.0 (api/project.ts) 和 api/upload.ts（已存在）
- Task 5.1 (ContactForm) 依赖 Task 2.0 (api/contact.ts)
- Task 5.2 (MessageManage) 依赖 Task 2.0 (api/contact.ts)
- Task 6.1 (HomePage) 依赖 Task 0.1, 0.2, 3.2, 4.1, 5.1
- Task 6.3 (构建验证) 依赖所有 Task 完成
- **可并行**：Task 2.0 + Task 3.1 并行 | Phase 4 + Phase 5 组件并行（无交叉依赖）