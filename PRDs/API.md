# 接口开发文档 (API.md) – 个人网站

| 文档版本 | 修改日期   | 修改人        | 说明                                      |
| -------- | ---------- | ------------- | ----------------------------------------- |
| V1.0     | 2026-05-15 | AI 全栈工程师 | 初稿，基于 PRD V2.1 + database.md + TECH_DESIGN.md |
| V1.1     | 2026-05-16 | AI 全栈工程师 | 修正 `enabled` 字段类型为 number（0/1），与前/后端实现对齐；更新 TypeScript 类型定义 |
| V1.2     | 2026-05-17 | AI 全栈工程师 | V2.0 功能全部实现：4.7 友链/5.2 仪表盘/5.11 操作日志 标注"✅ 已实现"；补充 DashboardData/OperationLog/Friend/FriendForm TypeScript 类型 |
| V1.3     | 2026-05-17 | AI 全栈工程师 | 修正 5.5.1/5.6.1/5.10.1 后台分页接口响应格式：统一为 `PageData<T>` 结构（`records`/`total`/`page`/`size`/`pages`）；修正 `Project.techStack` 类型为 `string`（数据库存储为逗号分隔字符串） |
| V1.4     | 2026-05-17 | AI 全栈工程师 | 新增 §5.13 账号设置 API（3 个端点）；修正 §5.13.1–5.13.3）+ `AccountInfo` TypeScript 类型；修正 §5.1.2 路径 `/api/admin/account`；修正上传错误码（10MB→100MB）；修正 §5.12 子节编号错误 |

---

## 目录

