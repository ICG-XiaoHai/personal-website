# Checklist: V1.0 Phase 4-7 前端完整开发

## Phase 4: 站点设置 + 模块配置

- [x] Settings.vue：NTabs 三组（基本信息/关于页面/页脚）渲染正常
- [x] Settings.vue：MdEditor 编辑 about_content，暗色模式同步
- [x] Settings.vue：加载 API 数据填充表单，保存调用 PUT 接口
- [x] Settings.vue：成功/失败通知，三种状态覆盖
- [x] ModuleConfig.vue：NCard 卡片列表，NSwitch 开关
- [x] ModuleConfig.vue：动态 extraConfig 表单（show_about/show_blog/show_datetime 等）
- [x] ModuleConfig.vue：编辑自动保存 500ms 防抖
- [x] ModuleConfig.vue：排序按钮（上移/下移）+ 批量保存
- [x] ModuleConfig.vue：三种状态覆盖

## Phase 5: 前台首页 + 动态模块

- [x] HeroBanner.vue：CSS 极光背景动画
- [x] HeroBanner.vue：头像 + 站点标题 + 简介正确渲染
- [x] HeroBanner.vue：暗色模式适配，响应式布局
- [x] AboutMe.vue：Markdown 渲染 + Tailwind prose 排版
- [x] AboutMe.vue：技能标签列表（show_skills 控制）
- [x] AboutMe.vue：简历下载按钮（show_resume_download 控制）
- [x] AboutMe.vue：暗色模式适配
- [x] ArticleList.vue：API 调用正确（分页/参数）
- [x] ArticleList.vue：响应式网格卡片（1/2/3 列）
- [x] ArticleList.vue：卡片悬停动效（上浮 + 阴影）
- [x] ArticleList.vue：摘要显隐控制（showSummary prop）
- [x] ArticleList.vue：三种状态覆盖
- [x] DateTimeWidget.vue：setInterval 每秒更新
- [x] DateTimeWidget.vue：format prop 控制时间格式
- [x] DateTimeWidget.vue：onUnmounted 清除定时器
- [x] HomePage.vue：并行获取 modules + siteConfig
- [x] HomePage.vue：component :is 动态模块渲染
- [x] HomePage.vue：模块按 sortOrder 排序
- [x] HomePage.vue：IntersectionObserver 滚动入场
- [x] HomePage.vue：禁用模块不渲染

## Phase 6: 文章详情

- [x] ArticleDetail.vue：route.params.id 提取正确
- [x] ArticleDetail.vue：Markdown 渲染 + prose 排版
- [x] ArticleDetail.vue：TOC 目录（h2/h3 解析 + IntersectionObserver 高亮）
- [x] ArticleDetail.vue：响应式 TOC（桌面侧边栏/移动端折叠）
- [x] ArticleDetail.vue：上一篇/下一篇导航
- [x] ArticleDetail.vue：404 错误处理（ErrorMessage + 返回首页）
- [x] ArticleDetail.vue：三种状态覆盖

## Phase 7: 美化打磨

- [x] 暗色模式：所有前台+后台页面文字/背景对比度可读
- [x] 响应式：Desktop (≥1024px) 正常
- [x] 响应式：Tablet (768-1023px) 正常
- [x] 响应式：Mobile (<768px) 正常，无水平溢出
- [x] HTML 语义化：header/main/article/footer/nav 合理使用
- [x] 表单聚焦状态：所有输入框聚焦可见
- [x] prefers-reduced-motion：媒体查询正确实现
- [x] 颜色对比度：满足 WCAG AA (4.5:1)
- [x] vue-tsc --noEmit：零错误
- [x] npm run build：成功，产物合理