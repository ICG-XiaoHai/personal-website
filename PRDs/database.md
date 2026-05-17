```markdown
# 数据库完整 DDL – 个人网站（天蓝色·朴素动效版）

基于 PRD V2.1 设计，包含以下核心表：
- `frontend_module_config` – 前台模块配置
- `article` – 文章
- `category` – 文章分类（可选，增强）
- `project` – 作品/项目
- `music_song` – 音乐播放列表
- `site_config` – 站点基础配置（键值对）
- `admin_user` – 管理员账号
- `contact_message` – 留言/联系消息（支持审核）
- `operation_log` – 操作日志（V2.0 已实现）
- `friend` – 友链管理（V2.0 新增，✅ 已创建）

字符集：utf8mb4，排序规则：utf8mb4_unicode_ci

---

## 1. 前台模块配置表

```sql
CREATE TABLE `frontend_module_config` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `module_key` varchar(50) NOT NULL COMMENT '模块唯一标识，如 show_about, show_blog, show_music_player',
  `enabled` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用 0-禁用 1-启用',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '前台显示排序，数值越小越靠前',
  `title` varchar(100) DEFAULT NULL COMMENT '模块自定义标题',
  `extra_config` json DEFAULT NULL COMMENT '扩展配置 JSON，如 {"max_items":4, "show_summary":true}',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_module_key` (`module_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='前台模块配置表';
```

---

## 2. 文章分类表

```sql
CREATE TABLE `category` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `slug` varchar(50) NOT NULL COMMENT 'URL友好别名',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章分类表';
```

---

## 3. 文章表

```sql
CREATE TABLE `article` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `title` varchar(200) NOT NULL COMMENT '文章标题',
  `summary` varchar(500) DEFAULT NULL COMMENT '摘要',
  `content` longtext NOT NULL COMMENT 'Markdown 或 HTML 内容',
  `cover_image` varchar(255) DEFAULT NULL COMMENT '封面图URL',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态 0-草稿 1-已发布',
  `category_id` int DEFAULT NULL COMMENT '所属分类ID',
  `tags` varchar(255) DEFAULT NULL COMMENT '标签，逗号分隔',
  `view_count` int NOT NULL DEFAULT '0' COMMENT '阅读次数',
  `is_top` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否置顶 0-否 1-是',
  `published_at` datetime DEFAULT NULL COMMENT '发布时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_status_published` (`status`, `published_at`),
  KEY `idx_category_id` (`category_id`),
  CONSTRAINT `fk_article_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章表';
```

---

## 4. 作品/项目表

```sql
CREATE TABLE `project` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '项目ID',
  `name` varchar(100) NOT NULL COMMENT '项目名称',
  `cover_image` varchar(255) DEFAULT NULL COMMENT '封面图URL',
  `description` text COMMENT '项目描述',
  `tech_stack` varchar(255) DEFAULT NULL COMMENT '技术栈，逗号分隔',
  `project_url` varchar(255) DEFAULT NULL COMMENT '项目演示链接',
  `source_url` varchar(255) DEFAULT NULL COMMENT '源码链接（GitHub等）',
  `sort_weight` int NOT NULL DEFAULT '0' COMMENT '排序权重，越大越靠前',
  `enabled` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用 0-禁用 1-启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作品/项目表';
```

---

## 5. 音乐歌曲表

```sql
CREATE TABLE `music_song` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '歌曲ID',
  `title` varchar(100) NOT NULL COMMENT '歌曲名',
  `artist` varchar(100) DEFAULT NULL COMMENT '艺术家',
  `cover_url` varchar(255) DEFAULT NULL COMMENT '专辑封面URL',
  `audio_url` varchar(255) NOT NULL COMMENT '音频文件URL（本地路径或外链）',
  `lrc_content` text COMMENT 'LRC格式歌词文本',
  `duration` int DEFAULT NULL COMMENT '时长（秒）',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '播放列表排序',
  `enabled` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用 0-禁用 1-启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='音乐歌曲表';
```

---

## 6. 站点配置表（键值对）