1. [概述](#1-概述)
2. [统一响应格式](#2-统一响应格式)
3. [认证方式](#3-认证方式)
4. [前台公开接口（Frontend Public APIs）](#4-前台公开接口)
   - 4.1 [模块配置](#41-获取前台模块配置)
   - 4.2 [文章](#42-文章接口)
   - 4.3 [作品/项目](#43-作品项目接口)
   - 4.4 [音乐播放器](#44-音乐接口)
   - 4.5 [留言/联系](#45-留言接口)
   - 4.6 [站点配置](#46-站点配置接口)
   - 4.7 [友链](#47-友链接口)
5. [后台管理接口（Admin APIs）](#5-后台管理接口)
   - 5.1 [认证](#51-管理员认证)
   - 5.2 [仪表盘](#52-仪表盘)
   - 5.3 [文章管理](#53-文章管理)
   - 5.4 [分类管理](#54-分类管理)
   - 5.5 [作品管理](#55-作品管理)
   - 5.6 [音乐/歌曲管理](#56-音乐歌曲管理)
   - 5.7 [模块配置管理](#57-模块配置管理)
   - 5.8 [站点设置](#58-站点设置)
   - 5.9 [文件上传](#59-文件上传)
   - 5.10 [留言管理](#510-留言管理)
   - 5.11 [友链管理](#511-友链管理)
   - 5.12 [操作日志](#512-操作日志)
   - 5.13 [账号设置](#513-账号设置)
6. [数据模型速查（TypeScript 类型参考）](#6-数据模型速查)
7. [错误码速查表](#7-错误码速查表)

---

## 1. 概述

| 项目     | 说明                                |
| -------- | ----------------------------------- |
| 协议     | HTTP/HTTPS                          |
| 请求格式 | JSON（`Content-Type: application/json`） |
| 响应格式 | JSON（见 [统一响应格式](#2-统一响应格式)） |

**基础路径**：

| 环境     | 前端（Vite 代理）   | 后端                            |
| -------- | -------------------- | ------------------------------- |
| 本地开发 | `http://localhost:5173` | `http://localhost:8080`       |
| 生产环境 | `/` (Nginx 指向 dist) | `/api/*` 反向代理到 Spring Boot |

> 开发时，Vite 配置代理将 `/api` 转发到 `http://localhost:8080`，联调无需关注跨域。

---

## 2. 统一响应格式

所有接口均返回以下 JSON 结构：

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

### 分页响应

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [ ... ],
    "total": 100,
    "page": 1,
    "size": 10,
    "pages": 10
  }
}
```

### 错误响应

```json
{
  "code": 400,
  "message": "请求参数 title 不能为空",
  "data": null
}
```

### HTTP 状态码约定

| code | 含义                 | 触发场景                              |
| ---- | -------------------- | ------------------------------------- |
| 200  | 成功                 | 正常请求完成                          |
| 400  | 请求参数错误         | 参数校验失败、业务规则不符合          |
| 401  | 未认证               | Token 缺失、过期或无效                |
| 403  | 无权限               | 非管理员访问后台接口                  |
| 404  | 资源不存在           | 文章/作品/歌曲 ID 未找到              |
| 500  | 服务器内部错误       | 未捕获的异常                          |

---

## 3. 认证方式

**后台管理接口**（除登录外）统一要求 JWT 认证：

- 请求头：`Authorization: Bearer <jwt_token>`
- Token 有效期：24 小时
- 前端存储：`localStorage`（MVP 阶段）

**防暴力破解**：
- 同一用户名连续登录失败 5 次，锁定 15 分钟
- 使用服务器内存 `ConcurrentHashMap` 记录（重启会清空，个人网站可接受）

---

## 4. 前台公开接口

> 以下接口**无需认证**。

### 4.1 获取前台模块配置

返回所有 `enabled = 1` 的模块，按 `sort_order` 升序排列。

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/front/modules`            |
| 认证     | 否                              |

**请求参数**：无

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "moduleKey": "show_about",
      "enabled": 1,
      "sortOrder": 1,
      "title": "关于我",
      "extraConfig": {
        "show_skills": true,
        "show_resume_download": false
      },
      "updatedAt": "2026-05-15 10:30:00"
    },
    {
      "id": 2,
      "moduleKey": "show_blog",
      "enabled": 1,
      "sortOrder": 2,
      "title": "最新文章",
      "extraConfig": {
        "max_items": 4,
        "show_summary": true
      },
      "updatedAt": "2026-05-15 10:30:00"
    },
    {
      "id": 4,
      "moduleKey": "show_music_player",
      "enabled": 1,
      "sortOrder": 3,
      "title": "听听音乐",
      "extraConfig": {
        "auto_play": false,
        "default_volume": 0.6
      },
      "updatedAt": "2026-05-15 10:30:00"
    }
  ]
}
```

**字段说明**：

| 字段        | 类型      | 说明                                        |
| ----------- | --------- | ------------------------------------------- |
| `id`        | number    | 配置记录 ID                                 |
| `moduleKey` | string    | 模块唯一标识（前端映射组件）                |
| `enabled`   | number (0 或 1) | 是否启用（后端传数字，前端需转为 boolean）                                    |
| `sortOrder` | number    | 排序序号，越小越靠前                        |
| `title`     | string    | 模块自定义标题（可空）                      |
| `extraConfig` | string | JSON 扩展配置字符串（后端 Jackson 序列化 `String` 字段），前端需通过 `parseExtraConfig()` 解析为对象 |
| `updatedAt` | string    | 最后更新时间                                |

**模块 key 枚举**：

| module_key            | 对应组件/模块      |
| --------------------- | ------------------ |
| `show_about`          | 关于我             |
| `show_blog`           | 博客/文章列表      |
| `show_projects`       | 作品/项目展示      |
| `show_music_player`   | 音乐播放器         |
| `show_contact`        | 联系我             |
| `show_datetime`       | 实时时钟           |
| `show_friends`        | 友链/推荐          |

> 横幅/头像（F01）和页脚（F08）为固定模块，不通过此接口配置。

---

### 4.2 文章接口

#### 4.2.1 获取文章列表（分页）

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/front/articles`           |
| 认证     | 否                              |

**请求参数**（Query）：

| 参数         | 类型    | 必填 | 默认值 | 说明                       |
| ------------ | ------- | ---- | ------ | -------------------------- |
| `page`       | number  | 否   | `1`    | 页码                       |
| `size`       | number  | 否   | `10`   | 每页条数（最大 20）        |
| `categoryId` | number  | 否   | -      | 按分类筛选                 |
| `tag`        | string  | 否   | -      | 按标签筛选                 |
| `keyword`    | string  | 否   | -      | 标题/摘要模糊搜索          |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "Spring Boot 3 新特性详解",
        "summary": "本文详细介绍 Spring Boot 3 的重要变更和升级指南...",
        "coverImage": "/uploads/images/2026/05/spring-boot3.jpg",
        "categoryId": 2,
        "categoryName": "后端开发",
        "tags": ["Java", "Spring Boot", "技术"],
        "viewCount": 1280,
        "isTop": true,
        "publishedAt": "2026-05-10 14:30:00",
        "createdAt": "2026-05-10 14:00:00"
      }
    ],
    "total": 45,
    "page": 1,
    "size": 10,
    "pages": 5
  }
}
```

#### 4.2.2 获取文章详情

| 项目     | 值                                  |
| -------- | ----------------------------------- |
| 方法     | `GET`                               |
| 路径     | `/api/front/articles/{id}`          |
| 认证     | 否                                  |

**路径参数**：

| 参数 | 类型   | 说明   |
| ---- | ------ | ------ |
| `id` | number | 文章ID |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "Spring Boot 3 新特性详解",
    "summary": "本文详细介绍 Spring Boot 3 的重要变更和升级指南...",
    "content": "## 前言\n\nSpring Boot 3 基于 Spring Framework 6...（Markdown 原文）",
    "coverImage": "/uploads/images/2026/05/spring-boot3.jpg",
    "categoryId": 2,
    "categoryName": "后端开发",
    "tags": ["Java", "Spring Boot", "技术"],
    "viewCount": 1280,
    "isTop": true,
    "publishedAt": "2026-05-10 14:30:00",
    "updatedAt": "2026-05-12 09:15:00",
    "prevArticle": {
      "id": 2,
      "title": "Vue 3 Composition API 最佳实践"
    },
    "nextArticle": null
  }
}
```

> `content` 字段存储 Markdown 原文，前端使用 `marked` + `DOMPurify` 渲染为 HTML。

**错误码**：

| code | message          | 说明             |
| ---- | ---------------- | ---------------- |
| 404  | 文章不存在         | ID 无效或文章已删除 |
| 404  | 文章未发布         | 文章为草稿状态   |

---

### 4.3 作品/项目接口

#### 4.3.1 获取作品列表

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/front/projects`           |
| 认证     | 否                              |

**请求参数**（Query）：

| 参数   | 类型   | 必填 | 默认值 | 说明               |
| ------ | ------ | ---- | ------ | ------------------ |
| `size` | number | 否   | `10`   | 返回条数（最大 50）|

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "个人网站",
      "coverImage": "/uploads/images/2026/05/personal-website.jpg",
      "description": "基于 Vue 3 + Spring Boot 的全栈个人品牌网站",
      "techStack": ["Vue 3", "Spring Boot", "MySQL", "Docker"],
      "projectUrl": "https://www.example.com",
      "sourceUrl": "https://github.com/example/personal-website",
      "sortWeight": 10,
      "createdAt": "2026-05-01 08:00:00"
    }
  ]
}
```

> 仅返回 `enabled = 1` 的作品，按 `sort_weight` 降序排列。

---

### 4.4 音乐接口

#### 4.4.1 获取播放列表

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/front/music/playlist`     |
| 认证     | 否                              |

**请求参数**：无

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "title": "晴天",
      "artist": "周杰伦",
      "coverUrl": "/uploads/images/music/sunny.jpg",
      "audioUrl": "/uploads/music/sunny.mp3",
      "lrcContent": "[00:00.00]晴天 - 周杰伦\n[00:10.00]故事的小黄花\n[00:15.60]从出生那年就飘着\n...",
      "duration": 269,
      "sortOrder": 1
    }
  ]
}
```

> 仅返回 `enabled = 1` 的歌曲，按 `sort_order` 升序排列。

**字段说明**：

| 字段        | 类型   | 说明                                              |
| ----------- | ------ | ------------------------------------------------- |
| `id`        | number | 歌曲 ID                                           |
| `title`     | string | 歌曲名                                            |
| `artist`    | string | 艺术家                                            |
| `coverUrl`  | string | 专辑封面图 URL（可空）                            |
| `audioUrl`  | string | 音频文件 URL（本地路径或外链）                    |
| `lrcContent`| string | LRC 格式歌词文本（可空，前端解析后展示滚动歌词）  |
| `duration`  | number | 时长（秒，可空）                                  |
| `sortOrder` | number | 播放列表排序                                      |

---

### 4.5 留言接口

#### 4.5.1 提交留言

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `POST`                          |
| 路径     | `/api/front/contact`            |
| 认证     | 否                              |

**请求体**（JSON）：

```json
{
  "name": "张三",
  "email": "zhangsan@example.com",
  "content": "你好，想请教一个技术问题..."
}
```

**字段校验**：

| 字段      | 类型   | 必填 | 最大长度 | 说明           |
| --------- | ------ | ---- | -------- | -------------- |
| `name`    | string | 是   | 50       | 联系人姓名     |
| `email`   | string | 是   | 100      | 电子邮箱       |
| `content` | string | 是   | 2000     | 留言内容       |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "留言提交成功，等待审核后展示",
  "data": null
}
```

> 留言提交后状态默认为 `0`（待审核），管理员在后台审核通过后前台展示。

#### 4.5.2 获取已审核留言列表

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/front/contact/messages`   |
| 认证     | 否                              |
| 参数     | `page`（页码，默认 1）、`size`（每页条数，默认 10） |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "name": "访客昵称",
        "content": "留言内容",
        "status": 1,
        "replyContent": "站长回复内容",
        "repliedAt": "2025-01-15 18:30:00",
        "createdAt": "2025-01-15 10:00:00"
      }
    ],
    "total": 25,
    "page": 1,
    "size": 10,
    "pages": 3
  }
}
```

> 仅返回 `status = 1`（已审核通过）的留言，不含邮箱和 IP 地址等敏感信息。

---

### 4.6 站点配置接口

#### 4.6.1 获取站点基础信息

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/front/site-config`        |
| 认证     | 否                              |

**请求参数**：无

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "siteTitle": "我的个人网站",
    "siteDescription": "分享技术与思考",
    "siteKeywords": "个人博客,全栈,Java,Vue",
    "avatarUrl": "/uploads/avatar.png",
    "githubUrl": "https://github.com/yourname",
    "aboutContent": "## 关于我\n\n你好，我是一名全栈工程师...",
    "footerCopyright": "© 2026 我的名字",
    "beianInfo": "京ICP备12345678号"
  }
}
```

> 返回所有 `site_config` 表中的配置项，key 转为 camelCase。

---

### 4.7 友链接口

> ✅ 已实现 (V2.0)

#### 4.7.1 获取友链列表

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/front/friends`            |
| 认证     | 否                              |

**请求参数**：无

> 仅返回 `enabled = 1` 的友链，按 `sort_order` 升序排列。

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "某某的博客",
      "url": "https://example.com",
      "avatar": "/uploads/friends/avatar.jpg",
      "description": "一只全栈程序猿",
      "sortOrder": 1
    }
  ]
}
```

---

## 5. 后台管理接口

> 以下接口**全部需要 JWT 认证**（登录接口除外）。
> 请求头：`Authorization: Bearer <token>`

### 5.1 管理员认证

#### 5.1.1 登录

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `POST`                          |
| 路径     | `/api/admin/login`              |
| 认证     | 否                              |

**请求体**（JSON）：

```json
{
  "username": "admin",
  "password": "your_password"
}
```

| 字段       | 类型   | 必填 | 最大长度 | 说明   |
| ---------- | ------ | ---- | -------- | ------ |
| `username` | string | 是   | 50       | 用户名 |
| `password` | string | 是   | 100      | 密码   |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIs...",
    "username": "admin",
    "avatar": "/uploads/avatar.png",
    "expiresIn": 86400
  }
}
```

**错误码**：

| code | message                | 说明                   |
| ---- | ---------------------- | ---------------------- |
| 400  | 用户名或密码错误         | 凭据不匹配             |
| 400  | 账户已被锁定，请15分钟后重试 | 防暴力破解锁定   |

#### 5.1.2 获取当前管理员信息

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/account`            |
| 认证     | 是                              |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "username": "admin",
    "avatar": "/uploads/avatar.png",
    "lastLoginIp": "192.168.1.1",
    "lastLoginTime": "2026-05-15 08:30:00"
  }
}
```

---

### 5.2 仪表盘

> ✅ 已实现 (V2.0)

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/dashboard`          |
| 认证     | 是                              |

**请求参数**：无

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "articleCount": 45,
    "projectCount": 8,
    "pendingMessageCount": 3,
    "lastLoginTime": "2026-05-15 08:30:00"
  }
}
```

**统计口径**：

| 字段                 | 统计方式                                               |
| -------------------- | ------------------------------------------------------ |
| `articleCount`       | `SELECT COUNT(*) FROM article WHERE status = 1`        |
| `projectCount`       | `SELECT COUNT(*) FROM project WHERE enabled = 1`       |
| `pendingMessageCount`| `SELECT COUNT(*) FROM contact_message WHERE status = 0`|
| `lastLoginTime`      | 管理员最后登录时间                                      |

---

### 5.3 文章管理

#### 5.3.1 获取文章列表（含草稿）

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/articles`           |
| 认证     | 是                              |

**请求参数**（Query）：

| 参数         | 类型    | 必填 | 默认值 | 说明                       |
| ------------ | ------- | ---- | ------ | -------------------------- |
| `page`       | number  | 否   | `1`    | 页码                       |
| `size`       | number  | 否   | `10`   | 每页条数                   |
| `status`     | number  | 否   | -      | 0-草稿，1-已发布（不传查全部） |
| `keyword`    | string  | 否   | -      | 标题/摘要搜索              |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "Spring Boot 3 新特性详解",
        "summary": "本文详细介绍 Spring Boot 3...",
        "coverImage": "/uploads/images/2026/05/spring-boot3.jpg",
        "status": 1,
        "categoryId": 2,
        "categoryName": "后端开发",
        "tags": "Java,Spring Boot,技术",
        "viewCount": 1280,
        "isTop": true,
        "publishedAt": "2026-05-10 14:30:00",
        "createdAt": "2026-05-10 14:00:00",
        "updatedAt": "2026-05-12 09:15:00"
      }
    ],
    "total": 45,
    "page": 1,
    "size": 10,
    "pages": 5
  }
}
```

#### 5.3.2 获取文章详情（编辑用）

| 项目     | 值                                    |
| -------- | ------------------------------------- |
| 方法     | `GET`                                 |
| 路径     | `/api/admin/articles/{id}`            |
| 认证     | 是                                    |

> 响应结构同前台文章详情，但即使草稿也返回。

#### 5.3.3 创建文章

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `POST`                          |
| 路径     | `/api/admin/articles`           |
| 认证     | 是                              |

**请求体**（JSON）：

```json
{
  "title": "Spring Boot 3 新特性详解",
  "summary": "本文详细介绍 Spring Boot 3 的重要变更...",
  "content": "## 前言\n\nSpring Boot 3 基于...",
  "coverImage": "/uploads/images/2026/05/spring-boot3.jpg",
  "status": 0,
  "categoryId": 2,
  "tags": "Java,Spring Boot,技术",
  "isTop": false
}
```

| 字段          | 类型    | 必填 | 最大长度 | 说明                       |
| ------------- | ------- | ---- | -------- | -------------------------- |
| `title`       | string  | 是   | 200      | 文章标题                   |
| `summary`     | string  | 否   | 500      | 摘要                       |
| `content`     | string  | 是   | 不限     | Markdown 内容              |
| `coverImage`  | string  | 否   | 255      | 封面图 URL                 |
| `status`      | number  | 否   | -        | 0-草稿，1-发布（默认 0）   |
| `categoryId`  | number  | 否   | -        | 分类 ID                    |
| `tags`        | string  | 否   | 255      | 标签（逗号分隔）           |
| `isTop`       | boolean | 否   | -        | 是否置顶（默认 false）     |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "文章创建成功",
  "data": { "id": 1 }
}
```

#### 5.3.4 更新文章

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `PUT`                           |
| 路径     | `/api/admin/articles/{id}`      |
| 认证     | 是                              |

> 请求体同创建接口；如果 `status` 从 0 变为 1，自动设置 `publishedAt` 为当前时间。

#### 5.3.5 删除文章

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `DELETE`                        |
| 路径     | `/api/admin/articles/{id}`      |
| 认证     | 是                              |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "文章删除成功",
  "data": null
}
```

---

### 5.4 分类管理

#### 5.4.1 获取所有分类

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/categories`         |
| 认证     | 是                              |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "前端开发",
      "slug": "frontend",
      "sortOrder": 1,
      "articleCount": 12
    },
    {
      "id": 2,
      "name": "后端开发",
      "slug": "backend",
      "sortOrder": 2,
      "articleCount": 20
    }
  ]
}
```

#### 5.4.2 创建分类

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `POST`                          |
| 路径     | `/api/admin/categories`         |
| 认证     | 是                              |

**请求体**（JSON）：

```json
{
  "name": "前端开发",
  "slug": "frontend",
  "sortOrder": 1
}
```

| 字段        | 类型   | 必填 | 最大长度 | 说明                  |
| ----------- | ------ | ---- | -------- | --------------------- |
| `name`      | string | 是   | 50       | 分类名称              |
| `slug`      | string | 是   | 50       | URL 友好别名（英文）  |
| `sortOrder` | number | 否   | -        | 排序（默认 0）        |

> `slug` 必须唯一。

#### 5.4.3 更新分类

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `PUT`                           |
| 路径     | `/api/admin/categories/{id}`    |
| 认证     | 是                              |

> 请求体同创建接口。

#### 5.4.4 删除分类

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `DELETE`                        |
| 路径     | `/api/admin/categories/{id}`    |
| 认证     | 是                              |

> 如果分类下有文章，不允许删除（返回 400）。

---

### 5.5 作品管理

#### 5.5.1 获取作品列表

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/projects`           |
| 认证     | 是                              |

**请求参数**（Query）：

| 参数   | 类型   | 必填 | 默认值 | 说明     |
| ------ | ------ | ---- | ------ | -------- |
| `page` | number | 否   | `1`    | 页码     |
| `size` | number | 否   | `10`   | 每页条数 |

**成功响应**（200）：分页格式，items 结构同前台作品接口，但包含禁用项和 `enabled` 字段。

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "name": "个人网站",
        "coverImage": "/uploads/images/2026/05/personal-website.jpg",
        "description": "基于 Vue 3 + Spring Boot 的全栈个人品牌网站",
        "techStack": "Vue 3,Spring Boot,MySQL,Docker",
        "projectUrl": "https://www.example.com",
        "sourceUrl": "https://github.com/example/personal-website",
        "sortWeight": 10,
        "enabled": 1,
        "createdAt": "2026-05-01 08:00:00"
      }
    ],
    "total": 8,
    "page": 1,
    "size": 10,
    "pages": 1
  }
}
```

#### 5.5.2 获取作品详情

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/projects/{id}`      |
| 认证     | 是                              |

#### 5.5.3 创建作品

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `POST`                          |
| 路径     | `/api/admin/projects`           |
| 认证     | 是                              |

**请求体**（JSON）：

```json
{
  "name": "个人网站",
  "coverImage": "/uploads/images/2026/05/personal-website.jpg",
  "description": "基于 Vue 3 + Spring Boot 的全栈个人品牌网站",
  "techStack": "Vue 3,Spring Boot,MySQL,Docker",
  "projectUrl": "https://www.example.com",
  "sourceUrl": "https://github.com/example/personal-website",
  "sortWeight": 10,
  "enabled": true
}
```

| 字段          | 类型    | 必填 | 最大长度 | 说明                      |
| ------------- | ------- | ---- | -------- | ------------------------- |
| `name`        | string  | 是   | 100      | 项目名称                  |
| `coverImage`  | string  | 否   | 255      | 封面图 URL                |
| `description` | string  | 否   | 不限     | 项目描述                  |
| `techStack`   | string  | 否   | 255      | 技术栈（逗号分隔）        |
| `projectUrl`  | string  | 否   | 255      | 项目演示链接              |
| `sourceUrl`   | string  | 否   | 255      | 源码链接                  |
| `sortWeight`  | number  | 否   | -        | 排序权重（默认 0）        |
| `enabled`     | boolean | 否   | -        | 是否启用（默认 true）     |

#### 5.5.4 更新作品

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `PUT`                           |
| 路径     | `/api/admin/projects/{id}`      |
| 认证     | 是                              |

> 请求体同创建接口。

#### 5.5.5 删除作品

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `DELETE`                        |
| 路径     | `/api/admin/projects/{id}`      |
| 认证     | 是                              |

---

### 5.6 音乐/歌曲管理

> V2.0 实现（V1.5 通过数据库初始数据提供歌曲），此处为完整接口定义。

#### 5.6.1 获取歌曲列表

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/music/songs`        |
| 认证     | 是                              |

**成功响应**（200）：分页格式

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "晴天",
        "artist": "周杰伦",
        "coverUrl": "/uploads/images/music/sunny.jpg",
        "audioUrl": "/uploads/music/sunny.mp3",
        "lrcContent": "[00:00.00]晴天 - 周杰伦\n...",
        "duration": 269,
        "sortOrder": 1,
        "enabled": 1,
        "createdAt": "2026-05-01 08:00:00",
        "updatedAt": "2026-05-10 14:00:00"
      }
    ],
    "total": 5,
    "page": 1,
    "size": 10,
    "pages": 1
  }
}
```

#### 5.6.2 获取歌曲详情

| 项目     | 值                                  |
| -------- | ----------------------------------- |
| 方法     | `GET`                               |
| 路径     | `/api/admin/music/songs/{id}`       |
| 认证     | 是                                  |

#### 5.6.3 添加歌曲

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `POST`                          |
| 路径     | `/api/admin/music/songs`        |
| 认证     | 是                              |

**请求体**（JSON）：

```json
{
  "title": "晴天",
  "artist": "周杰伦",
  "coverUrl": "/uploads/images/music/sunny.jpg",
  "audioUrl": "/uploads/music/sunny.mp3",
  "lrcContent": "[00:00.00]晴天 - 周杰伦\n[00:10.00]故事的小黄花\n...",
  "duration": 269,
  "sortOrder": 1,
  "enabled": true
}
```

| 字段         | 类型    | 必填 | 最大长度 | 说明                    |
| ------------ | ------- | ---- | -------- | ----------------------- |
| `title`      | string  | 是   | 100      | 歌曲名                  |
| `artist`     | string  | 否   | 100      | 艺术家                  |
| `coverUrl`   | string  | 否   | 255      | 专辑封面 URL            |
| `audioUrl`   | string  | 是   | 255      | 音频文件 URL            |
| `lrcContent` | string  | 否   | 不限     | LRC 格式歌词文本        |
| `duration`   | number  | 否   | -        | 时长（秒）              |
| `sortOrder`  | number  | 否   | -        | 播放列表排序（默认 0）  |
| `enabled`    | boolean | 否   | -        | 是否启用（默认 true）   |

#### 5.6.4 更新歌曲

| 项目     | 值                                  |
| -------- | ----------------------------------- |
| 方法     | `PUT`                               |
| 路径     | `/api/admin/music/songs/{id}`       |
| 认证     | 是                                  |

> 请求体同添加接口。

#### 5.6.5 删除歌曲

| 项目     | 值                                  |
| -------- | ----------------------------------- |
| 方法     | `DELETE`                            |
| 路径     | `/api/admin/music/songs/{id}`       |
| 认证     | 是                                  |

---

### 5.7 模块配置管理

#### 5.7.1 获取所有模块配置（含禁用）

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/modules`            |
| 认证     | 是                              |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "moduleKey": "show_about",
      "enabled": 1,
      "sortOrder": 1,
      "title": "关于我",
      "extraConfig": {
        "show_skills": true,
        "show_resume_download": false
      },
      "updatedAt": "2026-05-15 10:30:00"
    }
  ]
}
```

> 返回**所有**模块（含禁用的），按 `sort_order` 排序。`enabled` 字段为数字类型（1=启用, 0=禁用），前端使用时需转为 boolean。

#### 5.7.2 更新单个模块配置

| 项目     | 值                                      |
| -------- | --------------------------------------- |
| 方法     | `PUT`                                   |
| 路径     | `/api/admin/modules/{moduleKey}`        |
| 认证     | 是                                      |

**路径参数**：

| 参数        | 类型   | 说明                                  |
| ----------- | ------ | ------------------------------------- |
| `moduleKey` | string | 模块标识（如 `show_about`、`show_blog`） |

**请求体**（全部字段可选，按需传）：

```json
{
  "enabled": true,
  "sortOrder": 2,
  "title": "最新文章",
  "extraConfig": {
    "max_items": 6,
    "show_summary": true
  }
}
```

| 字段          | 类型          | 必填 | 说明                  |
| ------------- | ------------- | ---- | --------------------- |
| `enabled`     | boolean       | 否   | 是否启用              |
| `sortOrder`   | number        | 否   | 排序序号              |
| `title`       | string (100)  | 否   | 模块自定义标题        |
| `extraConfig` | object        | 否   | JSON 扩展配置（会全量替换） |

**extraConfig 各模块可选字段参考**：

| module_key            | extraConfig 字段                                    | 说明               |
| --------------------- | --------------------------------------------------- | ------------------ |
| `show_blog`           | `max_items` (number), `show_summary` (boolean)      | 显示条数、摘要开关 |
| `show_projects`       | `max_items` (number)                                | 显示条数           |
| `show_music_player`   | `auto_play` (boolean), `default_volume` (0.0~1.0)   | 自动播放、默认音量 |
| `show_datetime`       | `format` (string)                                   | 时间格式           |
| `show_about`          | `show_skills` (boolean), `show_resume_download` (boolean) | 技能展示、简历下载 |

#### 5.7.3 批量更新模块排序

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `PUT`                           |
| 路径     | `/api/admin/modules/sort`       |
| 认证     | 是                              |

**请求体**（JSON）：

```json
{
  "orders": [
    { "moduleKey": "show_about", "sortOrder": 1 },
    { "moduleKey": "show_blog", "sortOrder": 2 },
    { "moduleKey": "show_music_player", "sortOrder": 3 }
  ]
}
```

| 字段        | 类型   | 必填 | 说明     |
| ----------- | ------ | ---- | -------- |
| `moduleKey` | string | 是   | 模块标识 |
| `sortOrder` | number | 是   | 排序序号 |

---

### 5.8 站点设置

#### 5.8.1 获取所有站点配置

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/site-config`        |
| 认证     | 是                              |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "site_title": "我的个人网站",
    "site_description": "分享技术与思考",
    "site_keywords": "个人博客,全栈,Java,Vue",
    "avatar_url": "/uploads/avatar.png",
    "github_url": "https://github.com/yourname",
    "about_content": "## 关于我\n\n...",
    "footer_copyright": "© 2026 我的名字",
    "beian_info": ""
  }
}
```

> key 使用原始下划线格式（与数据库一致），方便前端按 key 取值。

#### 5.8.2 更新站点配置（批量）

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `PUT`                           |
| 路径     | `/api/admin/site-config`        |
| 认证     | 是                              |

**请求体**（JSON，按需传需要更新的 key）：

```json
{
  "site_title": "我的个人网站",
  "site_description": "分享技术与思考",
  "about_content": "## 关于我\n\n你好，我是一名全栈工程师..."
}
```

> 仅更新传入的 key，未传入的保持不变。

---

### 5.9 文件上传

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `POST`                          |
| 路径     | `/api/admin/upload`             |
| Content-Type | `multipart/form-data`       |
| 认证     | 是                              |

**表单字段**：

| 字段   | 类型 | 必填 | 说明                                       |
| ------ | ---- | ---- | ------------------------------------------ |
| `file` | File | 是   | 文件对象                                   |
| `type` | string | 否 | `image` 或 `music`，默认 `image`           |

**上传限制**：

| 类型        | 允许扩展名              | 最大大小 |
| ----------- | ----------------------- | -------- |
| 图片        | `.jpg`, `.jpeg`, `.png`, `.webp` | 5 MB  |
| 音频        | `.mp3`, `.mp4`, `.flac` | 100 MB   |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "url": "/uploads/images/2026/05/abc123.jpg",
    "fileName": "abc123.jpg",
    "fileSize": 245760,
    "fileType": "image/jpeg"
  }
}
```

