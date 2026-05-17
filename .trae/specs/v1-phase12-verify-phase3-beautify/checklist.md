# Checklist: V1.0 Phase 1-2 验证 + UI 美化 + Phase 3 完善

## 阻塞性修复

- [x] `main.ts` 已导入并注册 Naive UI，加载顺序正确（tailwind → Naive UI → global）
- [x] `ArticleManage.vue` 中 `computed` 已从 Vue 正确导入

## TypeScript 类型安全

- [x] `npx vue-tsc --noEmit` 零错误通过
- [x] 所有 composable 文件无类型错误
- [x] 所有 API 模块文件无类型错误
- [x] 所有通用组件文件无类型错误
- [x] 所有视图页面文件无类型错误

## 构建与运行

- [x] `npm run build` 生产构建成功
- [x] 构建产物主包 401.92 kB gzip（含 Naive UI 全量，可接受）
- [x] `npm run dev` 开发服务器正常启动（localhost:5174）
- [x] 前台首页 (`/`) 可访问，无控制台错误
- [x] 后台登录页 (`/admin/login`) 可访问，Naive UI 组件正常渲染
- [x] 后台布局 (`/admin/*`) 侧边栏和内容区正常显示

## Phase 1-2 关键逻辑验证

- [x] Axios request.ts 拦截器：Token 注入正确、401/403/500 错误处理正确
- [x] Auth Store：login/logout/initialize 流程正确，localStorage 同步正确
- [x] 路由守卫：未登录访问后台跳转 login，已登录访问 login 跳转 dashboard
- [x] 暗色模式：localStorage 持久化正确，prefers-color-scheme 检测正确
- [x] 防闪烁脚本：index.html 内联 script 正确设置 dark class

## UI 美化与设计一致性

- [x] Login.vue：毛玻璃卡片背景、天蓝色主色按钮、淡入动画、暗色模式可读
- [x] AdminLayout.vue：侧边栏天蓝色高亮、菜单项 hover/active 效果、折叠动画
- [x] AppHeader.vue：毛玻璃导航栏、天蓝色链接/logo
- [x] AppFooter.vue：排版对齐、主题切换按钮 hover 效果
- [x] LoadingSpinner.vue：天蓝色旋转动画
- [x] EmptyState.vue：图标和操作按钮符合天蓝色主题
- [x] ErrorMessage.vue：错误样式统一、重试按钮交互正确
- [x] 页面转场动画流畅（200ms fadeInUp）
- [x] 所有组件暗色模式下文字和背景对比度满足 WCAG AA
- [x] `prefers-reduced-motion` 检测已生效

## Phase 3 功能完整性

- [x] ArticleManage.vue：NDataTable 渲染、分页可用、搜索防抖 300ms、状态筛选、删除确认
- [x] ArticleManage.vue：三种状态覆盖（loading spinner、error message + retry、empty state + CTA）
- [x] ArticleEdit.vue：MdEditor 正常加载、暗色模式同步、表单验证（标题+内容必填）
- [x] ArticleEdit.vue：封面上传（类型/大小校验、loading 状态）、新建/编辑模式切换
- [x] ArticleEdit.vue：表单脏检测 + beforeRouteLeave 守卫 + 未保存确认弹窗
- [x] CategoryManage.vue：表格渲染、新建/编辑 Modal、表单验证、删除（含冲突提示）

## 响应式适配

- [x] 桌面端（≥1024px）：正常布局
- [x] 平板端（768-1023px）：AdminLayout 侧边栏折叠、Login 卡片居中
- [x] 手机端（<768px）：AdminLayout 侧边栏可折叠、表单宽度适配
- [x] 无水平溢出滚动条

## 无障碍基础

- [x] 表单输入框有 label 或 aria-label
- [x] 按钮和链接可键盘聚焦（Tab 导航）
- [x] 颜色不是唯一的信息指示（状态标签同时有文字和颜色）