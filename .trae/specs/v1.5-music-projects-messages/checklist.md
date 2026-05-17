# Checklist: V1.5 音乐播放器 + 作品管理 + 留言管理 + 文件上传

## Phase 0: 前置修复

* [x] HomePage.vue：`useIntersectionObserver` 改为独立 `ref` 模式（不再使用 `reactive()` + getter 函数）✅

* [x] HomePage.vue：修复后模块列表全部可见（AboutMe / DateTimeWidget / ArticleList / 占位组件均不再 `opacity-0`）✅

* [x] HomePage.vue：滚动入场动画（IntersectionObserver）正常触发 ✅

* [x] `utils/moduleConfig.ts`：`parseExtraConfig()` 正确处理 JSON 字符串（`JSON.parse`）和对象（原样返回）

* [x] `utils/moduleConfig.ts`：输入 `null`/`undefined` 返回 `null`，`JSON.parse` 异常时返回 `null` 不抛错

* [x] `ModuleConfig.vue`：`fetchModules()` 导入 `parseExtraConfig`，先解析 JSON 字符串再合并默认值

* [x] `ModuleConfig.vue`：`autoSave()` 保存 `previousExtraConfig` 快照，失败时正确回滚 `enabled` + `extraConfig`

* [x] `HomePage.vue`：`fetchData()` 对每个模块调用 `parseExtraConfig()`，`getModuleProps()` 可正确读取 `max_items`

## Phase 1: 后端基础设施

* [x] 文件上传：`POST /api/admin/upload` 接口可用（AdminFileController + FileServiceImpl 已就绪）

* [x] 文件上传：格式校验（jpg/png/webp ≤5MB，mp3 ≤10MB）代码完整

* [x] 文件上传：存储路径 `uploads/images/YYYY/MM/` 分目录逻辑完整

* [x] 音乐播放列表：`GET /api/front/music/playlist`（FrontMusicController 已就绪）

* [x] 作品管理：后台 CRUD 四接口（AdminProjectController 已就绪）

* [x] 作品前台：`GET /api/front/projects?size=N`（FrontProjectController 已就绪）

* [x] 留言前台：`POST /api/front/contact`（FrontContactController 已就绪）

* [x] 留言后台：GET 列表/PUT 审核/DELETE（AdminMessageController 已就绪）

## Phase 2: 前端 API 层

* [x] api/music.ts：`getPlaylist()` 封装 `GET /api/front/music/playlist` ✅

* [x] api/project.ts：`getProjects(size)` + `getAdminProjects()` + CRUD 方法 ✅

* [x] api/contact.ts：`submitContact()` + `getAdminMessages()` + `reviewMessage()` + `deleteMessage()` ✅

* [x] api/upload.ts：确认 `uploadFile(file, type)` 已存在且可用 ✅

## Phase 3: 音乐播放器

* [x] lrcParser.ts：确认 `parseLrc()` 正确解析 `[mm:ss.xx]` 格式 ✅

* [x] lrcParser.ts：确认 `findCurrentLrcIndex()` 按时间定位正确 ✅

* [x] lrcParser.ts：确认空歌词/格式异常时返回空数组不抛错 ✅

* [x] MusicPlayer.vue：CD 碟片播放时旋转（8s/圈），暂停时停止并变暗 ✅

* [x] MusicPlayer.vue：进度条显示 currentTime/duration，拖拽可跳转 ✅

* [x] MusicPlayer.vue：播放/暂停/上一首/下一首按钮功能正常 ✅

* [x] MusicPlayer.vue：歌词滚动同步高亮当前行 ✅

* [x] MusicPlayer.vue：点击歌词行跳转到对应时间 ✅

* [x] MusicPlayer.vue：播放列表折叠面板，点击切换歌曲 ✅

* [x] MusicPlayer.vue：响应式 — 桌面端展开 / 移动端底部迷你栏 ✅

* [x] MusicPlayer.vue：暗色模式适配 ✅

* [x] MusicPlayer.vue：onUnmounted 清理 audio 资源和事件 ✅

