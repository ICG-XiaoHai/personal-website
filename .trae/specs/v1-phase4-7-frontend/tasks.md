# Tasks: V1.0 Phase 4-7 前端完整开发

## Phase 4: 后台站点设置 + 模块配置

- [x] **Task 4.1**: 站点设置页 (Settings.vue) 完整实现
  - NTabs 三组：基本信息 / 关于页面 / 页脚
  - 基本信息：NInput site_title, site_description, site_keywords, avatar_url, github_url
  - 关于页面：MdEditor 编辑 about_content（Markdown）
  - 页脚：NInput footer_copyright, beian_info
  - 加载时调用 `GET /api/admin/site-config` 填充表单
  - 保存时转换为 `{ key: value }[]` 格式调用 `PUT /api/admin/site-config`
  - 成功/失败 NNotification
  - 三种状态覆盖（loading/error/success）

- [x] **Task 4.2**: 模块配置页 (ModuleConfig.vue) 完整实现
  - 调用 `GET /api/admin/modules` 获取全部模块列表
  - NCard 卡片列表：module_key 显示、title 编辑（NInput）、enabled 开关（NSwitch）
  - 动态 extraConfig 表单：根据 moduleKey 渲染对应控件
    - show_about: NCheckbox show_skills, show_resume_download
    - show_blog: NInputNumber max_items, NCheckbox show_summary
    - show_datetime: NSelect format
    - show_music_player: NCheckbox auto_play, NSlider default_volume
    - show_projects: NInputNumber max_items
    - show_contact: NCheckbox show_form
  - NSwitch 切换自动保存（500ms 防抖）
  - 排序：上移/下移按钮 → 批量 `PUT /api/admin/modules/sort`
  - 三种状态覆盖

## Phase 5: 前台首页 + 动态模块

- [x] **Task 5.1**: HeroBanner.vue 新建
  - 从 siteConfig prop/reactive 获取 avatar_url, site_title, site_description
  - CSS-only 极光背景（径向渐变 + animate-spin-slow 动画）
  - 头像圆圈 + 标题 + 简介文字
  - 暗色模式适配
  - 响应式布局

- [x] **Task 5.2**: AboutMe.vue 新建
  - 接收 aboutContent (Markdown) 和 extraConfig prop
  - useMarkdown 渲染内容 + Tailwind prose 排版
  - extraConfig.show_skills 时渲染技能标签（从 Markdown 内容提取或自定义）
  - extraConfig.show_resume_download 时显示下载按钮
  - 暗色模式适配

- [x] **Task 5.3**: ArticleList.vue 新建
  - 接收 maxItems prop
  - 调用 `GET /api/front/articles?page=1&size=maxItems` 获取文章列表
  - 响应式网格卡片（grid-cols-1 md:grid-cols-2 lg:grid-cols-3）
  - 卡片：封面图/标题/摘要（by showSummary prop）/日期/分类标签
  - 卡片悬停动效（translateY(-4px) + 阴影加深）
  - 三种状态覆盖（loading/error/empty）
  - "查看全部" 链接跳转（暂用分页加载更多）

- [x] **Task 5.4**: DateTimeWidget.vue 新建
  - 接收 format prop
  - setInterval 每秒更新日期时间
  - onUnmounted 清除定时器
  - 格式示例：YYYY-MM-DD HH:mm:ss / YYYY年MM月DD日 HH:mm
  - 暗色模式适配

- [x] **Task 5.5**: HomePage.vue 完整重写
  - onMounted 并行获取 `GET /api/front/modules` + `GET /api/front/site-config`
  - 固定模块：HeroBanner（顶部）+ AppFooter（底部从 App.vue 层统一渲染）
  - 动态模块：按 sortOrder 排序 enabled 模块，`<component :is>` 渲染
  - 模块映射：
    ```ts
    show_about → AboutMe
    show_blog → ArticleList
    show_datetime → DateTimeWidget
    show_projects → 占位（V1.5）
    show_music_player → 占位（V1.5，显示"即将上线"）
    show_contact → 占位（V1.5）
    ```
  - 每个动态模块包裹 IntersectionObserver 滚动入场（fadeInUp + stagger）
  - 三种状态覆盖（loading/error/success）

## Phase 6: 文章详情页

- [x] **Task 6.1**: ArticleDetail.vue 完整重写
  - 提取 `route.params.id`，调用 `GET /api/front/articles/{id}`
  - Markdown 渲染 + Tailwind prose 排版（`prose prose-slate dark:prose-invert max-w-none`）
  - TOC 目录：解析 h2/h3 生成导航列表，IntersectionObserver 高亮当前章节
  - 响应式 TOC：桌面侧边栏 sticky，移动端顶部折叠
  - 上一篇/下一篇导航（API 返回 prev/next）
  - 404 错误处理 → ErrorMessage + 返回首页链接
  - 三种状态覆盖（loading/error/not found）

## Phase 7: 美化打磨 + 构建验证

- [x] **Task 7.1**: 暗色模式全站验证
  - 遍历所有前台+后台页面，验证暗色模式下文字/背景对比度
  - 修复发现的可读性问题

- [x] **Task 7.2**: 响应式适配验证
  - Desktop (≥1024px): 多栏布局
  - Tablet (768-1023px): 双栏/侧边栏折叠
  - Mobile (<768px): 单栏、表单宽度适配
  - 修复发现的溢出/错位问题

- [x] **Task 7.3**: 无障碍与代码质量
  - HTML 语义化标签检查（header/main/article/footer/nav）
  - 表单聚焦状态可见性
  - `prefers-reduced-motion` 媒体查询验证
  - 颜色对比度满足 WCAG AA

- [x] **Task 7.4**: 构建与类型验证
  - `npx vue-tsc --noEmit` 零错误
  - `npm run build` 成功
  - 检查产物大小合理性

# Task Dependencies

- Phase 5 (HomePage + 动态模块) 依赖 Phase 4 完成（模块配置和站点设置需先有数据模型参考）
- Task 5.1-5.4 可并行执行（4 个独立组件）
- Task 5.5 (HomePage) 依赖 Task 5.1-5.4 完成（聚合所用）
- Phase 6 独立于 Phase 4-5
- Phase 7 依赖所有 Phase 4-6 完成
- Phase 4.1 (Settings) 与 Phase 4.2 (ModuleConfig) 可并行执行