**错误码**：

| code | message            | 说明             |
| ---- | ------------------ | ---------------- |
| 400  | 不支持的文件格式     | 扩展名不在允许范围 |
| 400  | 文件大小超过限制     | 超过 5MB/100MB    |
| 400  | 文件不能为空         | 未选择文件       |

---

### 5.10 留言管理

#### 5.10.1 获取留言列表

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/messages`           |
| 认证     | 是                              |

**请求参数**（Query）：

| 参数     | 类型   | 必填 | 默认值 | 说明                                     |
| -------- | ------ | ---- | ------ | ---------------------------------------- |
| `page`   | number | 否   | `1`    | 页码                                     |
| `size`   | number | 否   | `10`   | 每页条数                                 |
| `status` | number | 否   | -      | 0-待审核，1-已通过，2-已拒绝（不传查全部）|

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "name": "张三",
        "email": "zhangsan@example.com",
        "content": "你好，想请教一个技术问题...",
        "status": 0,
        "replyContent": null,
        "repliedAt": null,
        "createdAt": "2026-05-15 08:30:00"
      }
    ],
    "total": 10,
    "page": 1,
    "size": 10,
    "pages": 1
  }
}
```

#### 5.10.2 审核留言

| 项目     | 值                                      |
| -------- | --------------------------------------- |
| 方法     | `PUT`                                   |
| 路径     | `/api/admin/messages/{id}/review`       |
| 认证     | 是                                      |