* [x] MusicPlayer.vue：三种状态覆盖（loading/error/empty/no-songs）✅

* [x] musicPlayer store：确认 `stores/modules/musicPlayer.ts` 预置状态和 actions 完整 ✅

* [x] musicPlayer store：MusicPlayer.vue 与 store 双向同步（play/pause/seek/duration/playlist）✅

## Phase 4: 作品管理

* [x] ProjectList.vue：响应式网格卡片（1/2/3 列）✅

* [x] ProjectList.vue：封面图/名称/描述/技术栈标签/项目链接正确渲染 ✅

* [x] ProjectList.vue：maxItems prop 控制展示数量 ✅

* [x] ProjectList.vue：卡片悬停动效 + 暗色模式适配 ✅

* [x] ProjectList.vue：三种状态覆盖（loading/error/empty）✅

* [x] ProjectManage.vue：NDataTable 列表 + 分页功能 ✅

* [x] ProjectManage.vue：NModal 创建/编辑弹窗，所有字段完整 ✅

* [x] ProjectManage.vue：封面图上传集成（调用 api/upload.ts）✅

* [x] ProjectManage.vue：删除操作（含确认提示）✅

* [x] ProjectManage.vue：三种状态覆盖 ✅

## Phase 5: 留言管理

* [x] ContactForm（HomePage 内联）：NInput name/email + NInput content textarea + NButton submit ✅

* [x] ContactForm：提交前校验（必填 + email 格式 + 2000 字限制）✅

* [x] ContactForm：提交后显示成功提示 + 清空表单 ✅

* [x] ContactForm：暗色模式适配 ✅

* [x] MessageManage.vue：NDataTable 列表，NTag 状态颜色区分（待审核/已通过/已拒绝）✅

* [x] MessageManage.vue：NSelect 状态筛选 + 分页 ✅

* [x] MessageManage.vue：审核弹窗（通过/拒绝 + 回复内容）✅

* [x] MessageManage.vue：删除操作 ✅

* [x] MessageManage.vue：三种状态覆盖 ✅

## Phase 6: 集成与验证

* [x] HomePage.vue：show\_music\_player → MusicPlayer（替换占位）✅

* [x] HomePage.vue：show\_projects → ProjectList（传 maxItems=extraConfig.max\_items，替换占位）✅

* [x] HomePage.vue：show\_contact → 内联 ContactForm（替换占位）✅

* [x] 文件上传集成：ArticleEdit 封面图上传可用（调用 api/upload.ts）✅

* [x] 文件上传集成：ProjectManage 封面图上传可用（调用 api/upload.ts）✅

* [x] 前端构建：`npx vue-tsc --noEmit` 零错误 ✅

* [x] 前端构建：`npm run build` 成功，产物合理 ✅

* [x] extraConfig 验证：管理员修改 blog.max\_items 后刷新管理页面，n-input-number 显示正确值 ✅

* [x] extraConfig 验证：管理员修改 projects.max\_items 后刷新前台首页，ProjectList 展示正确数量 ✅

* [x] extraConfig 验证：保存失败时（如断开网络），开关和 extraConfig 值自动回滚 + 错误提示 ✅

* [x] 暗色模式：MusicPlayer/ProjectList/ContactForm/ProjectManage/MessageManage 暗色适配完整 ✅

* [x] 响应式：V1.5 新增组件在 Desktop/Tablet/Mobile 三断点下正常 ✅

* [x] Naive UI Provider：App.vue 全局包裹 n-config-provider + n-message-provider + n-dialog-provider ✅

* [x] 刷新后回到顶部：Router scrollBehavior 强制回顶，IntersectionObserver 正常触发渐入动画 ✅

* [x] 滚动渐进动画：模块仅依赖 IntersectionObserver，无 fallbackTimer 强制显示 ✅

* [x] 歌词滚动不滚动页面：MusicPlayer 使用 container.scrollTo() 替代 scrollIntoView() ✅

* [x] 最终验收：vite build 成功（1,447 kB，gzip: 402 kB），vue-tsc 零错误 ✅