```sql
CREATE TABLE `site_config` (
  `config_key` varchar(50) NOT NULL COMMENT '配置键',
  `config_value` text COMMENT '配置值',
  `description` varchar(200) DEFAULT NULL COMMENT '说明',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站点配置表';

-- 初始化默认配置
INSERT INTO `site_config` (`config_key`, `config_value`, `description`) VALUES
('site_title', '我的个人网站', '站点标题'),
('site_description', '分享技术与思考', 'SEO描述'),
('site_keywords', '个人博客,全栈,Java,Vue', 'SEO关键词'),
('avatar_url', '/uploads/avatar.png', '头像图片URL'),
('github_url', 'https://github.com/yourname', 'GitHub链接'),
('about_content', '## 关于我\n\n你好，我是一名全栈工程师...', '关于我页面内容（Markdown）'),
('footer_copyright', '© 2026 我的名字', '页脚版权信息'),
('beian_info', '', 'ICP备案号');
```

---

## 7. 管理员表

```sql
CREATE TABLE `admin_user` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password_hash` varchar(255) NOT NULL COMMENT 'bcrypt哈希密码',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `last_login_ip` varchar(45) DEFAULT NULL COMMENT '最后登录IP',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- 初始化管理员（默认密码 admin123 的 bcrypt 哈希）
INSERT INTO `admin_user` (`username`, `password_hash`) VALUES
('admin', '$2b$10$HXBQDvcv6k/s9ZiTfsnOWeNlEkqV4515lh2DYExH1nVlOCt8M9lDe');
```
---

## 8. 留言/联系消息表

```sql
CREATE TABLE `contact_message` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '留言ID',
  `name` varchar(50) NOT NULL COMMENT '联系人姓名',
  `email` varchar(100) NOT NULL COMMENT '电子邮箱',
  `content` text NOT NULL COMMENT '留言内容',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态 0-待审核 1-已通过 2-已拒绝',
  `reply_content` text COMMENT '回复内容',
  `replied_at` datetime DEFAULT NULL COMMENT '回复时间',
  `ip_address` varchar(45) DEFAULT NULL COMMENT '留言IP',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_status_created` (`status`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='留言消息表';
```

---

## 9. 操作日志表（V2.0 已实现）

```sql
CREATE TABLE `operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `admin_user_id` int NOT NULL COMMENT '操作管理员ID',
  `operation` varchar(50) NOT NULL COMMENT '操作类型（如 DELETE_ARTICLE, UPDATE_MODULE）',
  `detail` text COMMENT '操作详情 JSON',
  `ip_address` varchar(45) DEFAULT NULL COMMENT '操作IP',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_admin_user_id` (`admin_user_id`),
  KEY `idx_created_at` (`created_at`),
  CONSTRAINT `fk_oplog_admin` FOREIGN KEY (`admin_user_id`) REFERENCES `admin_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';
```

---

## 10. 友链表（V2.0 新增）

```sql
CREATE TABLE `friend` (
  `id`          int          NOT NULL AUTO_INCREMENT COMMENT '友链ID',
  `name`        varchar(100) NOT NULL                COMMENT '友链名称',
  `url`         varchar(255) NOT NULL                COMMENT '链接地址',
  `avatar`      varchar(255) DEFAULT NULL            COMMENT '头像URL',
  `description` varchar(500) DEFAULT NULL            COMMENT '描述',
  `sort_order`  int          NOT NULL DEFAULT '0'    COMMENT '排序',
  `enabled`     tinyint(1)   NOT NULL DEFAULT '1'    COMMENT '是否启用 0-禁用 1-启用',
  `created_at`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='友链表';
```

**说明**：
- 前台接口仅返回 `enabled = 1` 的记录，管理员后台可查看全部。
- 前台按 `sort_order ASC` 排序展示。
- `avatar` 为可选字段，不传时前端使用默认头像占位。
- `description` 最长 500 字符，用于卡片式介绍。

---

## 建表顺序建议（关系依赖）

1. `category`（无外键）
2. `article`（依赖 category）
3. 其余无外键约束或简单外键的表：`frontend_module_config`, `project`, `music_song`, `site_config`, `admin_user`
4. `contact_message`（无外键）
5. `operation_log`（依赖 admin_user）
6. `friend`（无外键，V2.0 新增）

执行时请注意外键约束顺序。

---

## 索引优化说明

- 对 `article` 表的 `(status, published_at)` 建立联合索引，加速前台已发布文章列表查询。
- 对 `contact_message` 表的 `(status, created_at)` 建立索引，加速后台待审核留言查询。
- 对 `project` 表的 `enabled` 字段可考虑单列索引，但数据量小可省略。
- 所有外键字段均已添加索引（MySQL 自动为外键列建索引）。

---

**文档结束**  
```