**请求体**（JSON）：

```json
{
  "status": 1,
  "replyContent": "感谢你的留言！关于这个问题..."
}
```

| 字段           | 类型   | 必填 | 说明                              |
| -------------- | ------ | ---- | --------------------------------- |
| `status`       | number | 是   | 1-审核通过，2-拒绝                |
| `replyContent` | string | 否   | 回复内容（可选，审批通过时可用）  |

#### 5.10.3 删除留言

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `DELETE`                        |
| 路径     | `/api/admin/messages/{id}`      |
| 认证     | 是                              |

---

### 5.11 友链管理

> ✅ 已实现 (V2.0)

#### 5.11.1 获取友链列表（管理端）

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/friends`            |
| 认证     | 是                              |
| 参数     | `page`（页码，默认 1）、`size`（每页条数，默认 10） |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "name": "示例博客",
        "url": "https://example.com",
        "avatar": "https://example.com/avatar.png",
        "description": "一个很棒的博客",
        "sortOrder": 0,
        "enabled": 1,
        "createdAt": "2025-01-15 10:00:00",
        "updatedAt": "2025-01-15 10:00:00"
      }
    ],
    "total": 3,
    "page": 1,
    "size": 10,
    "pages": 1
  }
}
```

#### 5.11.2 创建友链

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `POST`                          |
| 路径     | `/api/admin/friends`            |
| 认证     | 是                              |

