CREATE DATABASE IF NOT EXISTS erop_db
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE erop_db;

CREATE TABLE IF NOT EXISTS admin_users (
                                           id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '管理员主键',
                                           username      VARCHAR(80)     NOT NULL COMMENT '登录用户名',
                                           password_hash VARCHAR(200)    NOT NULL COMMENT 'BCrypt 加密后的密码',
                                           nickname      VARCHAR(80)     NOT NULL DEFAULT '' COMMENT '昵称/展示名',
                                           email         VARCHAR(120)             DEFAULT NULL COMMENT '邮箱',
                                           avatar_url    VARCHAR(500)             DEFAULT NULL COMMENT '头像地址或 emoji',
                                           role          VARCHAR(30)     NOT NULL DEFAULT 'ADMIN' COMMENT '角色标识',
                                           enabled       TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '是否启用',
                                           created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                           PRIMARY KEY (id),
                                           UNIQUE KEY uk_admin_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台管理员/作者表';

CREATE TABLE IF NOT EXISTS categories (
                                          id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '分类主键',
                                          slug        VARCHAR(80)     NOT NULL COMMENT '分类路由标识，如 frontend',
                                          name        VARCHAR(80)     NOT NULL COMMENT '分类名称，如 前端开发',
                                          description VARCHAR(200)             DEFAULT NULL COMMENT '分类描述',
                                          icon        VARCHAR(40)              DEFAULT NULL COMMENT '分类图标',
                                          sort_order  INT             NOT NULL DEFAULT 0 COMMENT '排序号，越小越靠前',
                                          enabled     TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '是否启用',
                                          created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                          PRIMARY KEY (id),
                                          UNIQUE KEY uk_category_slug (slug),
                                          KEY idx_category_sort (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章分类表';

CREATE TABLE IF NOT EXISTS tags (
                                    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '标签主键',
                                    name       VARCHAR(60)     NOT NULL COMMENT '标签名称，如 React',
                                    slug       VARCHAR(80)     NOT NULL COMMENT '标签 slug',
                                    created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    PRIMARY KEY (id),
                                    UNIQUE KEY uk_tag_name (name),
                                    UNIQUE KEY uk_tag_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签表';

CREATE TABLE IF NOT EXISTS posts (
                                     id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '文章主键',
                                     slug          VARCHAR(160)    NOT NULL COMMENT '文章路由标识 /post/:slug',
                                     title         VARCHAR(200)    NOT NULL COMMENT '文章标题',
                                     summary       VARCHAR(500)    NOT NULL DEFAULT '' COMMENT '文章摘要',
                                     content       LONGTEXT        NOT NULL COMMENT 'Markdown 正文',
                                     cover_url     VARCHAR(500)             DEFAULT NULL COMMENT '封面图 URL，可为空由前端兜底',
                                     category_id   BIGINT UNSIGNED          DEFAULT NULL COMMENT '所属分类 ID',
                                     author_id     BIGINT UNSIGNED          DEFAULT NULL COMMENT '作者 ID',
                                     reading_time  INT UNSIGNED    NOT NULL DEFAULT 1 COMMENT '预计阅读分钟数',
                                     views         BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '阅读量',
                                     comment_count INT UNSIGNED    NOT NULL DEFAULT 0 COMMENT '评论数（冗余）',
                                     status        VARCHAR(20)     NOT NULL DEFAULT 'PUBLISHED' COMMENT '状态：DRAFT/PUBLISHED/ARCHIVED',
                                     is_featured   TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否为作者推荐/精选',
                                     is_pinned     TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否置顶',
                                     published_at  DATETIME                 DEFAULT NULL COMMENT '发布时间，前端 date 优先取它',
                                     created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                     updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                     PRIMARY KEY (id),
                                     UNIQUE KEY uk_post_slug (slug),
                                     KEY idx_post_status_published (status, published_at),
                                     KEY idx_post_category (category_id),
                                     KEY idx_post_author (author_id),
                                     KEY idx_post_featured (is_featured, published_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章主表';

CREATE TABLE IF NOT EXISTS post_tags (
                                         post_id    BIGINT UNSIGNED NOT NULL COMMENT '文章 ID',
                                         tag_id     BIGINT UNSIGNED NOT NULL COMMENT '标签 ID',
                                         sort_order INT             NOT NULL DEFAULT 0 COMMENT '标签排序，0 为主标签；前端 tags[0] 用它兜底分类',
                                         PRIMARY KEY (post_id, tag_id),
                                         KEY idx_post_tags_post_sort (post_id, sort_order),
                                         KEY idx_post_tags_tag (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章-标签关联表';

CREATE TABLE IF NOT EXISTS comments (
                                        id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '评论主键',
                                        post_id     BIGINT UNSIGNED NOT NULL COMMENT '所属文章 ID',
                                        parent_id   BIGINT UNSIGNED          DEFAULT NULL COMMENT '父评论 ID，支持楼中楼',
                                        author      VARCHAR(80)     NOT NULL COMMENT '评论者昵称',
                                        email       VARCHAR(120)             DEFAULT NULL COMMENT '邮箱（不对外返回）',
                                        website     VARCHAR(300)             DEFAULT NULL COMMENT '个人站点',
                                        avatar_url  VARCHAR(500)             DEFAULT NULL COMMENT '头像 URL',
                                        avatar_bg   VARCHAR(20)              DEFAULT '#dbeafe' COMMENT '头像底色，兼容前端设计',
                                        avatar_icon VARCHAR(40)              DEFAULT '🧑🏻‍💻' COMMENT '头像 emoji，兼容前端设计',
                                        content     VARCHAR(1000)   NOT NULL COMMENT '评论内容',
                                        status      VARCHAR(20)     NOT NULL DEFAULT 'APPROVED' COMMENT '审核状态：PENDING/APPROVED/REJECTED',
                                        created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
                                        updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                        PRIMARY KEY (id),
                                        KEY idx_comment_post (post_id, created_at),
                                        KEY idx_comment_status_created (status, created_at),
                                        KEY idx_comment_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

CREATE TABLE IF NOT EXISTS media_assets (
                                            id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '媒体主键',
                                            url         VARCHAR(500)    NOT NULL COMMENT '访问地址/CDN URL',
                                            storage_key VARCHAR(300)             DEFAULT NULL COMMENT '对象存储 key',
                                            alt         VARCHAR(200)             DEFAULT NULL COMMENT '替代文本',
                                            mime_type   VARCHAR(80)              DEFAULT NULL COMMENT 'MIME 类型',
                                            file_size   BIGINT UNSIGNED          DEFAULT NULL COMMENT '文件大小（字节）',
                                            width       INT UNSIGNED             DEFAULT NULL COMMENT '宽',
                                            height      INT UNSIGNED             DEFAULT NULL COMMENT '高',
                                            uploader_id BIGINT UNSIGNED          DEFAULT NULL COMMENT '上传人 ID',
                                            created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
                                            PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='媒体资源表';

CREATE TABLE IF NOT EXISTS site_config (
                                           id              TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '单例主键固定为 1',
                                           site_name       VARCHAR(80)      NOT NULL DEFAULT 'ALEX.DEV' COMMENT '站点名称/Logo 文案',
                                           logo_badge      VARCHAR(20)      NOT NULL DEFAULT 'A' COMMENT 'Logo 徽章字符',
                                           logo_url        VARCHAR(500)              DEFAULT NULL COMMENT 'Logo 图片 URL',
                                           start_date      DATETIME         NOT NULL COMMENT '站点开始运行时间',
                                           nav_height      INT UNSIGNED     NOT NULL DEFAULT 64 COMMENT '导航栏高度，注入 --nav-height',
                                           icp             VARCHAR(120)              DEFAULT NULL COMMENT 'ICP 备案号',
                                           powered_by      VARCHAR(160)              DEFAULT NULL COMMENT '底部开源声明',
                                           footer_bio      VARCHAR(1000)             DEFAULT NULL COMMENT 'Footer 简介文案',
                                           footer_avatar   VARCHAR(100)              DEFAULT '🧑🏻‍💻' COMMENT 'Footer 头像 emoji/URL',
                                           seo_title       VARCHAR(160)              DEFAULT NULL COMMENT 'SEO 标题',
                                           seo_description VARCHAR(500)              DEFAULT NULL COMMENT 'SEO 描述',
                                           updated_at      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                           PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站点配置（单例）';

CREATE TABLE IF NOT EXISTS profile (
                                       id         TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '单例主键固定为 1',
                                       name       VARCHAR(80)      NOT NULL DEFAULT 'Alex' COMMENT '作者姓名',
                                       avatar     VARCHAR(500)     NOT NULL DEFAULT '🧑🏻‍💻' COMMENT '头像 emoji 或 URL',
                                       title      VARCHAR(120)              DEFAULT NULL COMMENT '职位/身份',
                                       subtitle   VARCHAR(160)              DEFAULT NULL COMMENT '关于我副标题',
                                       bio        TEXT                      DEFAULT NULL COMMENT '个人简介/Markdown',
                                       updated_at DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                       PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作者资料（单例）';

CREATE TABLE IF NOT EXISTS profile_skills (
                                              id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '技能主键',
                                              profile_id TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '所属作者资料 ID',
                                              skill      VARCHAR(60)     NOT NULL COMMENT '技能名称，如 React',
                                              sort_order INT             NOT NULL DEFAULT 0 COMMENT '排序号',
                                              PRIMARY KEY (id),
                                              UNIQUE KEY uk_profile_skill (profile_id, skill)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作者技能栈';

CREATE TABLE IF NOT EXISTS profile_links (
                                             id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '链接主键',
                                             profile_id   TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '所属作者资料 ID',
                                             scene        VARCHAR(20)     NOT NULL DEFAULT 'all' COMMENT '展示场景：about/home/all',
                                             label        VARCHAR(40)     NOT NULL COMMENT '展示标签，如 GitHub',
                                             href         VARCHAR(500)    NOT NULL COMMENT '跳转地址或 mailto:',
                                             display_text VARCHAR(200)             DEFAULT NULL COMMENT 'About 展示文本',
                                             link_type    VARCHAR(20)     NOT NULL DEFAULT 'other' COMMENT '类型：github/email/twitter/...',
                                             icon_key     VARCHAR(40)              DEFAULT NULL COMMENT '前端图标映射键',
                                             sort_order   INT             NOT NULL DEFAULT 0 COMMENT '排序号',
                                             enabled      TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '是否启用',
                                             PRIMARY KEY (id),
                                             KEY idx_profile_links_scene_sort (profile_id, scene, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='联系方式/社交链接';

CREATE TABLE IF NOT EXISTS feature_slides (
                                              id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '轮播主键',
                                              badge       VARCHAR(40)     NOT NULL COMMENT '英文角标，如 CLOUD BASE',
                                              short_label VARCHAR(40)     NOT NULL COMMENT '短标签，如 云计算底座',
                                              title       VARCHAR(120)    NOT NULL COMMENT '轮播标题',
                                              description VARCHAR(600)    NOT NULL COMMENT '轮播描述',
                                              link_url    VARCHAR(500)             DEFAULT NULL COMMENT '可选跳转链接',
                                              sort_order  INT             NOT NULL DEFAULT 0 COMMENT '排序号',
                                              enabled     TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '是否启用',
                                              created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                              PRIMARY KEY (id),
                                              KEY idx_slide_enabled_sort (enabled, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页特色轮播';