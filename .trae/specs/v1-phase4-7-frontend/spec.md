# V1.0 Phase 4-7 前端完整开发 Spec

## Why

Phase 1-3 已完成基础设施、认证、文章/分类管理。现在需要完成 remaining 的 Phase 4-7：站点设置、模块配置、前台首页（动态模块渲染）、文章详情页，以及整体美化打磨。完成后 V1.0 MVP 前端开发即告完成。

## What Changes

- **重写 (4 files)**: Settings.vue, ModuleConfig.vue, HomePage.vue, ArticleDetail.vue — 从占位符改为完整功能实现
- **新建 (4 files)**: HeroBanner.vue, AboutMe.vue, ArticleList.vue, DateTimeWidget.vue — 前台模块组件
- **美化 (全部前台+后台)**: 响应式适配、暗色模式验证、WCAG AA 合规、prefers-reduced-motion 验证

## Impact

- Affected specs: spec-20260515155517.md（V1.0 前端开发计划）
- Affected code: 8 个视图/组件文件 + global.css + tailwind.css

## ADDED Requirements

### Requirement: 后台站点设置
系统 SHALL 提供站点设置管理页面，管理员可通过 NTabs 分组的表单编辑站点基本信息（标题/描述/关键字/头像/GitHub）、关于页面（Markdown 内容）和页脚信息（版权/备案号），保存后将键值对映射为 API 所需格式提交。

#### Scenario: 站点设置保存成功
- **WHEN** 管理员在设置页修改配置并点击保存
- **THEN** 调用 `PUT /api/admin/site-config` 批量更新，显示成功通知

#### Scenario: 关于内容 Markdown 编辑
- **WHEN** 管理员在"关于页面"标签页编辑 about_content
- **THEN** MdEditor 正常加载，暗色模式同步

### Requirement: 前台模块配置管理
系统 SHALL 提供模块配置管理页面，管理员可看到所有前台模块的卡片列表，包含开关（NSwitch）、自定义标题（NInput）、扩展配置动态表单（根据 moduleKey 渲染不同控件，如 show_blog 的 max_items/Number、show_datetime 的 format/Select）以及排序按钮（上移/下移），修改自动保存（500ms 防抖）。

#### Scenario: 模块开关切换
- **WHEN** 管理员关某模块的 NSwitch
- **THEN** 自动调用 `PUT /api/admin/modules/{moduleKey}` 保存状态

#### Scenario: 模块排序
- **WHEN** 管理员点击上移或下移按钮
- **THEN** 排序变更后自动批量调用 `PUT /api/admin/modules/sort`

### Requirement: 前台首页动态模块渲染
系统 SHALL 在首页并行获取 `GET /api/front/modules` 和 `GET /api/front/site-config`，固定渲染 HeroBanner（顶部）和 AppFooter（底部），中间按 sortOrder 排序通过 `<component :is>` 动态渲染启用模块。每个模块包裹 IntersectionObserver 滚动入场动画。

#### Scenario: 首页加载成功
- **WHEN** 用户访问首页 `/`
- **THEN** 根据模块配置动态显示各模块，禁用模块不渲染

#### Scenario: 模块按顺序渲染
- **WHEN** 模块配置中 sort_order 分别为 1(about)、2(datetime)、3(music_player)、4(blog)
- **THEN** 首页按此顺序渲染对应组件

### Requirement: HeroBanner 横幅组件
系统 SHALL 在首页顶部渲染 HeroBanner，展示头像、站点标题和简介，CSS-only 极光背景效果（径向渐变 + 慢速动画）。

#### Scenario: 横幅展示
- **WHEN** 首页加载
- **THEN** HeroBanner 显示站点标题、头像、简介，背景有极光渐变动画

### Requirement: AboutMe 关于组件
系统 SHALL 在首页渲染 AboutMe 模块，使用 `useMarkdown` 渲染 siteConfig.about_content，根据 extraConfig 展示技能标签（show_skills）和简历下载按钮（show_resume_download），配合 Tailwind Typography prose 排版。

#### Scenario: 关于内容渲染
- **WHEN** 模块配置启用 show_about 且 extraConfig 配置了 show_skills=true
- **THEN** 渲染 Markdown 内容 + 技能标签列表

### Requirement: ArticleList 文章列表组件
系统 SHALL 在首页渲染 ArticleList 模块，调用 `GET /api/front/articles` 获取已发布文章分页列表，以响应式网格卡片展示（封面图/标题/摘要/日期/分类标签）。extraConfig.show_summary 控制摘要显隐，extraConfig.max_items 控制每页条数。

#### Scenario: 文章列表加载
- **WHEN** 模块配置启用 show_blog 且 max_items=4
- **THEN** 显示最多 4 篇文章卡片，卡片悬停时上浮 + 阴影加深

### Requirement: DateTimeWidget 实时时钟组件
系统 SHALL 在首页渲染 DateTimeWidget，使用 `setInterval` 每秒更新当前时间显示，extraConfig.format 控制时间格式，组件卸载时清除定时器。

#### Scenario: 时钟实时更新
- **WHEN** 模块配置启用 show_datetime
- **THEN** 显示实时时钟，每秒更新

### Requirement: 文章详情页
系统 SHALL 提供文章详情页，根据路由参数 `id` 调用 `GET /api/front/articles/{id}`，使用 `useMarkdown` 渲染内容配合 Tailwind prose 排版，生成文章目录 TOC（解析 h2/h3 用 IntersectionObserver 高亮当前章节），提供上一篇/下一篇导航，404 时显示错误状态。

#### Scenario: 文章详情渲染
- **WHEN** 用户访问 `/article/1`
- **THEN** 渲染完整的 Markdown 内容 + TOC 侧边栏 + 上一篇/下一篇链接

#### Scenario: 文章不存在
- **WHEN** 用户访问不存在的文章 ID
- **THEN** 显示 404 错误状态 + 返回首页链接

### Requirement: 全局美化打磨与验证
系统 SHALL 确保全部页面在暗色/亮色模式下可读性良好，响应式三断点适配（Desktop≥1024px / Tablet 768-1023px / Mobile<768px），HTML 语义化标签，表单聚焦状态可见，`prefers-reduced-motion` 回调生效，`npm run build` 成功且 `vue-tsc --noEmit` 零错误。

#### Scenario: 构建验证通过
- **WHEN** 所有 Phase 4-7 代码完成后执行构建
- **THEN** TypeScript 类型检查零错误，生产构建成功