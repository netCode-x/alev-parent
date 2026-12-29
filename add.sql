

USE erop_db;
SET NAMES utf8mb4;

-- ============================================================
-- 0. 清理旧测试数据（按依赖顺序）
-- ============================================================
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE post_tags;
TRUNCATE TABLE comments;
TRUNCATE TABLE posts;
TRUNCATE TABLE media_assets;
TRUNCATE TABLE tags;
TRUNCATE TABLE categories;
TRUNCATE TABLE feature_slides;
TRUNCATE TABLE profile_links;
TRUNCATE TABLE profile_skills;
TRUNCATE TABLE profile;
TRUNCATE TABLE site_config;
TRUNCATE TABLE admin_users;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 1. 管理员 / 作者账号（密码均为 123456）
-- ============================================================
INSERT INTO admin_users (id, username, password_hash, nickname, email, avatar_url, role, enabled, created_at) VALUES
                                                                                                                  (1, 'admin',   '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '站长 Admin',   'admin@alex.dev',   '👑', 'ADMIN', 1, '2024-01-01 10:00:00'),
                                                                                                                  (2, 'alex',    '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'Alex',         'alex@alex.dev',    '🧑🏻‍💻', 'USER',  1, '2024-01-02 10:00:00'),
                                                                                                                  (3, 'bob',     '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'Bob',          'bob@alex.dev',     '🧑🏼‍💻', 'USER',  1, '2024-02-01 10:00:00'),
                                                                                                                  (4, 'charlie', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'Charlie',      'charlie@alex.dev', '🧑🏽‍💻', 'USER',  1, '2024-03-01 10:00:00');

-- ============================================================
-- 2. 分类
-- ============================================================
INSERT INTO categories (id, slug, name, description, icon, sort_order, enabled, created_at) VALUES
                                                                                                (1, 'frontend',   '前端开发', 'React、Vue、TypeScript 与工程化实践', '🎨', 1, 1, '2024-01-01 10:00:00'),
                                                                                                (2, 'backend',    '后端架构', 'Java、Spring Boot、微服务与系统设计', '⚙️', 2, 1, '2024-01-01 10:00:00'),
                                                                                                (3, 'database',   '数据库',   'MySQL、Redis、索引与性能优化',         '🗄️', 3, 1, '2024-01-01 10:00:00'),
                                                                                                (4, 'devops',     '运维部署', 'Docker、Kubernetes、Linux 与 CI/CD',   '🚀', 4, 1, '2024-01-01 10:00:00'),
                                                                                                (5, 'ai',         '人工智能', '大模型、RAG 与 AI 工程实践',           '🤖', 5, 1, '2024-01-01 10:00:00'),
                                                                                                (6, 'lifecoding', '程序员生活', '效率工具、协作习惯与职业成长',       '☕', 6, 1, '2024-01-01 10:00:00');

-- ============================================================
-- 3. 标签
-- ============================================================
INSERT INTO tags (id, name, slug, created_at) VALUES
                                                  (1,  'Java',          'java',          '2024-01-01 10:00:00'),
                                                  (2,  'Spring Boot',   'spring-boot',   '2024-01-01 10:00:00'),
                                                  (3,  'MySQL',         'mysql',         '2024-01-01 10:00:00'),
                                                  (4,  'Redis',         'redis',         '2024-01-01 10:00:00'),
                                                  (5,  'React',         'react',         '2024-01-01 10:00:00'),
                                                  (6,  'TypeScript',    'typescript',    '2024-01-01 10:00:00'),
                                                  (7,  'Vue',           'vue',           '2024-01-01 10:00:00'),
                                                  (8,  'Docker',        'docker',        '2024-01-01 10:00:00'),
                                                  (9,  'Kubernetes',    'kubernetes',    '2024-01-01 10:00:00'),
                                                  (10, 'Linux',         'linux',         '2024-01-01 10:00:00'),
                                                  (11, 'JPA',           'jpa',           '2024-01-01 10:00:00'),
                                                  (12, 'Microservices', 'microservices', '2024-01-01 10:00:00'),
                                                  (13, 'AI',            'ai',            '2024-01-01 10:00:00'),
                                                  (14, 'Performance',   'performance',   '2024-01-01 10:00:00'),
                                                  (15, 'Security',      'security',      '2024-01-01 10:00:00');

-- ============================================================
-- 4. 站点配置 / 作者资料
-- ============================================================
INSERT INTO site_config (
    id, site_name, logo_badge, logo_url, start_date, nav_height,
    icp, powered_by, footer_bio, footer_avatar, seo_title, seo_description, updated_at
) VALUES (
             1, 'ALEX.DEV', 'A', NULL, '2024-01-01 00:00:00', 64,
             '豫ICP备2020031040号-1', '基于开源项目 ThriveX 构建',
             '一个记录多作者技术成长与工程实践的共享博客。', '🧑🏻‍💻',
             'ALEX.DEV - 多作者技术博客', '涵盖前端、后端、数据库、运维与 AI 的多作者技术博客',
             '2026-12-28 10:00:00'
         );

INSERT INTO profile (id, name, avatar, title, subtitle, bio, updated_at) VALUES (
                                                                                    1, 'Alex', '🧑🏻‍💻', '全栈开发者', '前端开发者 · React / TypeScript / Spring Boot',
                                                                                    '# 你好，我是 Alex\n\n长期关注 Web 工程化、Spring Boot 与系统设计，这里和几位朋友一起记录踩坑与思考。',
                                                                                    '2026-12-28 10:00:00'
                                                                                );

INSERT INTO profile_skills (id, profile_id, skill, sort_order) VALUES
                                                                   (1, 1, 'Java / Spring Boot', 1),
                                                                   (2, 1, 'React / TypeScript', 2),
                                                                   (3, 1, 'MySQL / Redis',      3),
                                                                   (4, 1, 'Docker / Linux',     4),
                                                                   (5, 1, 'JPA / Hibernate',    5),
                                                                   (6, 1, '微服务架构',          6),
                                                                   (7, 1, '性能调优',            7),
                                                                   (8, 1, 'AI 应用开发',         8);

INSERT INTO profile_links (id, profile_id, scene, label, href, display_text, link_type, icon_key, sort_order, enabled) VALUES
                                                                                                                           (1, 1, 'all',   'GitHub',   'https://github.com/alex-dev',   'github.com/alex-dev',   'github',  'github',  1, 1),
                                                                                                                           (2, 1, 'all',   'Email',    'mailto:alex@alex.dev',          'alex@alex.dev',         'email',   'email',   2, 1),
                                                                                                                           (3, 1, 'about', 'Twitter',  'https://x.com/alex_dev',        '@alex_dev',             'twitter', 'twitter', 3, 1),
                                                                                                                           (4, 1, 'home',  'RSS',      'https://alex.dev/rss.xml',      '订阅博客',              'other',   'rss',     4, 1);

-- ============================================================
-- 5. 首页轮播
-- ============================================================
INSERT INTO feature_slides (id, badge, short_label, title, description, link_url, sort_order, enabled, created_at) VALUES
                                                                                                                       (1, 'CLOUD BASE', '云计算底座', 'Spring Boot 3 工程化实践', '从 JWT 鉴权到多作者隔离，整理一套可落地的后台博客架构。', '/blog/posts?tag=spring-boot', 1, 1, '2024-01-01 10:00:00'),
                                                                                                                       (2, 'FRONTEND',   '前端工程',   'React 19 与 TypeScript 进阶', '梳理现代前端状态管理、表单与性能优化的关键思路。',       '/blog/posts?tag=react',       2, 1, '2024-01-01 10:00:00'),
                                                                                                                       (3, 'DATABASE',   '数据存储',   'MySQL 索引与 Redis 缓存', '联合索引、慢查询、缓存穿透与击穿，一次讲清楚。',           '/blog/posts?tag=mysql',       3, 1, '2024-01-01 10:00:00'),
                                                                                                                       (4, 'DEVOPS',     '运维部署',   'Docker 与 Kubernetes 实战', '容器编排、滚动更新与生产环境健康检查。',                   '/blog/posts?tag=docker',      4, 1, '2024-01-01 10:00:00');

-- ============================================================
-- 6. 媒体资源
-- ============================================================
INSERT INTO media_assets (id, url, storage_key, alt, mime_type, file_size, width, height, uploader_id, created_at) VALUES
                                                                                                                       (1, 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800', 'covers/spring-boot.jpg',  'Spring Boot 封面', 'image/jpeg', 128000, 800, 450, 2, '2024-01-10 10:00:00'),
                                                                                                                       (2, 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=800',   'covers/code.jpg',         '代码封面',         'image/jpeg', 98000,  800, 450, 2, '2024-01-10 10:00:00'),
                                                                                                                       (3, 'https://images.unsplash.com/photo-1544383835-bda2bc66a55d?w=800',   'covers/database.jpg',     '数据库封面',       'image/jpeg', 112000, 800, 450, 3, '2024-01-10 10:00:00'),
                                                                                                                       (4, 'https://images.unsplash.com/photo-1667372393119-3d4c48d07fc9?w=800', 'covers/docker.jpg',       'Docker 封面',      'image/jpeg', 105000, 800, 450, 4, '2024-01-10 10:00:00'),
                                                                                                                       (5, 'https://images.unsplash.com/photo-1677442136019-21780ecad995?w=800', 'covers/ai.jpg',           'AI 封面',          'image/jpeg', 135000, 800, 450, 1, '2024-01-10 10:00:00');



-- ============================================================
-- 7. 20 篇文章（18 篇 PUBLISHED + 2 篇 DRAFT）
--    作者分布：alex(2) 7篇, bob(3) 6篇, charlie(4) 5篇, admin(1) 2篇
-- ============================================================
INSERT INTO posts (
    id, slug, title, summary, content, cover_url, category_id, author_id,
    reading_time, views, comment_count, status, is_featured, is_pinned,
    published_at, created_at, updated_at
) VALUES
-- 1
(1, 'spring-boot-3-jwt-auth',
 'Spring Boot 3 + Spring Security 6 实现无状态 JWT 鉴权',
 '基于 Spring Security 6 配置 SecurityFilterChain，结合 JWT 实现前后端分离鉴权。',
 '# Spring Boot 3 + JWT 鉴权\n\n本文演示 `SecurityFilterChain`、`OncePerRequestFilter` 与统一 401/403 JSON 输出。\n\n```java\n@Bean\nSecurityFilterChain filterChain(HttpSecurity http) throws Exception {\n    return http.csrf(AbstractHttpConfigurer::disable).build();\n}\n```\n\n重点：过滤器中的异常不会进入 `@RestControllerAdvice`，需通过 `AuthenticationEntryPoint` 输出 JSON。',
 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800', 2, 2,
 8, 120, 3, 'PUBLISHED', 1, 1, '2024-02-01 09:00:00', '2024-02-01 08:00:00', '2024-02-01 09:00:00'),
-- 2
(2, 'spring-data-jpa-n-plus-one',
 'Spring Data JPA 常见 N+1 问题与 EntityGraph 优化实践',
 '通过 @EntityGraph 与批量查询解决 JPA 懒加载导致的 N+1 查询问题。',
 '# JPA N+1 优化\n\n当 Mapper 访问 `post.tags` 与 `post.category` 时，若未预取会触发多次 SQL。\n\n使用 `@EntityGraph(attributePaths = {\"tags\", \"category\", \"author\"})` 可以一次抓取。\n\n> 注意：DTO 转换必须在事务内完成，避免 LazyInitializationException。',
 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=800', 2, 2,
 6, 98, 2, 'PUBLISHED', 1, 0, '2024-02-10 09:00:00', '2024-02-10 08:00:00', '2024-02-10 09:00:00'),
-- 3
(3, 'mysql-index-optimization',
 'MySQL 联合索引与最左前缀原则深度解析',
 '结合执行计划理解联合索引、覆盖索引与最左前缀匹配规则。',
 '# MySQL 联合索引\n\n联合索引 `(a, b, c)` 能命中 `a`、`a,b`、`a,b,c`，但单独查 `b` 无法命中。\n\n建议使用 `EXPLAIN` 观察 `type`、`key`、`Extra` 字段。',
 'https://images.unsplash.com/photo-1544383835-bda2bc66a55d?w=800', 3, 2,
 7, 76, 1, 'PUBLISHED', 1, 0, '2024-02-18 09:00:00', '2024-02-18 08:00:00', '2024-02-18 09:00:00'),
-- 4
(4, 'redis-cache-penetration',
 'Redis 缓存穿透、击穿、雪崩的应对方案',
 '从布隆过滤器、互斥锁到过期时间打散，系统梳理三类缓存问题。',
 '# Redis 缓存三大问题\n\n1. 穿透：查询不存在的数据，可用布隆过滤器或空值缓存。\n2. 击穿：热点 key 过期，可用互斥锁或逻辑过期。\n3. 雪崩：大量 key 同时过期，需打散过期时间并做熔断降级。',
 'https://images.unsplash.com/photo-1558494949-ef010cbdcc31?w=800', 3, 2,
 5, 64, 1, 'PUBLISHED', 0, 0, '2024-03-01 09:00:00', '2024-03-01 08:00:00', '2024-03-01 09:00:00'),
-- 5
(5, 'react-19-new-hooks',
 'React 19 新特性：useActionState 与表单处理演进',
 '介绍 React 19 中 Action、useActionState 与 useFormStatus 的使用方式。',
 '# React 19 表单演进\n\nReact 19 将表单提交与异步状态结合，减少手写 loading/error 样板代码。\n\n```tsx\nconst [state, formAction] = useActionState(submit, initialState);\n```',
 'https://images.unsplash.com/photo-1633356122544-f134324a6cee?w=800', 1, 3,
 6, 88, 2, 'PUBLISHED', 1, 0, '2024-03-10 09:00:00', '2024-03-10 08:00:00', '2024-03-10 09:00:00'),
-- 6
(6, 'typescript-type-system-tips',
 'TypeScript 高级类型体操：泛型约束与条件类型实战',
 '通过泛型约束、条件类型与映射类型提升类型安全。',
 '# TS 类型进阶\n\n- `extends` 约束泛型\n- `infer` 提取类型\n- 映射类型批量转换\n\n合理使用类型工具可以显著降低运行时错误。',
 'https://images.unsplash.com/photo-1516116216624-53e697fedbea?w=800', 1, 3,
 5, 72, 1, 'PUBLISHED', 0, 0, '2024-03-16 09:00:00', '2024-03-16 08:00:00', '2024-03-16 09:00:00'),
-- 7
(7, 'vue3-composition-api',
 'Vue 3 Composition API 状态管理最佳实践',
 '对比 ref、reactive、computed 与 Pinia 的适用场景。',
 '# Vue 3 状态管理\n\n小组件优先 `ref`，跨页面共享状态交给 Pinia，避免把所有状态塞进全局 store。',
 'https://images.unsplash.com/photo-1618477388954-7852f32655ec?w=800', 1, 3,
 4, 55, 1, 'PUBLISHED', 0, 0, '2024-03-22 09:00:00', '2024-03-22 08:00:00', '2024-03-22 09:00:00'),
-- 8
(8, 'frontend-performance-core-web-vitals',
 '核心 Web 指标（Core Web Vitals）优化指南',
 '围绕 LCP、INP、CLS 给出可落地的前端性能优化清单。',
 '# Core Web Vitals\n\n- LCP：优化首屏图片与关键 CSS\n- INP：拆分长任务\n- CLS：预留图片宽高与字体占位',
 'https://images.unsplash.com/photo-1460925895917-afdab827c52f?w=800', 1, 3,
 6, 67, 1, 'PUBLISHED', 1, 0, '2024-04-02 09:00:00', '2024-04-02 08:00:00', '2024-04-02 09:00:00'),
-- 9
(9, 'docker-compose-production',
 'Docker Compose 在生产环境中的编排与健康检查',
 '使用 healthcheck、depends_on 与资源限制提升 Compose 稳定性。',
 '# Docker Compose 生产实践\n\n为 MySQL、Redis、应用服务配置 `healthcheck`，并使用 `condition: service_healthy` 控制启动顺序。',
 'https://images.unsplash.com/photo-1667372393119-3d4c48d07fc9?w=800', 4, 4,
 7, 91, 2, 'PUBLISHED', 1, 0, '2024-04-10 09:00:00', '2024-04-10 08:00:00', '2024-04-10 09:00:00'),
-- 10
(10, 'k8s-deployment-strategy',
 'Kubernetes 滚动更新与蓝绿发布对比',
 '分析 RollingUpdate 与 Blue-Green 在发布速度和回滚成本上的差异。',
 '# K8s 发布策略\n\n滚动更新资源占用低，但新旧版本会短暂共存；蓝绿发布切换快，但需要双倍资源。',
 'https://images.unsplash.com/photo-1667372393119-3d4c48d07fc9?w=800', 4, 4,
 8, 83, 1, 'PUBLISHED', 1, 0, '2024-04-18 09:00:00', '2024-04-18 08:00:00', '2024-04-18 09:00:00'),
-- 11
(11, 'linux-io-performance',
 'Linux 磁盘 IO 性能排查与调优工具链',
 '介绍 iostat、iotop、pidstat 与 fio 的排查思路。',
 '# Linux IO 排查\n\n先用 `iostat -x 1` 看 `%util` 与 `await`，再用 `iotop` 定位进程，最后结合业务日志分析。',
 'https://images.unsplash.com/photo-1629654297299-c8506221ca97?w=800', 4, 4,
 6, 49, 1, 'PUBLISHED', 0, 0, '2024-05-01 09:00:00', '2024-05-01 08:00:00', '2024-05-01 09:00:00'),
-- 12
(12, 'spring-transaction-propagation',
 'Spring 事务传播行为与失效场景总结',
 '梳理 REQUIRED、REQUIRES_NEW、NESTED 以及自调用失效问题。',
 '# Spring 事务传播\n\n同类内部方法直接调用不会经过代理，`@Transactional` 会失效。可通过注入自身代理或拆分 Service 解决。',
 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=800', 2, 2,
 6, 58, 1, 'PUBLISHED', 0, 0, '2024-05-10 09:00:00', '2024-05-10 08:00:00', '2024-05-10 09:00:00'),
-- 13
(13, 'java-21-virtual-threads',
 'Java 21 虚拟线程（Virtual Threads）上手指南',
 '介绍虚拟线程的适用场景、阻塞 IO 优势与注意事项。',
 '# Java 21 虚拟线程\n\n虚拟线程适合高并发阻塞式 IO，不适合 CPU 密集型计算；避免在虚拟线程中使用 `synchronized` 长时间持锁。',
 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800', 2, 2,
 7, 110, 1, 'PUBLISHED', 1, 0, '2024-05-20 09:00:00', '2024-05-20 08:00:00', '2024-05-20 09:00:00'),
-- 14
(14, 'microservices-api-gateway',
 '微服务架构下的 API 网关设计与限流',
 '讨论网关鉴权、路由、限流与灰度发布的职责边界。',
 '# API 网关设计\n\n网关适合做认证、路由和粗粒度限流，避免把复杂业务逻辑塞进网关。',
 'https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=800', 2, 4,
 7, 62, 1, 'PUBLISHED', 0, 0, '2024-06-01 09:00:00', '2024-06-01 08:00:00', '2024-06-01 09:00:00'),
-- 15
(15, 'llm-rag-architecture',
 '大模型 RAG 检索增强生成架构实践',
 '从文档切分、向量检索到重排序，梳理 RAG 的核心链路。',
 '# RAG 架构实践\n\n1. 文档清洗与切分\n2. Embedding 与向量库\n3. 召回 + 重排\n4. 上下文拼接与 Prompt 约束',
 'https://images.unsplash.com/photo-1677442136019-21780ecad995?w=800', 5, 1,
 8, 140, 2, 'PUBLISHED', 1, 1, '2024-06-10 09:00:00', '2024-06-10 08:00:00', '2024-06-10 09:00:00'),
-- 16
(16, 'prompt-engineering-for-devs',
 '开发者视角的 Prompt Engineering 实用技巧',
 '总结结构化提示词、少样本示例与输出约束的工程化方法。',
 '# Prompt 工程\n\n把 Prompt 当成接口契约：明确输入、约束输出格式、提供少量示例，并做评测回归。',
 'https://images.unsplash.com/photo-1677442136019-21780ecad995?w=800', 5, 1,
 5, 95, 1, 'PUBLISHED', 0, 0, '2024-06-20 09:00:00', '2024-06-20 08:00:00', '2024-06-20 09:00:00'),
-- 17
(17, 'clean-code-naming',
 '代码整洁之道：为什么命名比注释更重要',
 '好的命名能减少注释需求，降低维护成本。',
 '# 命名与可读性\n\n变量名应表达意图而不是实现细节；函数名应描述行为而不是步骤。',
 'https://images.unsplash.com/photo-1516116216624-53e697fedbea?w=800', 6, 3,
 4, 41, 1, 'PUBLISHED', 0, 0, '2024-07-01 09:00:00', '2024-07-01 08:00:00', '2024-07-01 09:00:00'),
-- 18
(18, 'remote-work-tools',
 '远程协作开发：高效工具链与文档习惯',
 '分享远程协作中的任务看板、异步沟通与文档沉淀方式。',
 '# 远程协作\n\n异步优先：能写文档就不开会，能留言就不打断；任务状态保持可追踪。',
 'https://images.unsplash.com/photo-1522202176988-66273c2fd55f?w=800', 6, 4,
 4, 38, 1, 'PUBLISHED', 0, 0, '2024-07-10 09:00:00', '2024-07-10 08:00:00', '2024-07-10 09:00:00'),
-- 19 DRAFT (bob)
(19, 'draft-spring-cloud-2026',
 '（草稿）Spring Cloud 2026 微服务演进趋势',
 '尚未发布的草稿，用于测试后台草稿状态与作者隔离。',
 '# 草稿内容\n\n这里记录 Spring Cloud 后续版本的调研笔记，暂未发布。',
 'https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=800', 2, 3,
 5, 0, 0, 'DRAFT', 0, 0, NULL, '2024-08-01 09:00:00', '2024-08-01 09:00:00'),
-- 20 DRAFT (charlie)
(20, 'draft-personal-blog-refactor',
 '（草稿）个人博客前端重构计划',
 '草稿：记录博客前端路由与组件拆分计划。',
 '# 重构计划\n\n- 拆分文章卡片组件\n- 优化首屏加载\n- 统一请求拦截器处理 Result 包装',
 'https://images.unsplash.com/photo-1460925895917-afdab827c52f?w=800', 1, 4,
 3, 0, 0, 'DRAFT', 0, 0, NULL, '2024-08-05 09:00:00', '2024-08-05 09:00:00');

-- ============================================================
-- 8. 文章-标签关联（保证每篇 2~4 个标签，sort_order=0 为主标签）
-- ============================================================
INSERT INTO post_tags (post_id, tag_id, sort_order) VALUES
                                                        (1, 2, 0), (1, 1, 1), (1, 15, 2),
                                                        (2, 2, 0), (2, 11, 1), (2, 14, 2),
                                                        (3, 3, 0), (3, 14, 1),
                                                        (4, 4, 0), (4, 3, 1), (4, 14, 2),
                                                        (5, 5, 0), (5, 6, 1),
                                                        (6, 6, 0), (6, 5, 1),
                                                        (7, 7, 0), (7, 6, 1),
                                                        (8, 5, 0), (8, 14, 1), (8, 6, 2),
                                                        (9, 8, 0), (9, 10, 1),
                                                        (10, 9, 0), (10, 8, 1),
                                                        (11, 10, 0), (11, 14, 1),
                                                        (12, 2, 0), (12, 1, 1),
                                                        (13, 1, 0), (13, 14, 1),
                                                        (14, 12, 0), (14, 8, 1), (14, 9, 2),
                                                        (15, 13, 0), (15, 1, 1),
                                                        (16, 13, 0), (16, 6, 1),
                                                        (17, 1, 0), (17, 6, 1),
                                                        (18, 10, 0), (18, 14, 1),
                                                        (19, 2, 0), (19, 12, 1),
                                                        (20, 5, 0), (20, 14, 1), (20, 6, 2);

-- ============================================================
-- 9. 评论（20 条，含楼中楼与 1 条待审核）
--    主要集中在 post 1,2,3,5,9,15
-- ============================================================
INSERT INTO comments (
    id, post_id, parent_id, author, email, website, avatar_url, avatar_bg, avatar_icon,
    content, status, created_at, updated_at
) VALUES
      (1,  1, NULL, '前端小白',   'a@test.com', NULL, NULL, '#dbeafe', '🧑🏻‍💻', '写得很清晰，SecurityFilterChain 的配置帮了大忙！', 'APPROVED', '2024-02-02 10:00:00', '2024-02-02 10:00:00'),
      (2,  1, 1,    'Alex',       'alex@alex.dev', 'https://alex.dev', NULL, '#dcfce7', '👨🏻‍💻', '不客气，后面还会补充刷新 token 的方案。', 'APPROVED', '2024-02-02 11:00:00', '2024-02-02 11:00:00'),
      (3,  1, NULL, '后端老哥',   'b@test.com', NULL, NULL, '#fef3c7', '🧑🏼‍💻', '过滤器里抛出的异常确实容易漏到 EntryPoint，总结到位。', 'APPROVED', '2024-02-03 09:30:00', '2024-02-03 09:30:00'),
      (4,  2, NULL, 'JPA 爱好者', 'c@test.com', NULL, NULL, '#fce7f3', '🧑🏽‍💻', 'EntityGraph 这招很实用，之前一直用 join fetch。', 'APPROVED', '2024-02-11 10:00:00', '2024-02-11 10:00:00'),
      (5,  2, NULL, '路人甲',     'd@test.com', NULL, NULL, '#e0e7ff', '🧑🏻‍💻', '请问 DTO 转换在 Controller 做会有问题吗？', 'APPROVED', '2024-02-12 12:00:00', '2024-02-12 12:00:00'),
      (6,  3, NULL, 'DBA 小王',   'e@test.com', NULL, NULL, '#dbeafe', '🧑🏼‍💻', '最左前缀是面试高频，配合 EXPLAIN 更直观。', 'APPROVED', '2024-02-19 10:00:00', '2024-02-19 10:00:00'),
      (7,  4, NULL, '缓存新手',   'f@test.com', NULL, NULL, '#dcfce7', '🧑🏻‍💻', '逻辑过期方案还没用过，学习了。', 'APPROVED', '2024-03-02 10:00:00', '2024-03-02 10:00:00'),
      (8,  5, NULL, 'React 粉',   'g@test.com', NULL, NULL, '#fef3c7', '🧑🏽‍💻', 'useActionState 示例能再详细点吗？', 'APPROVED', '2024-03-11 10:00:00', '2024-03-11 10:00:00'),
      (9,  5, 8,    'Bob',        'bob@alex.dev', NULL, NULL, '#e0e7ff', '🧑🏼‍💻', '后面会补一篇表单校验的完整示例。', 'APPROVED', '2024-03-11 11:30:00', '2024-03-11 11:30:00'),
      (10, 5, NULL, 'TS 学徒',    'h@test.com', NULL, NULL, '#dbeafe', '🧑🏻‍💻', '期待 TypeScript 配合 React 的实践。', 'APPROVED', '2024-03-12 09:00:00', '2024-03-12 09:00:00'),
      (11, 6, NULL, '类型控',     'i@test.com', NULL, NULL, '#dcfce7', '🧑🏼‍💻', 'infer 那一节很受用。', 'APPROVED', '2024-03-17 10:00:00', '2024-03-17 10:00:00'),
      (12, 7, NULL, 'Vue 用户',   'j@test.com', NULL, NULL, '#fef3c7', '🧑🏽‍💻', 'Pinia 的分层建议很中肯。', 'APPROVED', '2024-03-23 10:00:00', '2024-03-23 10:00:00'),
      (13, 8, NULL, '性能优化',   'k@test.com', NULL, NULL, '#e0e7ff', '🧑🏻‍💻', 'CLS 的图片占位经常被忽略。', 'APPROVED', '2024-04-03 10:00:00', '2024-04-03 10:00:00'),
      (14, 9, NULL, '运维小张',   'l@test.com', NULL, NULL, '#dbeafe', '🧑🏼‍💻', 'healthcheck 在 Compose 里确实好用。', 'APPROVED', '2024-04-11 10:00:00', '2024-04-11 10:00:00'),
      (15, 9, 14,   'Charlie',    'charlie@alex.dev', NULL, NULL, '#dcfce7', '🧑🏽‍💻', '注意 depends_on 只控制启动顺序，不保证应用就绪。', 'APPROVED', '2024-04-11 12:00:00', '2024-04-11 12:00:00'),
      (16, 13, NULL, 'Java 21',   'm@test.com', NULL, NULL, '#fef3c7', '🧑🏻‍💻', '虚拟线程搭配阻塞 IO 真的很香。', 'APPROVED', '2024-05-21 10:00:00', '2024-05-21 10:00:00'),
      (17, 15, NULL, 'AI 探索者', 'n@test.com', NULL, NULL, '#e0e7ff', '🧑🏼‍💻', 'RAG 的重排环节很关键，同感。', 'APPROVED', '2024-06-11 10:00:00', '2024-06-11 10:00:00'),
      (18, 15, 17,   'Admin',      'admin@alex.dev', NULL, NULL, '#dbeafe', '👑', '后续会补充评测方法。', 'APPROVED', '2024-06-11 11:00:00', '2024-06-11 11:00:00'),
      (19, 15, NULL, '待审核用户', 'o@test.com', NULL, NULL, '#dcfce7', '🧑🏽‍💻', '这条评论待审核，用于测试后台审核流程。', 'PENDING',  '2024-06-12 10:00:00', '2024-06-12 10:00:00'),
      (20, 16, NULL, 'Prompt 新手', 'p@test.com', NULL, NULL, '#fef3c7', '🧑🏻‍💻', '把 Prompt 当接口契约这个比喻很好。', 'APPROVED', '2024-06-21 10:00:00', '2024-06-21 10:00:00');

-- ============================================================
-- 10. 按评论数校准 posts.comment_count
-- ============================================================
UPDATE posts p
SET comment_count = (
    SELECT COUNT(*) FROM comments c
    WHERE c.post_id = p.id AND c.status = 'APPROVED'
);