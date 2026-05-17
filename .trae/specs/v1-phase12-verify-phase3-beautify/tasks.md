# Tasks: V1.0 Phase 1-2 验证 + UI 美化 + Phase 3 完善

## Phase A: 关键缺陷修复（阻塞性）

- [x] **Task A1**: 修复 `main.ts` 缺失 Naive UI 全局注册
  - 导入 Naive UI 和样式
  - 按 `tailwind.css → Naive UI → global.css` 顺序加载
  - 确保 `createApp(App).use(naive).use(createPinia()).use(router).mount('#app')`
  - 验证：`npm run dev` 后访问 `/admin/login`，Naive UI 组件正常渲染

- [x] **Task A2**: 修复 `ArticleManage.vue` 缺少 `computed` 导入
  - 在 Vue 导入行添加 `computed`
  - 验证：`vue-tsc --noEmit` 该文件无类型错误

## Phase B: Phase 1-2 全面质量验证

- [x] **Task B1**: TypeScript 类型检查
  - 执行 `npx vue-tsc --noEmit`
  - 发现并修复 1 个类型错误（NSelect statusOptions value:null → undefined）
  - 最终零错误输出

- [x] **Task B2**: 生产构建验证
  - 执行 `npm run build`，构建成功（8.69s）
  - 发现并修复 ArticleManage.vue 文件末尾残留文本（模板解析错误）
  - 构建产物：主包 1,446 kB（401.92 kB gzip），ArticleEdit 分包 871 kB（303 kB gzip）

- [x] **Task B3**: 开发服务器启动验证
  - 执行 `npm run dev`，Vite 启动成功（localhost:5174）
  - 无控制台错误

- [x] **Task B4**: 代码审查 Phase 1-2 关键文件
  - 审查 7 个文件：request.ts、auth.ts、router/index.ts、useDarkMode.ts、index.html、Login.vue、AdminLayout.vue
  - 发现并修复 P4（auth.ts 静默吞错）和 P9（Login.vue 字符串匹配）
  - 记录 P1/P2/P3/P5-P8/P10-P13 为低优先级优化建议

## Phase C: UI 美化与设计一致性打磨

- [x] **Task C1**: 登录页 (Login.vue) 视觉美化
  - 毛玻璃卡片背景（`backdrop-blur-xl bg-white/80 dark:bg-slate-900/80`）
  - 天蓝色（#38bdf8）主题覆盖（NConfigProvider themeOverrides + CSS 变量）
  - 入场动画 `loginFadeInUp` 200ms cubic-bezier(0.2, 0.9, 0.4, 1.1)
  - 输入框聚焦天蓝色边框光晕
  - 移动端响应式 `max-w-md`

- [x] **Task C2**: 后台布局 (AdminLayout.vue) 视觉美化
  - 侧边栏菜单 hover/active 天蓝色配色（通过 useNaiveTheme 扩展 Menu 主题）
  - 顶部栏管理员信息 UI 精致化（头像圆圈 + 角色标签 + 分隔线）
  - 退出按钮 hover 红色反馈
  - 侧边栏折叠动画 `transition-all duration-300`
  - NConfigProvider 暗色模式同步

- [x] **Task C3**: 通用组件视觉一致性审查
  - AppHeader.vue：毛玻璃 `backdrop-blur-lg` + 链接天蓝色下划线动效
  - AppFooter.vue：主题切换按钮琥珀色 hover + scale 微动效
  - LoadingSpinner.vue：已使用天蓝色（无需修改）
  - EmptyState.vue：图标容器天蓝色淡底 + ring 光环
  - ErrorMessage.vue：重试按钮改为天蓝色 btn-primary
  - PageHeader.vue：移除 NButton 依赖，改用 btn-primary 类
  - ConfirmDialog.vue：确认按钮改为天蓝色

- [x] **Task C4**: 全局动画与过渡效果检查
  - global.css：page-enter/leave 缓动改为 cubic-bezier(0.2, 0.9, 0.4, 1.1)
  - tailwind.config.js：fade-in-up/fade-in 缓动统一更新
  - prefers-reduced-motion 已在 tailwind.css @layer base 中正确实现

## Phase D: Phase 3 代码审查与完善

- [x] **Task D1**: ArticleManage.vue 代码审查与修复
  - 修复：已导入 `computed`（Task A2）
  - 修复：add `onUnmounted` 清理 `debounceTimer`
  - 修复：`res.data?.data` 空值保护
  - 修复：`catch (err: any)` → `unknown`
  - 三种状态覆盖完整

- [x] **Task D2**: ArticleEdit.vue 代码审查与修复
  - 修复：移除未使用的 `watch` 导入
  - 修复：`(article as any).status` → 交叉类型断言
  - 修复：`categoryId` 类型 `number | null` + 提交前清洗
  - MdEditor 暗色模式同步、封面上传、表单脏检测、编辑模式加载全部正确

- [x] **Task D3**: CategoryManage.vue 代码审查与修复
  - 修复：`res.data?.data` 空值保护
  - 修复：3 处 `catch (err: any)` → `unknown`
  - 表格 CRUD 逻辑、Modal 表单验证、三种状态覆盖全部正确
  - 记录删除冲突检测为改进建议（字符串匹配 → 建议后端错误码）

## Phase E: 端到端验证

- [x] **Task E1**: 构建验证
  - `npx vue-tsc --noEmit` 通过（零错误）
  - `npm run build` 成功（exit 0，8.69s）
  - 开发服务器 localhost:5174 正常运行

# Task Dependencies

- Task B1-B4 可以与 Task A1-A2 并行执行（修复与验证独立）
- Task C1-C4 依赖于 Task A1（Naive UI 注册后才能验证视觉效果）
- Task D1-D3 依赖于 Task A2（computed 导入修复后才能类型检查通过）
- Task E1 依赖于所有 Phase A-D 任务完成
- Phase B 与 Phase C 可并行执行