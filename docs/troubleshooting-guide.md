# 常见问题排查指南

## 1. 前端显示异常

### 1.1 首页仅显示头像和文字，下方模块不可见

**症状**：HomePage 中 HeroBanner 正常显示，但下面所有功能模块（关于我、文章列表、音乐播放器等）不可见。

**根因**：IntersectionObserver 在特定边界条件下未触发回调，导致模块的 `opacity-0 translate-y-8` CSS 类未被替换。

**排查步骤**：
1. 打开浏览器 DevTools → Elements 面板
2. 检查 `<main>` 内的 `<div>` 元素是否存在于 DOM 中
3. 检查元素的 class 是否包含 `opacity-0`（如果是，说明 Observer 未触发）
4. 查看 Console 是否有 JavaScript 错误

**修复方案**：
- 已内置回退机制：`watch(enabledModules)` + `nextTick()` + `setTimeout(1500ms)`
- 如果模块在 1.5 秒后仍未显示，检查 Network 面板中 `/api/front/modules` 请求是否成功
- 如果 API 返回 500 错误，参考下一节「后端数据库连接失败」

### 1.2 页脚不显示

**症状**：页面底部没有页脚组件。

**排查步骤**：
1. 检查 `AppFooter` 组件的 props 是否传入（`copyright`, `beianInfo`, `githubUrl`）
2. 检查 `siteConfig` API 返回的数据是否正确
3. 检查 CSS：页脚可能被其他元素遮挡或 `z-index` 问题

### 1.3 动态组件渲染为空白

**症状**：模块容器可见但内部组件（如 AboutMe、ArticleList）为空白。

**排查步骤**：
1. 检查 `moduleComponentMap` 中 `moduleKey` 是否匹配正确的组件
2. 检查 `getModuleProps()` 返回的 props 是否正确
3. 检查对应组件的 props 默认值是否合理
4. 打开 Vue DevTools 查看组件树和 props

## 2. 后端错误排查

### 2.1 500 Internal Server Error - MySQL 连接失败

**症状**：后台日志显示 `CommunicationsException: Communications link failure`。

**根因**：MySQL 服务未启动或连接配置不正确。

**排查步骤**：
```bash
# Windows 检查 MySQL 服务状态
sc query MySQL
# 或
Get-Service -Name MySQL*

# 检查 3306 端口是否在监听
netstat -an | findstr 3306
```

**修复方案**：
1. 启动 MySQL 服务：
   ```bash
   net start MySQL
   # 或通过服务管理器启动
   ```
2. 检查 `backend/src/main/resources/application-dev.yml` 中的数据库配置：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/personal_website?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
       username: root
       password: 1234
   ```
3. 确保数据库 `personal_website` 已创建
4. 运行 `PRDs/init.sql` 初始化表结构和数据

### 2.2 401 Unauthorized - Token 过期

**症状**：后台管理页面所有 API 请求返回 401。

**修复方案**：
1. 重新登录管理员账号
2. 检查 `localStorage` 中的 `token` 是否存在且未过期
3. JWT Token 默认有效期 86400 秒（24 小时），可在 `application-dev.yml` 中调整 `jwt.expiration`

### 2.3 400 Bad Request / 参数错误

**症状**：提交表单时返回 400。

**排查步骤**：
1. 检查请求 body 的字段名是否与后端 DTO 匹配
2. 检查必填字段是否都有值
3. 检查字段类型是否正确（如 `extraConfig` 应为 JSON 字符串而非对象）
4. 查看后端日志的详细错误信息

## 3. 构建与开发环境

### 3.1 TypeScript 编译错误

```bash
cd frontend
npx vue-tsc --noEmit
```

常见错误：
- **找不到模块 `@/xxx`**：检查 `tsconfig.json` 中 `paths` 配置
- **类型不匹配**：检查 `src/types/index.ts` 中的接口定义是否与实际数据匹配

### 3.2 Vite 开发服务器代理失败

**症状**：前端请求 `/api/xxx` 返回 404 或网络错误。

**排查步骤**：
1. 确认后端 Spring Boot 应用已启动（默认端口 8080）
2. 检查 `vite.config.ts` 中的代理配置：
   ```ts
   server: {
     proxy: {
       '/api': { target: 'http://localhost:8080', changeOrigin: true },
       '/uploads': { target: 'http://localhost:8080', changeOrigin: true }
     }
   }
   ```
3. 检查后端是否有 CORS 配置（`WebMvcConfig.java`）

### 3.3 Naive UI 组件样式丢失

**症状**：后台管理页面中 NDataTable、NModal 等组件无样式。

**排查步骤**：
1. 确认 `App.vue` 中包含 `<NConfigProvider>`
2. 确认 `darkMode: 'class'` 的 Tailwind 和 Naive UI 主题同步
3. 检查 `useNaiveTheme.ts` composable 是否正确导入

### 3.4 npm install 失败

```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

如果仍有问题，检查 Node.js 版本（建议 18.x 或 20.x）。

## 4. 数据相关

### 4.1 extraConfig 值显示异常

**症状**：模块配置中的 `max_items`、`show_summary` 等值始终为默认值。

**根因**：后端 `extraConfig` 字段是 Java `String` 类型，Jackson 序列化后为 JSON 字符串。前端直接访问 `extraConfig.max_items` 返回 `undefined`。

**修复**：确保调用 `parseExtraConfig()` 解析：
```ts
import { parseExtraConfig } from '@/utils/moduleConfig'

modules.value = res.data.data.map(m => ({
  ...m,
  extraConfig: parseExtraConfig(m.extraConfig) || {}
}))
```

### 4.2 文章封面图不显示

**症状**：文章列表或详情页的封面图裂开。

**排查步骤**：
1. 检查封面图 URL 是否正确
2. 开发环境下检查 Vite 代理 `/uploads` 是否生效
3. 检查后端 `WebMvcConfig` 中静态资源配置
4. 确认图片文件存在于 `backend/uploads/` 目录

## 5. 性能相关

### 5.1 首页加载慢

**优化建议**：
1. 减少首屏 API 请求数（合并或使用缓存）
2. 对图片使用 WebP 格式 + 懒加载
3. 对不紧急的模块使用 `defineAsyncComponent` 异步加载

### 5.2 生产包体积过大

**当前状态**：主 bundle ~1.4MB（gzip ~400KB），包含 `md-editor-v3` 和 `@vueuse/core`。

**优化建议**：
1. 使用 `import()` 动态导入后台管理页面（不增加前台首屏体积）
2. 配置 `manualChunks` 分离大型库

## 6. 快速诊断命令

```bash
# 前端 TypeScript 检查
cd frontend && npx vue-tsc --noEmit

# 前端构建
cd frontend && npx vite build

# 后端构建
cd backend && mvn compile

# 检查 8080 端口占用
netstat -ano | findstr 8080

# 检查 5173 端口占用
netstat -ano | findstr 5173

# 检查 MySQL 3306 端口
netstat -ano | findstr 3306
```