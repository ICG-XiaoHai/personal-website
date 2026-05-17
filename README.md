# Personal Website - 个人品牌网站

前后端分离的个人品牌网站，支持模块化动态布局，内置音乐播放器与完整后台管理。

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端框架 | Vue 3 (Composition API) + TypeScript |
| 构建工具 | Vite |
| UI 样式 | Tailwind CSS（天蓝色 `#38bdf8` + 石板灰配色） |
| 动效组件 | Inspira UI（AuroraBackground, Spotlight, MorphingText） |
| 状态管理 | Pinia |
| 路由 | Vue Router 4 |
| 后端框架 | Spring Boot 3.2 (Java 17) |
| ORM | MyBatis-Plus |
| 数据库 | MySQL 8.0（`utf8mb4` / `utf8mb4_unicode_ci`） |
| 认证 | Spring Security + JWT（24h 有效期） |
| 文件存储 | 本地文件系统 |
| 部署 | Docker + Nginx + MySQL |

## 项目结构

```
personal-website/
├── AGENTS.md          # AI 编码助手规范
├── PRDs/              # 产品需求与设计文档
│   ├── PRD.md         # 产品需求文档
│   ├── database.md    # 数据库设计
│   ├── TECH_DESIGN.md # 技术设计文档
│   ├── API.md         # 接口开发文档
│   └── init.sql       # 数据库初始化脚本
├── backend/           # Spring Boot 后端（88 个 Java 文件）
│   ├── src/main/java/com/example/personalweb/
│   │   ├── controller/admin/   # 13 个后台管理接口
│   │   ├── controller/front/   # 8 个前台公开接口
│   │   ├── service/ + impl/    # 10 个服务接口 + 实现
│   │   ├── mapper/             # 10 个 Mapper
│   │   ├── entity/             # 10 个实体类
│   │   ├── dto/                # 16 个数据传输对象
│   │   ├── config/             # 安全/MyBatis/WebMvc/Swagger 配置
│   │   ├── utils/              # JWT/日志/登录限流工具
│   │   └── exception/          # 全局异常处理
│   └── pom.xml
├── frontend/          # Vue 3 前端（57 个源文件）
│   ├── src/
│   │   ├── views/front/       # 前台页面
│   │   ├── views/admin/       # 后台页面（14 个）
│   │   ├── components/front/  # 前台组件（8 个）
│   │   ├── components/common/ # 通用组件
│   │   ├── api/               # API 请求层（15 个）
│   │   ├── stores/            # Pinia 状态管理
│   │   └── router/            # 路由配置
│   ├── index.html
│   ├── vite.config.ts
│   └── tailwind.config.js
└── .gitignore
```

## 功能模块

### 前台（游客可见）

| 模块 | 说明 |
|------|------|
| HeroBanner | 欢迎横幅，站点介绍 |
| AboutMe | 个人简介 |
| ArticleList | 已发布文章列表 + 分类筛选 |
| ProjectList | 作品/项目展示 |
| MusicPlayer | CD 旋转动画 + LRC 歌词滚动 + 进度拖拽 |
| DateTimeWidget | 实时时钟 |
| ContactForm | 留言提交 + 最新已审核留言展示 |
| FriendLinks | 友情链接 |

所有模块支持后台动态开启/关闭/排序。

### 后台（站长专属）

| 功能 | 说明 |
|------|------|
| 仪表盘 | 文章/作品/待审留言统计，最后登录时间 |
| 文章管理 | Markdown 编辑器，草稿/发布切换 |
| 分类管理 | 文章分类 CRUD |
| 作品管理 | 项目展示 CRUD |
| 歌曲管理 | 歌曲 CRUD + 音频/mp3/mp4/flac 上传 |
| 留言管理 | 留言审核（通过/驳回/删除） |
| 模块配置 | 前台模块开关与排序 |
| 站点设置 | 站点名称/描述/关键词/头像等 |
| 友链管理 | 友情链接 CRUD |
| 操作日志 | 6 类操作自动记录（登录/文章/歌曲/留言/友链/模块） |
| 账号设置 | 修改用户名/密码 |

## 快速开始

### 前置要求

- Node.js 18+
- Java 17+
- Maven 3.9+
- MySQL 8.0

### 数据库初始化

```bash
mysql -u root -p < PRDs/init.sql
```

### 后端启动

```bash
cd backend
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080`。

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`，开发时 `/api` 请求自动代理到后端。

### 生产构建

```bash
# 后端打包
cd backend && mvn clean package -DskipTests

# 前端构建
cd frontend && npm run build
```

## API 设计

- 统一响应格式：`{ "code": 200, "message": "success", "data": {...} }`
- 公开接口前缀：`/api/front/*`
- 管理接口前缀：`/api/admin/*`（需 JWT 认证）
- 完整 API 文档：`PRDs/API.md`

## 视觉规范

- 配色：天蓝色 `#38bdf8` + 石板灰，70% 中性色 + 25% 天蓝 + 5% 琥珀点缀
- 字体：英文 Inter + 中文 Noto Sans SC
- 动画：页面切换 200ms 淡入淡出、模块滚动 300ms 渐入、CD 旋转 8s/圈
- 暗色模式：自动跟随系统偏好，可手动切换

## 开发说明

详细的项目规范、代码约定和已知陷阱请参阅 [AGENTS.md](AGENTS.md)。

## 版本历史

| 版本 | 范围 |
|------|------|
| **V1.0** | 后台认证 + 文章管理 + 模块配置 + 基础设置；前台动态模块渲染 |
| **V1.5** | 音乐播放器 + 作品管理 + 留言管理 + 文件上传 |
| **V2.0** | 歌曲管理后台 + 仪表盘 + 操作日志 + 友链模块 + 留言展示 + 账号设置 |