**请求体（JSON）**

```json
{
  "name": "示例博客",
  "url": "https://example.com",
  "avatar": "https://example.com/avatar.png",
  "description": "一个很棒的博客",
  "sortOrder": 0,
  "enabled": 1
}
```

| 参数          | 类型     | 必填 | 说明                      |
| ------------- | -------- | ---- | ------------------------- |
| name          | string   | 是   | 友链名称                  |
| url           | string   | 是   | 友链 URL（需合法格式）     |
| avatar        | string   | 否   | 头像 URL                  |
| description   | string   | 否   | 友链描述，最长 500 字符    |
| sortOrder     | number   | 否   | 排序权重，默认 0          |
| enabled       | number   | 否   | 是否启用 0/1，默认 1      |

#### 5.11.3 更新友链

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `PUT`                           |
| 路径     | `/api/admin/friends/{id}`       |
| 认证     | 是                              |

请求体格式同 `POST`。

#### 5.11.4 删除友链

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `DELETE`                        |
| 路径     | `/api/admin/friends/{id}`       |
| 认证     | 是                              |

---

### 5.12 操作日志

> ✅ 已实现 (V2.0)

#### 5.12.1 获取操作日志列表

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/logs`               |
| 认证     | 是                              |

**请求参数**（Query）：

| 参数       | 类型   | 必填 | 默认值 | 说明                           |
| ---------- | ------ | ---- | ------ | ------------------------------ |
| `page`     | number | 否   | `1`    | 页码                           |
| `size`     | number | 否   | `20`   | 每页条数                       |
| `operation`| string | 否   | -      | 操作类型筛选                   |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "adminUserId": 1,
        "adminUsername": "admin",
        "operation": "DELETE_ARTICLE",
        "detail": "{\"articleId\": 1, \"title\": \"xxx\"}",
        "ipAddress": "192.168.1.1",
        "createdAt": "2026-05-17 08:30:00"
      }
    ],
    "total": 50,
    "page": 1,
    "size": 20,
    "pages": 3
  }
}
```

