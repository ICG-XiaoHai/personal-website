-- ============================================================
-- 个人网站 - 数据库初始化脚本
-- 基于 PRD V2.1 + database.md V1.0
-- 字符集：utf8mb4 | 排序规则：utf8mb4_unicode_ci
-- 引擎：InnoDB
-- ============================================================

-- 创建数据库（如已存在则跳过）
CREATE DATABASE IF NOT EXISTS `personal_website`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `personal_website`;

-- ============================================================
-- 建表顺序说明（按外键依赖关系）：
--   1. category（无外键）
--   2. article（依赖 category）
--   3. frontend_module_config（无外键）
--   4. project（无外键）
--   5. music_song（无外键）
--   6. site_config（无外键）
--   7. admin_user（无外键）
--   8. contact_message（无外键）
--   9. operation_log（依赖 admin_user）
--  10. friend（无外键）
-- ============================================================

-- ============================================================
-- 1. 文章分类表
-- ============================================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id`         int          NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name`       varchar(50)  NOT NULL                COMMENT '分类名称',
  `slug`       varchar(50)  NOT NULL                COMMENT 'URL友好别名',
  `sort_order` int          NOT NULL DEFAULT '0'    COMMENT '排序',
  `created_at` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章分类表';

-- ============================================================
-- 2. 文章表
-- ============================================================
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article` (
  `id`           int          NOT NULL AUTO_INCREMENT  COMMENT '文章ID',
  `title`        varchar(200) NOT NULL                 COMMENT '文章标题',
  `summary`      varchar(500) DEFAULT NULL             COMMENT '摘要',
  `content`      longtext     NOT NULL                 COMMENT 'Markdown 或 HTML 内容',
  `cover_image`  varchar(255) DEFAULT NULL             COMMENT '封面图URL',
  `status`       tinyint      NOT NULL DEFAULT '0'     COMMENT '状态 0-草稿 1-已发布',
  `category_id`  int          DEFAULT NULL             COMMENT '所属分类ID',
  `tags`         varchar(255) DEFAULT NULL             COMMENT '标签，逗号分隔',
  `view_count`   int          NOT NULL DEFAULT '0'     COMMENT '阅读次数',
  `is_top`       tinyint(1)   NOT NULL DEFAULT '0'     COMMENT '是否置顶 0-否 1-是',
  `published_at` datetime     DEFAULT NULL             COMMENT '发布时间',
  `created_at`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_status_published` (`status`, `published_at`),
  KEY `idx_category_id` (`category_id`),
  CONSTRAINT `fk_article_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章表';

-- ============================================================
-- 3. 前台模块配置表
-- ============================================================
DROP TABLE IF EXISTS `frontend_module_config`;
CREATE TABLE `frontend_module_config` (
  `id`           int          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
  `module_key`   varchar(50)  NOT NULL                 COMMENT '模块唯一标识，如 show_about, show_blog, show_music_player',
  `enabled`      tinyint(1)   NOT NULL DEFAULT '1'     COMMENT '是否启用 0-禁用 1-启用',
  `sort_order`   int          NOT NULL DEFAULT '0'     COMMENT '前台显示排序，数值越小越靠前',
  `title`        varchar(100) DEFAULT NULL             COMMENT '模块自定义标题',
  `extra_config` json         DEFAULT NULL             COMMENT '扩展配置 JSON，如 {"max_items":4, "show_summary":true}',
  `updated_at`   timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_module_key` (`module_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='前台模块配置表';

-- ============================================================
-- 4. 作品/项目表
-- ============================================================
DROP TABLE IF EXISTS `project`;
CREATE TABLE `project` (
  `id`           int          NOT NULL AUTO_INCREMENT  COMMENT '项目ID',
  `name`         varchar(100) NOT NULL                 COMMENT '项目名称',
  `cover_image`  varchar(255) DEFAULT NULL             COMMENT '封面图URL',
  `description`  text         DEFAULT NULL             COMMENT '项目描述',
  `tech_stack`   varchar(255) DEFAULT NULL             COMMENT '技术栈，逗号分隔',
  `project_url`  varchar(255) DEFAULT NULL             COMMENT '项目演示链接',
  `source_url`   varchar(255) DEFAULT NULL             COMMENT '源码链接（GitHub等）',
  `sort_weight`  int          NOT NULL DEFAULT '0'     COMMENT '排序权重，越大越靠前',
  `enabled`      tinyint(1)   NOT NULL DEFAULT '1'     COMMENT '是否启用 0-禁用 1-启用',
  `created_at`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作品/项目表';

-- ============================================================
-- 5. 音乐歌曲表
-- ============================================================
DROP TABLE IF EXISTS `music_song`;
CREATE TABLE `music_song` (
  `id`           int          NOT NULL AUTO_INCREMENT  COMMENT '歌曲ID',
  `title`        varchar(100) NOT NULL                 COMMENT '歌曲名',
  `artist`       varchar(100) DEFAULT NULL             COMMENT '艺术家',
  `cover_url`    varchar(255) DEFAULT NULL             COMMENT '专辑封面URL',
  `audio_url`    varchar(255) NOT NULL                 COMMENT '音频文件URL（本地路径或外链）',
  `lrc_content`  text         DEFAULT NULL             COMMENT 'LRC格式歌词文本',
  `duration`     int          DEFAULT NULL             COMMENT '时长（秒）',
  `sort_order`   int          NOT NULL DEFAULT '0'     COMMENT '播放列表排序',
  `enabled`      tinyint(1)   NOT NULL DEFAULT '1'     COMMENT '是否启用 0-禁用 1-启用',
  `created_at`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='音乐歌曲表';

-- ============================================================
-- 6. 站点配置表（键值对）
-- ============================================================
DROP TABLE IF EXISTS `site_config`;
CREATE TABLE `site_config` (
  `config_key`   varchar(50)  NOT NULL COMMENT '配置键',
  `config_value` text         DEFAULT NULL COMMENT '配置值',
  `description`  varchar(200) DEFAULT NULL COMMENT '说明',
  `updated_at`   timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站点配置表';

-- ============================================================
-- 7. 管理员表
-- ============================================================
DROP TABLE IF EXISTS `admin_user`;
CREATE TABLE `admin_user` (
  `id`              int          NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `username`        varchar(50)  NOT NULL                COMMENT '用户名',
  `password_hash`   varchar(255) NOT NULL                COMMENT 'bcrypt哈希密码',
  `avatar`          varchar(255) DEFAULT NULL            COMMENT '头像URL',
  `last_login_ip`   varchar(45)  DEFAULT NULL            COMMENT '最后登录IP',
  `last_login_time` datetime     DEFAULT NULL            COMMENT '最后登录时间',
  `created_at`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- ============================================================
-- 8. 留言/联系消息表
-- ============================================================
DROP TABLE IF EXISTS `contact_message`;
CREATE TABLE `contact_message` (
  `id`            int          NOT NULL AUTO_INCREMENT COMMENT '留言ID',
  `name`          varchar(50)  NOT NULL                COMMENT '联系人姓名',
  `email`         varchar(100) NOT NULL                COMMENT '电子邮箱',
  `content`       text         NOT NULL                COMMENT '留言内容',
  `status`        tinyint      NOT NULL DEFAULT '0'    COMMENT '状态 0-待审核 1-已通过 2-已拒绝',
  `reply_content` text         DEFAULT NULL            COMMENT '回复内容',
  `replied_at`    datetime     DEFAULT NULL            COMMENT '回复时间',
  `ip_address`    varchar(45)  DEFAULT NULL            COMMENT '留言IP',
  `created_at`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_status_created` (`status`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='留言消息表';

-- ============================================================
-- 9. 操作日志表（V2.0 已实现）
-- ============================================================
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id`            bigint       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `admin_user_id` int          NOT NULL                COMMENT '操作管理员ID',
  `operation`     varchar(50)  NOT NULL                COMMENT '操作类型（如 DELETE_ARTICLE, UPDATE_MODULE）',
  `detail`        text         DEFAULT NULL            COMMENT '操作详情 JSON',
  `ip_address`    varchar(45)  DEFAULT NULL            COMMENT '操作IP',
  `created_at`    datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_admin_user_id` (`admin_user_id`),
  KEY `idx_created_at` (`created_at`),
  CONSTRAINT `fk_oplog_admin` FOREIGN KEY (`admin_user_id`) REFERENCES `admin_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ============================================================
-- 10. 友链表
-- ============================================================
DROP TABLE IF EXISTS `friend`;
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


-- ============================================================
-- 种子数据
-- ============================================================

-- -------------------------------------------------------
-- 3.1 前台模块配置初始化（7 个模块）
-- -------------------------------------------------------
INSERT INTO `frontend_module_config` (`module_key`, `enabled`, `sort_order`, `title`, `extra_config`) VALUES
-- 关于我（module_key 前缀 show_）
('show_about',         1, 1,  '关于我',        JSON_OBJECT('show_skills', true, 'show_resume_download', false)),
-- 博客/文章列表
('show_blog',          1, 4,  '最新文章',      JSON_OBJECT('max_items', 4, 'show_summary', true)),
-- 作品/项目展示
('show_projects',      1, 5,  '我的作品',      JSON_OBJECT('max_items', 6)),
-- 音乐播放器
('show_music_player',  1, 3,  '听听音乐',      JSON_OBJECT('auto_play', false, 'default_volume', 0.6)),
-- 联系我
('show_contact',       1, 6,  '联系我',        JSON_OBJECT('show_form', true)),
-- 实时时钟（默认显示秒）
('show_datetime',      1, 2,  NULL,            JSON_OBJECT('format', 'YYYY-MM-DD HH:mm:ss')),
-- 友链/推荐（V2.0 功能，默认关闭）
('show_friends',       0, 7,  '友情链接',      JSON_OBJECT());

-- -------------------------------------------------------
-- 1.1 文章分类初始化（3 个分类）
-- -------------------------------------------------------
INSERT INTO `category` (`name`, `slug`, `sort_order`) VALUES
('前端开发',   'frontend', 1),
('后端开发',   'backend',  2),
('技术随笔',   'essay',    3);

-- -------------------------------------------------------
-- 2.1 示例文章（1 篇已发布 + 1 篇草稿）
-- -------------------------------------------------------
INSERT INTO `article` (`title`, `summary`, `content`, `cover_image`, `status`, `category_id`, `tags`, `view_count`, `is_top`, `published_at`) VALUES
(
  '你好，世界 —— 我的新博客开张了',
  '这是一个基于 Vue 3 + Spring Boot 全栈构建的个人网站，在这里我会分享技术思考与项目经验。',
  '## 前言\n\n欢迎来到我的个人网站！\n\n这是一个使用 **Vue 3 (Composition API)** + **TypeScript** + **Spring Boot** + **MySQL** 构建的全栈项目。\n\n## 技术栈\n\n- **前端**：Vue 3、Vite、Tailwind CSS、Pinia\n- **后端**：Java 17、Spring Boot 3、MyBatis-Plus\n- **数据库**：MySQL 8.0\n- **部署**：Docker + Nginx\n\n## 后续计划\n\n我会在这里陆续发布关于前端、后端、DevOps 等方面的技术文章，敬请期待。\n\n---\n\n*2026 年 5 月*',
  NULL,
  1,           -- 已发布
  3,           -- 技术随笔
  'Vue,Spring Boot,全栈',
  128,
  1,           -- 置顶
  '2026-05-15 00:00:00'
),
(
  '一篇草稿：Vue 3 响应式原理浅析',
  '这篇文章还在撰写中，主要探讨 Vue 3 的 reactive、ref 和 effect 实现。',
  '## 响应式核心\n\nVue 3 的响应式基于 Proxy 实现...\n\n（内容待完善）',
  NULL,
  0,           -- 草稿
  1,           -- 前端开发
  'Vue 3,响应式,前端',
  0,
  0,
  NULL
);

-- -------------------------------------------------------
-- 4.1 示例作品/项目（2 个）
-- -------------------------------------------------------
INSERT INTO `project` (`name`, `cover_image`, `description`, `tech_stack`, `project_url`, `source_url`, `sort_weight`, `enabled`) VALUES
(
  '个人网站',
  NULL,
  '基于 Vue 3 + Spring Boot 的全栈个人品牌网站，支持模块化动态布局、音乐播放器、Markdown 文章管理。',
  'Vue 3,TypeScript,Spring Boot,MyBatis-Plus,MySQL,Docker',
  'https://www.example.com',
  'https://github.com/example/personal-website',
  10,
  1
),
(
  '开源项目示例',
  NULL,
  '一个用于展示的开源项目，具体功能和说明待补充。',
  'Java,Spring Cloud,Docker,Kubernetes',
  NULL,
  'https://github.com/example/opensource-demo',
  5,
  1
);

-- -------------------------------------------------------
-- 5.1 示例歌曲（3 首，V1.5 硬编码阶段可直接插入）
-- -------------------------------------------------------
INSERT INTO `music_song` (`title`, `artist`, `cover_url`, `audio_url`, `lrc_content`, `duration`, `sort_order`, `enabled`) VALUES
(
  '晴天',
  '周杰伦',
  NULL,
  '/uploads/music/sunny.mp3',
  '[00:00.00]晴天 - 周杰伦\n[00:10.00]故事的小黄花\n[00:15.60]从出生那年就飘着\n[00:21.00]童年的荡秋千\n[00:25.80]随记忆一直晃到现在\n[00:31.00]Re So So Si Do Si La\n[00:35.50]So La Si Si Si Si La Si La So\n[00:41.00]吹着前奏望着天空\n[00:45.50]我想起花瓣试着掉落',
  269,
  1,
  1
),
(
  '平凡之路',
  '朴树',
  NULL,
  '/uploads/music/plain.mp3',
  '[00:00.00]平凡之路 - 朴树\n[00:10.00]徘徊着的 在路上的\n[00:15.00]你要走吗 Via Via\n[00:20.00]易碎的 骄傲着\n[00:25.00]那也曾是我的模样\n[00:30.00]我曾经跨过山和大海\n[00:35.00]也穿过人山人海\n[00:39.00]我曾经拥有着一切\n[00:44.00]转眼都飘散如烟',
  305,
  2,
  1
),
(
  '夜曲',
  '周杰伦',
  NULL,
  '/uploads/music/nocturne.mp3',
  '[00:00.00]夜曲 - 周杰伦\n[00:08.00]一群嗜血的蚂蚁 被腐肉所吸引\n[00:13.50]我面无表情 看孤独的风景\n[00:18.00]失去你 爱恨开始分明\n[00:23.00]失去你 还有什么事好关心\n[00:28.00]当鸽子不再象征和平\n[00:32.00]我终于被提醒 广场上喂食的是秃鹰',
  223,
  3,
  1
);

-- -------------------------------------------------------
-- 6.1 站点配置初始化（8 条）
-- -------------------------------------------------------
INSERT INTO `site_config` (`config_key`, `config_value`, `description`) VALUES
('site_title',        '我的个人网站',             '站点标题'),
('site_description',  '分享技术与思考',             'SEO描述'),
('site_keywords',     '个人博客,全栈,Java,Vue',     'SEO关键词'),
('avatar_url',        '/uploads/avatar.png',        '头像图片URL'),
('github_url',        'https://github.com/yourname','GitHub链接'),
('about_content',     '## 关于我\n\n你好，我是一名全栈工程师，热衷于用技术创造价值。\n\n### 技能\n\n- **前端**：Vue 3 / React / TypeScript / Tailwind CSS\n- **后端**：Java / Spring Boot / Python\n- **运维**：Docker / Nginx / Linux\n\n### 联系我\n\n- GitHub：[@yourname](https://github.com/yourname)\n- 邮箱：yourname@example.com', '关于我页面内容（Markdown）'),
('footer_copyright',  '© 2026 我的名字',           '页脚版权信息'),
('beian_info',        '',                          'ICP备案号');

-- -------------------------------------------------------
-- 7.1 默认管理员
--
-- ⚠️ 重要提示：
--   默认密码为 admin123，部署后请立即修改。
--   password_hash 由 BCryptPasswordEncoder 生成，如需更换密码：
--   1. 在 Spring Boot 项目中注入 PasswordEncoder
--   2. 调用 passwordEncoder.encode("你的密码") 获取新哈希
--   3. 替换下方 password_hash 值
-- -------------------------------------------------------
INSERT INTO `admin_user` (`username`, `password_hash`, `avatar`) VALUES
('admin', '$2b$10$HXBQDvcv6k/s9ZiTfsnOWeNlEkqV4515lh2DYExH1nVlOCt8M9lDe', '/uploads/avatar.png');


-- ============================================================
-- 完成
-- ============================================================
-- 执行顺序验证：
--   1. category            ✓ 先于 article
--   2. article             外键 → category
--   3. frontend_module_config （独立）
--   4. project             （独立）
--   5. music_song          （独立）
--   6. site_config         （独立）
--   7. admin_user          （独立）
--   8. contact_message     （独立）
--   9. operation_log       外键 → admin_user（需后于 admin_user）
--  10. friend               （独立）
-- ============================================================
