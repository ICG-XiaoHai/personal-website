# V1.0 Phase 1-2 验证 + UI 美化 + Phase 3 完善 Spec

## Why

Phase 1-2 基础设施和认证模块已基本完成，但存在 `main.ts` 未注册 Naive UI 等关键缺陷，且 Phase 3 的三个文件（ArticleManage、ArticleEdit、CategoryManage）虽已有完整代码但未经质量验证。需要在修复缺陷、验证质量、美化 UI 后正式启动 Phase 3 完善工作。

## What Changes

- **修复**: `main.ts` 添加 Naive UI 全局注册（**BREAKING** 修复：无此注册后台所有页面无法渲染）
- **修复**: `ArticleManage.vue` 缺少 `computed` 导入
- **验证**: Phase 1-2 全部 18 个新建文件 + 3 个修改文件的功能完整性、代码质量、类型安全
- **美化**: 现有通用组件（AppHeader、AppFooter、LoadingSpinner、EmptyState、ErrorMessage）和后台页面（Login、AdminLayout）的 UI 细节打磨，对齐 AGENTS.md 天蓝色配色规范与动画标准
- **完善**: Phase 3 ArticleManage.vue、ArticleEdit.vue、CategoryManage.vue 的代码审查与缺陷修复

## Impact

- Affected specs: spec-20260515155517.md（V1.0 前端开发计划）
- Affected code: `src/main.ts`、`src/views/admin/ArticleManage.vue`、`src/views/admin/ArticleEdit.vue`、`src/views/admin/CategoryManage.vue`、`src/views/admin/Login.vue`、`src/views/admin/AdminLayout.vue`、`src/components/common/*`、`src/components/admin/*`

## ADDED Requirements

### Requirement: Naive UI 全局注册
系统 SHALL 在应用入口 `main.ts` 中注册 Naive UI 组件库，确保加载顺序为 `tailwind.css → Naive UI styles → global.css`，使所有后台组件中的 Naive UI 标签可正常渲染。

#### Scenario: Naive UI 组件可正常渲染
- **WHEN** 用户访问任意后台页面（如 `/admin/login`、`/admin/articles`）
- **THEN** NInput、NButton、NDataTable、NForm 等 Naive UI 组件可正常渲染且样式正确
- **AND** 暗色模式下 Naive UI 组件跟随主题切换

### Requirement: Phase 1-2 产出物质量验证
系统 SHALL 通过 TypeScript 类型检查（`vue-tsc --noEmit`）和生产构建（`npm run build`），确保所有 Phase 1-2 创建的文件无类型错误、无引用错误。

#### Scenario: TypeScript 类型检查通过
- **WHEN** 执行 `npx vue-tsc --noEmit`
- **THEN** 零错误输出

#### Scenario: 生产构建成功
- **WHEN** 执行 `npm run build`
- **THEN** 构建成功，产物大小合理

#### Scenario: 开发服务器可启动
- **WHEN** 执行 `npm run dev`
- **THEN** Vite 开发服务器在 localhost:5173 正常启动，无控制台错误

### Requirement: UI 美化与设计一致性
系统 SHALL 确保所有已实现的组件符合 AGENTS.md 定义的天蓝色（#38bdf8）配色方案、动画规范（cubic-bezier 缓动、淡入淡出动效）和响应式布局标准。

#### Scenario: 登录页视觉美化
- **WHEN** 用户访问 `/admin/login`
- **THEN** 登录卡片采用天蓝色主题色，毛玻璃背景，淡入动画，表单输入框聚焦时蓝色边框
- **AND** 暗色模式下配色协调可读

#### Scenario: 后台布局视觉美化
- **WHEN** 用户登录后进入后台
- **THEN** 侧边栏菜单项 hover 时天蓝色高亮，当前页高亮
- **AND** 顶部栏显示管理员信息，退出按钮样式统一

#### Scenario: 通用组件视觉一致性
- **WHEN** 页面出现加载/空/错误状态
- **THEN** LoadingSpinner 使用天蓝色旋转动画
- **AND** EmptyState 图标和按钮符合主题色
- **AND** ErrorMessage 错误提示风格统一

### Requirement: Phase 3 代码缺陷修复与完善
系统 SHALL 修复 ArticleManage.vue 中缺少的 `computed` 导入，并确保 ArticleManage、ArticleEdit、CategoryManage 三个文件的代码完整、类型安全、功能可用。

#### Scenario: ArticleManage 缺陷修复
- **WHEN** 访问 `/admin/articles`
- **THEN** 文章列表表格正常渲染，分页、搜索、筛选功能可用
- **AND** 无控制台运行时错误

#### Scenario: ArticleEdit 功能完整性
- **WHEN** 访问 `/admin/articles/edit` 或 `/admin/articles/edit/:id`
- **THEN** MdEditor 正常加载，表单验证可用，封面上传可触发
- **AND** 新建/编辑模式正确切换

#### Scenario: CategoryManage 功能完整性
- **WHEN** 访问 `/admin/categories`
- **THEN** 分类列表表格渲染，新建/编辑弹窗可用，删除确认正常