**操作类型枚举**：

| operation        | 说明           | NTag 颜色 |
| ---------------- | -------------- | --------- |
| `DELETE_ARTICLE` | 删除文章       | error     |
| `DELETE_PROJECT` | 删除作品       | error     |
| `DELETE_MUSIC`   | 删除歌曲       | error     |
| `DELETE_MESSAGE` | 删除留言       | error     |
| `DELETE_FRIEND`  | 删除友链       | error     |
| `UPDATE_MODULE`  | 模块开关/配置  | warning   |

**日志自动记录机制**：通过 `utils/LogUtils.java` 静态方法 `record(operation, detail, request)` 在 Controller 关键操作中自动写入 `operation_log` 表。从 SecurityContextHolder 获取当前管理员，从 request 获取客户端 IP。

---

### 5.13 账号设置

> V2.0+ 新增功能

#### 5.13.1 获取当前管理员账号信息

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `GET`                           |
| 路径     | `/api/admin/account`            |
| 认证     | 是                              |

**请求参数**：无

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "avatar": "/uploads/avatar.png",
    "lastLoginIp": "192.168.1.1",
    "lastLoginTime": "2026-05-17 08:30:00",
    "createdAt": "2026-05-01 00:00:00"
  }
}
```

#### 5.13.2 修改管理员用户名

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `PUT`                           |
| 路径     | `/api/admin/account/username`   |
| 认证     | 是                              |

**请求体**（JSON）：

```json
{
  "newUsername": "newadmin"
}
```

| 字段          | 类型   | 必填 | 说明           |
| ------------- | ------ | ---- | -------------- |
| `newUsername` | string | 是   | 新用户名（3-50 字符） |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "用户名修改成功，请重新登录",
  "data": null
}
```

#### 5.13.3 修改管理员密码

| 项目     | 值                              |
| -------- | ------------------------------- |
| 方法     | `PUT`                           |
| 路径     | `/api/admin/account/password`   |
| 认证     | 是                              |

**请求体**（JSON）：

```json
{
  "oldPassword": "old_password",
  "newPassword": "new_password"
}
```

| 字段          | 类型   | 必填 | 说明           |
| ------------- | ------ | ---- | -------------- |
| `oldPassword` | string | 是   | 当前密码       |
| `newPassword` | string | 是   | 新密码（≥8 字符，需含字母+数字） |

**成功响应**（200）：

```json
{
  "code": 200,
  "message": "密码修改成功，请重新登录",
  "data": null
}
```

**错误码**：

| code | message          | 说明             |
| ---- | ---------------- | ---------------- |
| 400  | 当前密码错误     | 旧密码不匹配     |
| 400  | 新密码不能为空   | 新密码未提供     |

---

## 6. 数据模型速查

> 以下为前端 TypeScript 类型定义参考，与后端 JSON 字段一一对应（camelCase）。

```typescript
// ==================== 通用 ====================
interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

interface PageData<T> {
  records: T[];
  total: number;
  page: number;
  size: number;
  pages: number;
}

// ==================== 前台模块配置 ====================
interface FrontendModuleConfig {
  id: number;
  moduleKey: string;
  enabled: number;                   // 后端传 0 或 1，前端使用时转为 boolean
  sortOrder: number;
  title: string | null;
  extraConfig: string;               // ⚠️ 后端返回 JSON 字符串，前端使用前需调用 parseExtraConfig()
  updatedAt: string;
}

// ==================== 文章 ====================
interface ArticleSummary {
  id: number;
  title: string;
  summary: string | null;
  coverImage: string | null;
  categoryId: number | null;
  categoryName: string | null;
  tags: string[];
  viewCount: number;
  isTop: boolean;
  publishedAt: string | null;
  createdAt: string;
}

interface ArticleDetail extends ArticleSummary {
  content: string;               // Markdown 原文
  updatedAt: string;
  prevArticle: { id: number; title: string } | null;
  nextArticle: { id: number; title: string } | null;
}

interface ArticleAdminItem extends ArticleSummary {
  status: number;                // 0-草稿 1-已发布
  updatedAt: string;
}

interface ArticleForm {
  title: string;
  summary?: string;
  content: string;
  coverImage?: string;
  status?: number;
  categoryId?: number;
  tags?: string;
  isTop?: boolean;
}

// ==================== 分类 ====================
interface Category {
  id: number;
  name: string;
  slug: string;
  sortOrder: number;
  articleCount?: number;
  createdAt?: string;
}

interface CategoryForm {
  name: string;
  slug: string;
  sortOrder?: number;
}

// ==================== 作品 ====================
interface Project {
  id: number;
  name: string;
  coverImage: string | null;
  description: string | null;
  techStack: string | null;          // 数据库存储为逗号分隔字符串，前端展示时需 split
  projectUrl: string | null;
  sourceUrl: string | null;
  sortWeight: number;
  enabled: boolean;
  createdAt: string;
  updatedAt: string;
}

interface ProjectForm {
  name: string;
  coverImage?: string;
  description?: string;
  techStack?: string;
  projectUrl?: string;
  sourceUrl?: string;
  sortWeight?: number;
  enabled?: boolean;
}

// ==================== 音乐 ====================
interface MusicSong {
  id: number;
  title: string;
  artist: string | null;
  coverUrl: string | null;
  audioUrl: string;
  lrcContent: string | null;
  duration: number | null;
  sortOrder: number;
  enabled?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

interface MusicSongForm {
  title: string;
  artist?: string;
  coverUrl?: string;
  audioUrl: string;
  lrcContent?: string;
  duration?: number;
  sortOrder?: number;
  enabled?: boolean;
}

// ==================== 站点配置 ====================
interface SiteConfig {
  site_title: string;
  site_description: string;
  site_keywords: string;
  avatar_url: string;
  github_url: string;
  about_content: string;
  footer_copyright: string;
  beian_info: string;
}

// ==================== 留言 ====================
interface ContactForm {
  name: string;
  email: string;
  content: string;
}

interface ContactMessage {
  id: number;
  name: string;
  email: string;
  content: string;
  status: number;
  replyContent: string | null;
  repliedAt: string | null;
  createdAt: string;
}

interface MessageReviewForm {
  status: number;                // 1-通过 2-拒绝
  replyContent?: string;
}

// ==================== 仪表盘 (V2.0) ====================
interface DashboardData {
  articleCount: number;
  projectCount: number;
  pendingMessageCount: number;
  lastLoginTime: string | null;
}

// ==================== 操作日志 (V2.0) ====================
interface OperationLog {
  id: number;
  adminUserId: number;
  adminUsername: string;
  operation: string;
  detail: string;
  ipAddress: string;
  createdAt: string;
}

// ==================== 友链 (V2.0) ====================
interface Friend {
  id: number;
  name: string;
  url: string;
  avatar: string | null;
  description: string | null;
  sortOrder: number;
  enabled: number;               // 后端传 0 或 1
  createdAt: string;
  updatedAt: string;
}

interface FriendForm {
  name: string;
  url: string;
  avatar?: string;
  description?: string;
  sortOrder?: number;
  enabled?: boolean;
}

// ==================== 认证 ====================
interface LoginForm {
  username: string;
  password: string;
}

interface LoginResponse {
  token: string;
  username: string;
  avatar: string | null;
  expiresIn: number;
}

interface AdminUser {
  username: string;
  avatar: string | null;
  lastLoginIp: string | null;
  lastLoginTime: string | null;
}

// ==================== 账号设置 (V2.0+) ====================
interface AccountInfo {
  id: number;
  username: string;
  avatar: string | null;
  lastLoginIp: string | null;
  lastLoginTime: string | null;
  createdAt: string | null;
}

// ==================== 模块排序 ====================
interface ModuleSortOrder {
  moduleKey: string;
  sortOrder: number;
}

interface ModuleSortForm {
  orders: ModuleSortOrder[];
}

// ==================== 文件上传 ====================
interface FileUploadResult {
  url: string;
  fileName: string;
  fileSize: number;
  fileType: string;
}
```

---

## 7. 错误码速查表

| code | message                        | 触发条件                             |
| ---- | ------------------------------ | ------------------------------------ |
| 400  | 用户名或密码错误                 | 登录凭据不匹配                       |
| 400  | 账户已被锁定，请15分钟后重试      | 5 次登录失败锁定                     |
| 400  | 请求参数 xxx 不能为空             | 参数校验失败                         |
| 400  | slug 已存在                      | 分类 slug 重复                       |
| 400  | 该分类下存在文章，无法删除        | 删除非空分类                         |
| 400  | 不支持的文件格式                 | 上传文件扩展名非法                   |
| 400  | 文件大小超过限制                 | 上传文件过大                         |
| 400  | 文件不能为空                     | 未选择文件                           |
| 401  | Token 无效或已过期               | JWT 验证失败                         |
| 403  | 无权限访问                       | 非管理员访问后台                     |
| 404  | 文章不存在                       | 文章 ID 无效                         |
| 404  | 分类不存在                       | 分类 ID 无效                         |
| 404  | 作品不存在                       | 作品 ID 无效                         |
| 404  | 歌曲不存在                       | 歌曲 ID 无效                         |
| 404  | 模块配置不存在                   | moduleKey 无效                       |
| 404  | 留言不存在                       | 留言 ID 无效                         |
| 404  | 友链不存在                       | 友链 ID 无效                         |
| 500  | 服务器内部错误                   | 未捕获异常                           |

---

**文档结束**

> 前后端开发时，请严格按照本文档的字段命名（camelCase）、请求/响应结构进行对接。
> 如有接口变更，需同步更新本文档版本号与变更说明。
