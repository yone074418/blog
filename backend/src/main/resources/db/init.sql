CREATE DATABASE IF NOT EXISTS blog DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE blog;

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '加密后的密码',
    nickname VARCHAR(50) NOT NULL DEFAULT '' COMMENT '用户昵称',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    avatar VARCHAR(255) NOT NULL DEFAULT '' COMMENT '头像地址',
    bio VARCHAR(255) NOT NULL DEFAULT '' COMMENT '个人简介',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用，1正常',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_username (username),
    UNIQUE KEY uk_sys_user_email (email),
    UNIQUE KEY uk_sys_user_phone (phone),
    KEY idx_sys_user_status (status),
    KEY idx_sys_user_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT NOT NULL COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL COMMENT '角色标识',
    description VARCHAR(255) NOT NULL DEFAULT '' COMMENT '角色描述',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用，1正常',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_role_key (role_key),
    KEY idx_sys_role_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT NOT NULL COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_role_user_role (user_id, role_id),
    KEY idx_sys_user_role_user_id (user_id),
    KEY idx_sys_user_role_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT NOT NULL COMMENT '权限ID',
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    permission_key VARCHAR(100) NOT NULL COMMENT '权限标识',
    permission_type TINYINT NOT NULL DEFAULT 3 COMMENT '权限类型：1菜单，2按钮，3接口',
    parent_id BIGINT NOT NULL DEFAULT 0 COMMENT '父级权限ID，0表示顶级',
    path VARCHAR(255) NOT NULL DEFAULT '' COMMENT '前端路由路径或接口路径',
    method VARCHAR(20) NOT NULL DEFAULT '' COMMENT '请求方式：GET、POST、PUT、DELETE等',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用，1正常',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_permission_key (permission_key),
    KEY idx_sys_permission_parent_id (parent_id),
    KEY idx_sys_permission_type (permission_type),
    KEY idx_sys_permission_path_method (path, method),
    KEY idx_sys_permission_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT NOT NULL COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_permission_role_permission (role_id, permission_id),
    KEY idx_sys_role_permission_role_id (role_id),
    KEY idx_sys_role_permission_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

CREATE TABLE IF NOT EXISTS blog_category (
    id BIGINT NOT NULL COMMENT '分类ID',
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    slug VARCHAR(80) NOT NULL COMMENT '分类别名',
    description VARCHAR(255) NOT NULL DEFAULT '' COMMENT '分类描述',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用，1正常',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_blog_category_name (category_name),
    UNIQUE KEY uk_blog_category_slug (slug),
    KEY idx_blog_category_status_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章分类表';

CREATE TABLE IF NOT EXISTS blog_tag (
    id BIGINT NOT NULL COMMENT '标签ID',
    tag_name VARCHAR(50) NOT NULL COMMENT '标签名称',
    slug VARCHAR(80) NOT NULL COMMENT '标签别名',
    description VARCHAR(255) NOT NULL DEFAULT '' COMMENT '标签描述',
    article_count INT NOT NULL DEFAULT 0 COMMENT '文章数量',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用，1正常',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_blog_tag_name (tag_name),
    UNIQUE KEY uk_blog_tag_slug (slug),
    KEY idx_blog_tag_status (status),
    KEY idx_blog_tag_article_count (article_count)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章标签表';

CREATE TABLE IF NOT EXISTS blog_article (
    id BIGINT NOT NULL COMMENT '文章ID',
    author_id BIGINT NOT NULL COMMENT '作者用户ID',
    category_id BIGINT DEFAULT NULL COMMENT '分类ID',
    title VARCHAR(150) NOT NULL COMMENT '文章标题',
    summary VARCHAR(500) NOT NULL DEFAULT '' COMMENT '文章摘要',
    content LONGTEXT NOT NULL COMMENT '文章内容',
    cover_image VARCHAR(255) NOT NULL DEFAULT '' COMMENT '封面图片地址',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0草稿，1已发布，2已下架',
    is_top TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶：0否，1是',
    comment_status TINYINT NOT NULL DEFAULT 1 COMMENT '评论状态：0关闭，1开启',
    view_count BIGINT NOT NULL DEFAULT 0 COMMENT '浏览数',
    like_count BIGINT NOT NULL DEFAULT 0 COMMENT '点赞数',
    favorite_count BIGINT NOT NULL DEFAULT 0 COMMENT '收藏数',
    comment_count BIGINT NOT NULL DEFAULT 0 COMMENT '评论数',
    publish_time DATETIME DEFAULT NULL COMMENT '发布时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    KEY idx_blog_article_author_id (author_id),
    KEY idx_blog_article_category_id (category_id),
    KEY idx_blog_article_status_publish_time (status, publish_time),
    KEY idx_blog_article_is_top (is_top),
    KEY idx_blog_article_view_count (view_count),
    KEY idx_blog_article_like_count (like_count),
    FULLTEXT KEY ft_blog_article_title_summary (title, summary)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章表';

CREATE TABLE IF NOT EXISTS blog_article_tag (
    id BIGINT NOT NULL COMMENT '主键ID',
    article_id BIGINT NOT NULL COMMENT '文章ID',
    tag_id BIGINT NOT NULL COMMENT '标签ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_blog_article_tag_article_tag (article_id, tag_id),
    KEY idx_blog_article_tag_article_id (article_id),
    KEY idx_blog_article_tag_tag_id (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章标签关联表';

CREATE TABLE IF NOT EXISTS blog_comment (
    id BIGINT NOT NULL COMMENT '评论ID',
    article_id BIGINT NOT NULL COMMENT '文章ID',
    user_id BIGINT NOT NULL COMMENT '评论用户ID',
    parent_id BIGINT NOT NULL DEFAULT 0 COMMENT '父评论ID，0表示一级评论',
    root_id BIGINT NOT NULL DEFAULT 0 COMMENT '根评论ID，0表示一级评论',
    content VARCHAR(1000) NOT NULL COMMENT '评论内容',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0隐藏，1正常',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    KEY idx_blog_comment_article_id (article_id),
    KEY idx_blog_comment_user_id (user_id),
    KEY idx_blog_comment_parent_id (parent_id),
    KEY idx_blog_comment_root_id (root_id),
    KEY idx_blog_comment_status_create_time (status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章评论表';

CREATE TABLE IF NOT EXISTS blog_article_like (
    id BIGINT NOT NULL COMMENT '点赞ID',
    article_id BIGINT NOT NULL COMMENT '文章ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0取消，1有效',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_blog_article_like_article_user (article_id, user_id),
    KEY idx_blog_article_like_article_id (article_id),
    KEY idx_blog_article_like_user_id (user_id),
    KEY idx_blog_article_like_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章点赞表';

CREATE TABLE IF NOT EXISTS blog_article_favorite (
    id BIGINT NOT NULL COMMENT '收藏ID',
    article_id BIGINT NOT NULL COMMENT '文章ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0取消，1有效',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    delete_time DATETIME DEFAULT NULL COMMENT '删除时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_blog_article_favorite_article_user (article_id, user_id),
    KEY idx_blog_article_favorite_article_id (article_id),
    KEY idx_blog_article_favorite_user_id (user_id),
    KEY idx_blog_article_favorite_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章收藏表';

INSERT INTO sys_role (id, role_name, role_key, description, status)
VALUES
    (1001, '普通用户', 'user', '普通注册用户，拥有个人资料、文章、评论、点赞和收藏等基础权限', 1),
    (1002, '管理员', 'admin', '后台管理员，拥有内容和基础数据管理权限', 1),
    (1003, '超级管理员', 'super_admin', '系统最高权限角色，拥有全部管理权限', 1)
ON DUPLICATE KEY UPDATE
    role_name = VALUES(role_name),
    description = VALUES(description),
    status = VALUES(status),
    update_time = CURRENT_TIMESTAMP;

INSERT INTO sys_user (id, username, password, nickname, email, phone, avatar, bio, status, is_deleted)
VALUES
    (9001, 'user01', '$2a$10$KLvCjJ.9/iALkNS3sG48PO1qGmSLZHw.cHPLoaCuq5p2nvI4o1KYy', '普通测试用户', 'user01@example.com', NULL, '', '用于发文章、评论、点赞收藏的联调账号', 1, 0),
    (9002, 'admin01', '$2a$10$KLvCjJ.9/iALkNS3sG48PO1qGmSLZHw.cHPLoaCuq5p2nvI4o1KYy', '后台管理员', 'admin01@example.com', NULL, '', '用于后台内容管理的联调账号', 1, 0),
    (9003, 'root', '$2a$10$KLvCjJ.9/iALkNS3sG48PO1qGmSLZHw.cHPLoaCuq5p2nvI4o1KYy', '超级管理员', 'root@example.com', NULL, '', '用于角色权限管理的联调账号', 1, 0)
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    nickname = VALUES(nickname),
    email = VALUES(email),
    avatar = VALUES(avatar),
    bio = VALUES(bio),
    status = VALUES(status),
    is_deleted = VALUES(is_deleted),
    update_time = CURRENT_TIMESTAMP;

INSERT INTO sys_permission (id, permission_name, permission_key, permission_type, parent_id, path, method, sort_order, status)
VALUES
    (2001, '用户注册', 'api:auth:register', 3, 0, '/api/auth/register', 'POST', 10, 1),
    (2002, '用户登录', 'api:auth:login', 3, 0, '/api/auth/login', 'POST', 20, 1),
    (2003, '用户退出', 'api:auth:logout', 3, 0, '/api/auth/logout', 'POST', 30, 1),
    (2010, '查看当前用户', 'api:user:current', 3, 0, '/api/users/me', 'GET', 40, 1),
    (2011, '更新个人信息', 'api:user:update_profile', 3, 0, '/api/users/me', 'PUT', 50, 1),
    (2020, '文章列表', 'api:article:list', 3, 0, '/api/articles', 'GET', 100, 1),
    (2021, '文章详情', 'api:article:detail', 3, 0, '/api/articles/{id}', 'GET', 110, 1),
    (2022, '发布文章', 'api:article:create', 3, 0, '/api/articles', 'POST', 120, 1),
    (2023, '编辑文章', 'api:article:update', 3, 0, '/api/articles/{id}', 'PUT', 130, 1),
    (2024, '删除文章', 'api:article:delete', 3, 0, '/api/articles/{id}', 'DELETE', 140, 1),
    (2025, '预览文章', 'api:article:preview', 3, 0, '/api/articles/preview', 'POST', 150, 1),
    (2030, '评论文章', 'api:comment:create', 3, 0, '/api/comments', 'POST', 200, 1),
    (2031, '删除评论', 'api:comment:delete', 3, 0, '/api/comments/{id}', 'DELETE', 210, 1),
    (2040, '点赞文章', 'api:article:like', 3, 0, '/api/articles/{id}/like', 'POST', 300, 1),
    (2041, '取消点赞', 'api:article:unlike', 3, 0, '/api/articles/{id}/like', 'DELETE', 310, 1),
    (2050, '收藏文章', 'api:article:favorite', 3, 0, '/api/articles/{id}/favorite', 'POST', 320, 1),
    (2051, '取消收藏', 'api:article:unfavorite', 3, 0, '/api/articles/{id}/favorite', 'DELETE', 330, 1),
    (2060, '分类列表', 'api:category:list', 3, 0, '/api/categories', 'GET', 400, 1),
    (2070, '标签列表', 'api:tag:list', 3, 0, '/api/tags', 'GET', 410, 1),
    (3001, '后台用户管理', 'api:admin:user:manage', 3, 0, '/api/admin/users/**', '*', 1000, 1),
    (3002, '后台文章管理', 'api:admin:article:manage', 3, 0, '/api/admin/articles/**', '*', 1010, 1),
    (3003, '后台评论管理', 'api:admin:comment:manage', 3, 0, '/api/admin/comments/**', '*', 1020, 1),
    (3004, '后台分类管理', 'api:admin:category:manage', 3, 0, '/api/admin/categories/**', '*', 1030, 1),
    (3005, '后台标签管理', 'api:admin:tag:manage', 3, 0, '/api/admin/tags/**', '*', 1040, 1),
    (3999, '超级管理权限', 'api:admin:all', 3, 0, '/api/admin/**', '*', 9999, 1)
ON DUPLICATE KEY UPDATE
    permission_name = VALUES(permission_name),
    permission_type = VALUES(permission_type),
    parent_id = VALUES(parent_id),
    path = VALUES(path),
    method = VALUES(method),
    sort_order = VALUES(sort_order),
    status = VALUES(status),
    update_time = CURRENT_TIMESTAMP;

INSERT INTO sys_role_permission (id, role_id, permission_id)
VALUES
    (4001, 1001, 2010),
    (4002, 1001, 2011),
    (4003, 1001, 2022),
    (4004, 1001, 2023),
    (4005, 1001, 2024),
    (4006, 1001, 2025),
    (4007, 1001, 2030),
    (4008, 1001, 2031),
    (4009, 1001, 2040),
    (4010, 1001, 2041),
    (4011, 1001, 2050),
    (4012, 1001, 2051),
    (4101, 1002, 2010),
    (4102, 1002, 2011),
    (4103, 1002, 2022),
    (4104, 1002, 2023),
    (4105, 1002, 2024),
    (4106, 1002, 2025),
    (4107, 1002, 2030),
    (4108, 1002, 2031),
    (4109, 1002, 2040),
    (4110, 1002, 2041),
    (4111, 1002, 2050),
    (4112, 1002, 2051),
    (4113, 1002, 3001),
    (4114, 1002, 3002),
    (4115, 1002, 3003),
    (4116, 1002, 3004),
    (4117, 1002, 3005),
    (4201, 1003, 3999)
ON DUPLICATE KEY UPDATE
    role_id = VALUES(role_id),
    permission_id = VALUES(permission_id),
    update_time = CURRENT_TIMESTAMP;

INSERT INTO sys_user_role (id, user_id, role_id)
VALUES
    (9101, 9001, 1001),
    (9102, 9002, 1002),
    (9103, 9003, 1003)
ON DUPLICATE KEY UPDATE
    role_id = VALUES(role_id),
    is_deleted = 0,
    update_time = CURRENT_TIMESTAMP;

INSERT INTO blog_category (id, category_name, slug, description, sort_order, status)
VALUES
    (5001, 'Java', 'java', 'Java 技术文章分类', 10, 1),
    (5002, 'Spring Boot', 'spring-boot', 'Spring Boot 技术文章分类', 20, 1),
    (5003, 'MySQL', 'mysql', 'MySQL 数据库文章分类', 30, 1),
    (5004, '前端', 'frontend', '前端技术文章分类', 40, 1),
    (5005, '后端', 'backend', '后端技术文章分类', 50, 1)
ON DUPLICATE KEY UPDATE
    category_name = VALUES(category_name),
    description = VALUES(description),
    sort_order = VALUES(sort_order),
    status = VALUES(status),
    update_time = CURRENT_TIMESTAMP;

INSERT INTO blog_tag (id, tag_name, slug, description, status)
VALUES
    (6001, 'Java', 'java', 'Java 标签', 1),
    (6002, 'Spring Boot', 'spring-boot', 'Spring Boot 标签', 1),
    (6003, 'MyBatis Plus', 'mybatis-plus', 'MyBatis Plus 标签', 1),
    (6004, 'MySQL', 'mysql', 'MySQL 标签', 1),
    (6005, 'JWT', 'jwt', 'JWT 标签', 1),
    (6006, 'Spring Security', 'spring-security', 'Spring Security 标签', 1)
ON DUPLICATE KEY UPDATE
    tag_name = VALUES(tag_name),
    description = VALUES(description),
    status = VALUES(status),
    update_time = CURRENT_TIMESTAMP;

INSERT INTO blog_article (
    id, author_id, category_id, title, summary, content, cover_image,
    status, is_top, comment_status, view_count, like_count, favorite_count, comment_count,
    publish_time, create_time, update_time, is_deleted
)
VALUES
    (
        7001, 9002, 5002,
        '从登录到发文：一个技术博客 MVP 的前后端联调清单',
        '用一个最小可用博客系统串起登录、JWT、文章发布、评论、点赞、收藏和后台管理，适合做项目验收前的功能走查。',
        '# 从登录到发文：一个技术博客 MVP 的前后端联调清单

这篇文章用于项目初始化后的验收演示。你可以用游客身份打开首页和详情页，也可以用测试账号登录后继续做写作、评论、点赞和收藏。

## 游客可以做什么

- 浏览文章列表
- 打开文章详情
- 查看作者、分类、标签和统计数据

## 登录用户可以做什么

- 保存草稿
- 发布文章
- 评论文章
- 点赞和取消点赞
- 收藏和取消收藏

## 管理员可以做什么

管理员登录后可以进入后台，对用户、文章、评论、分类和标签进行管理。超级管理员还可以维护角色权限。

```text
user01 / 12345678
admin01 / 12345678
root / 12345678
```

如果这些路径都能走通，说明前后端的核心链路已经具备验收基础。',
        '',
        1, 1, 1, 168, 2, 1, 2,
        '2026-06-01 09:10:00', '2026-06-01 09:00:00', '2026-06-01 09:10:00', 0
    ),
    (
        7002, 9001, 5004,
        'Vue 3 写文章页：草稿、预览和发布按钮应该怎样组织',
        '写文章页面不只是一个 Markdown 编辑器，还需要清晰的表单状态、分类标签选择、草稿保存、预览和发布反馈。',
        '# Vue 3 写文章页：草稿、预览和发布按钮应该怎样组织

写文章页是博客系统里最核心的创作入口。一个舒服的写作流程通常包含这些步骤：

1. 输入标题和摘要
2. 选择分类和标签
3. 编写 Markdown 内容
4. 先保存草稿
5. 预览内容
6. 确认后发布

## 为什么要先保存草稿

草稿能降低用户的心理负担。用户不需要一次写完，也不需要担心误操作导致内容丢失。

## 预览有什么用

Markdown 的编辑态和阅读态并不完全一样。预览可以让用户在发布前检查标题层级、代码块、列表和引用是否符合预期。

这篇初始化文章可以用来测试“我的文章”和“我的草稿”页面的展示逻辑。',
        '',
        1, 0, 1, 96, 1, 1, 1,
        '2026-05-31 18:20:00', '2026-05-31 18:00:00', '2026-05-31 18:20:00', 0
    ),
    (
        7003, 9002, 5005,
        'JWT 接口鉴权：前端如何优雅处理 401 和 403',
        '统一 Axios 请求实例后，401 跳登录、403 给出权限不足提示，能让用户在异常情况下也知道下一步该做什么。',
        '# JWT 接口鉴权：前端如何优雅处理 401 和 403

前端和后端联调时，鉴权失败是最常见的问题之一。

## 401：未登录或登录过期

当前端收到 401 时，应该清理本地 token，并跳转到登录页。如果当前路由需要登录，可以把原路径放到 redirect 参数里，登录成功后再回来。

## 403：权限不足

403 不代表没登录，而是当前用户没有权限。比如普通用户访问后台，或者管理员访问超级管理员的角色权限页面，都应该给出明确提示。

## 请求封装建议

- 从 Pinia 或 localStorage 读取 token
- 自动追加 `Authorization: Bearer <token>`
- 统一解析 `Result<T>`
- 非 200 code 统一弹出中文错误信息

这样可以让页面代码更专注于业务本身。',
        '',
        1, 0, 1, 121, 1, 0, 1,
        '2026-05-30 10:35:00', '2026-05-30 10:10:00', '2026-05-30 10:35:00', 0
    ),
    (
        7004, 9003, 5003,
        '初始化数据为什么重要：让验收流程不再从空页面开始',
        '一个项目如果没有初始文章、评论、点赞和收藏，很多功能看起来会像没完成。种子数据能让验收路径更直观。',
        '# 初始化数据为什么重要：让验收流程不再从空页面开始

空数据库适合做自动化测试，但不适合人工验收。人工验收需要能立刻看到：

- 首页文章列表
- 文章详情
- 评论列表
- 点赞和收藏数字
- 后台管理表格数据

## 好的初始化数据应该具备什么

初始化数据要覆盖核心角色和核心业务对象，同时避免太复杂。

本项目的初始化脚本包含：

- 普通用户、管理员、超级管理员
- 分类和标签
- 已发布文章
- 评论
- 点赞
- 收藏

这样打开前端后，不需要先手工造数据，就可以直接走验收标准。',
        '',
        1, 0, 1, 88, 1, 1, 1,
        '2026-05-29 15:45:00', '2026-05-29 15:20:00', '2026-05-29 15:45:00', 0
    )
ON DUPLICATE KEY UPDATE
    author_id = VALUES(author_id),
    category_id = VALUES(category_id),
    title = VALUES(title),
    summary = VALUES(summary),
    content = VALUES(content),
    cover_image = VALUES(cover_image),
    status = VALUES(status),
    is_top = VALUES(is_top),
    comment_status = VALUES(comment_status),
    view_count = VALUES(view_count),
    like_count = VALUES(like_count),
    favorite_count = VALUES(favorite_count),
    comment_count = VALUES(comment_count),
    publish_time = VALUES(publish_time),
    create_time = VALUES(create_time),
    update_time = VALUES(update_time),
    is_deleted = VALUES(is_deleted);

INSERT INTO blog_article_tag (id, article_id, tag_id)
VALUES
    (7101, 7001, 6002),
    (7102, 7001, 6005),
    (7103, 7001, 6006),
    (7104, 7002, 6002),
    (7105, 7002, 6003),
    (7106, 7003, 6005),
    (7107, 7003, 6006),
    (7108, 7004, 6004)
ON DUPLICATE KEY UPDATE
    article_id = VALUES(article_id),
    tag_id = VALUES(tag_id),
    is_deleted = 0,
    update_time = CURRENT_TIMESTAMP;

INSERT INTO blog_comment (
    id, article_id, user_id, parent_id, root_id, content, status,
    create_time, update_time, is_deleted
)
VALUES
    (8001, 7001, 9001, 0, 0, '这篇文章刚好可以拿来验收游客浏览、登录评论和互动按钮。', 1, '2026-06-01 09:30:00', '2026-06-01 09:30:00', 0),
    (8002, 7001, 9003, 0, 0, '后台文章管理也能直接看到这些初始化内容，联调会顺很多。', 1, '2026-06-01 09:35:00', '2026-06-01 09:35:00', 0),
    (8003, 7002, 9002, 0, 0, '草稿和发布路径是写文章页最容易漏测的地方。', 1, '2026-05-31 19:00:00', '2026-05-31 19:00:00', 0),
    (8004, 7003, 9001, 0, 0, '401 和 403 分清楚之后，前端体验会稳定很多。', 1, '2026-05-30 11:00:00', '2026-05-30 11:00:00', 0),
    (8005, 7004, 9002, 0, 0, '初始化数据能让验收人员一进页面就知道系统已经跑起来了。', 1, '2026-05-29 16:10:00', '2026-05-29 16:10:00', 0)
ON DUPLICATE KEY UPDATE
    article_id = VALUES(article_id),
    user_id = VALUES(user_id),
    parent_id = VALUES(parent_id),
    root_id = VALUES(root_id),
    content = VALUES(content),
    status = VALUES(status),
    create_time = VALUES(create_time),
    update_time = VALUES(update_time),
    is_deleted = VALUES(is_deleted);

INSERT INTO blog_article_like (id, article_id, user_id, status, create_time, update_time, is_deleted)
VALUES
    (8101, 7001, 9001, 1, '2026-06-01 09:40:00', '2026-06-01 09:40:00', 0),
    (8102, 7001, 9003, 1, '2026-06-01 09:42:00', '2026-06-01 09:42:00', 0),
    (8103, 7002, 9002, 1, '2026-05-31 19:05:00', '2026-05-31 19:05:00', 0),
    (8104, 7003, 9001, 1, '2026-05-30 11:05:00', '2026-05-30 11:05:00', 0),
    (8105, 7004, 9002, 1, '2026-05-29 16:15:00', '2026-05-29 16:15:00', 0)
ON DUPLICATE KEY UPDATE
    status = VALUES(status),
    update_time = VALUES(update_time),
    delete_time = NULL,
    is_deleted = VALUES(is_deleted);

INSERT INTO blog_article_favorite (id, article_id, user_id, status, create_time, update_time, is_deleted)
VALUES
    (8201, 7001, 9001, 1, '2026-06-01 09:45:00', '2026-06-01 09:45:00', 0),
    (8202, 7002, 9002, 1, '2026-05-31 19:10:00', '2026-05-31 19:10:00', 0),
    (8203, 7004, 9001, 1, '2026-05-29 16:20:00', '2026-05-29 16:20:00', 0)
ON DUPLICATE KEY UPDATE
    status = VALUES(status),
    update_time = VALUES(update_time),
    delete_time = NULL,
    is_deleted = VALUES(is_deleted);

UPDATE blog_tag t
SET article_count = (
    SELECT COUNT(*)
    FROM blog_article_tag at
    INNER JOIN blog_article a ON a.id = at.article_id
    WHERE at.tag_id = t.id
      AND at.is_deleted = 0
      AND a.is_deleted = 0
      AND a.status = 1
)
WHERE t.id IN (6001, 6002, 6003, 6004, 6005, 6006);

-- Realistic seed data for local demos. This block is idempotent and uses fixed
-- ID ranges so the seeded content is easy to identify:
-- users 9201-9250, articles 7301-7420, article tags 760000+, comments 780000+,
-- likes 790000+, favorites 795000+.

INSERT INTO blog_category (id, category_name, slug, description, sort_order, status)
VALUES
    (5006, '架构设计', 'architecture', '系统架构、技术选型和工程治理相关内容', 60, 1),
    (5007, 'DevOps', 'devops', '部署、CI/CD、容器化和可观测性实践', 70, 1),
    (5008, '数据结构与算法', 'algorithm', '算法题解、复杂度分析和基础数据结构', 80, 1),
    (5009, '云原生', 'cloud-native', '微服务、Kubernetes、服务网格和云平台实践', 90, 1),
    (5010, 'AI 工程', 'ai-engineering', 'AI 应用开发、提示词工程和模型集成', 100, 1),
    (5011, '项目复盘', 'project-review', '真实项目开发、踩坑记录和复盘总结', 110, 1),
    (5012, '面试经验', 'interview', '后端、前端和全栈工程师面试准备', 120, 1)
ON DUPLICATE KEY UPDATE
    category_name = VALUES(category_name),
    slug = VALUES(slug),
    description = VALUES(description),
    sort_order = VALUES(sort_order),
    status = VALUES(status),
    update_time = CURRENT_TIMESTAMP;

INSERT INTO blog_tag (id, tag_name, slug, description, status)
VALUES
    (6007, 'Redis', 'redis', 'Redis 缓存、分布式锁和性能优化', 1),
    (6008, 'Vue 3', 'vue-3', 'Vue 3 前端工程和组件设计', 1),
    (6009, 'TypeScript', 'typescript', 'TypeScript 类型系统和工程实践', 1),
    (6010, 'Docker', 'docker', 'Docker 镜像、容器和部署实践', 1),
    (6011, 'Kubernetes', 'kubernetes', 'Kubernetes 编排和云原生实践', 1),
    (6012, '微服务', 'microservices', '微服务拆分、网关和服务治理', 1),
    (6013, 'DDD', 'ddd', '领域驱动设计和复杂业务建模', 1),
    (6014, '性能优化', 'performance', '接口、数据库和前端性能优化', 1),
    (6015, '代码质量', 'code-quality', '测试、重构、规范和工程质量', 1),
    (6016, 'REST API', 'rest-api', 'RESTful API 设计和接口联调', 1),
    (6017, 'OpenAPI', 'openapi', '接口文档、Swagger 和契约管理', 1),
    (6018, 'GitHub Actions', 'github-actions', '自动化测试和持续集成工作流', 1),
    (6019, 'Linux', 'linux', 'Linux 命令、服务器和排障技巧', 1),
    (6020, 'Nginx', 'nginx', 'Nginx 反向代理、静态资源和网关配置', 1),
    (6021, '消息队列', 'message-queue', '异步任务、削峰填谷和事件驱动', 1),
    (6022, '单元测试', 'unit-testing', 'JUnit、MockMvc 和测试设计', 1)
ON DUPLICATE KEY UPDATE
    tag_name = VALUES(tag_name),
    slug = VALUES(slug),
    description = VALUES(description),
    status = VALUES(status),
    update_time = CURRENT_TIMESTAMP;

DROP PROCEDURE IF EXISTS seed_realistic_blog_data;
DELIMITER $$
CREATE PROCEDURE seed_realistic_blog_data()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE j INT DEFAULT 1;
    DECLARE article_status TINYINT DEFAULT 1;
    DECLARE article_id BIGINT DEFAULT 0;
    DECLARE publish_at DATETIME DEFAULT NULL;

    WHILE i <= 50 DO
        INSERT INTO sys_user (
            id, username, password, nickname, email, phone, avatar, bio,
            status, last_login_time, create_time, update_time, is_deleted
        )
        VALUES (
            9200 + i,
            CONCAT('dev', LPAD(i, 2, '0')),
            '$2a$10$KLvCjJ.9/iALkNS3sG48PO1qGmSLZHw.cHPLoaCuq5p2nvI4o1KYy',
            CASE MOD(i, 10)
                WHEN 0 THEN CONCAT('全栈工程师', i)
                WHEN 1 THEN CONCAT('后端开发者', i)
                WHEN 2 THEN CONCAT('前端开发者', i)
                WHEN 3 THEN CONCAT('架构笔记', i)
                WHEN 4 THEN CONCAT('云原生实践者', i)
                WHEN 5 THEN CONCAT('数据库观察员', i)
                WHEN 6 THEN CONCAT('测试工程师', i)
                WHEN 7 THEN CONCAT('算法学习者', i)
                WHEN 8 THEN CONCAT('AI 应用开发者', i)
                ELSE CONCAT('技术写作者', i)
            END,
            CONCAT('dev', LPAD(i, 2, '0'), '@example.com'),
            CONCAT('1390000', LPAD(i, 4, '0')),
            CONCAT('https://api.dicebear.com/7.x/initials/svg?seed=dev', LPAD(i, 2, '0')),
            CASE MOD(i, 8)
                WHEN 0 THEN '长期记录后端服务、数据库和接口设计中的真实经验。'
                WHEN 1 THEN '喜欢把复杂问题拆成清晰的小模块，也喜欢写复盘。'
                WHEN 2 THEN '关注前端工程化、组件体验和可维护性。'
                WHEN 3 THEN '常写 Spring Boot、MyBatis Plus 和安全认证相关内容。'
                WHEN 4 THEN '在云原生、CI/CD 和容器化部署里持续踩坑。'
                WHEN 5 THEN '偏爱性能优化、SQL 分析和系统稳定性建设。'
                WHEN 6 THEN '习惯用测试和文档把项目质量往前推一点。'
                ELSE '持续学习 Java、Vue、AI 工程和产品化落地。'
            END,
            CASE WHEN MOD(i, 25) = 0 THEN 0 ELSE 1 END,
            DATE_SUB('2026-06-02 20:00:00', INTERVAL (i * 3) HOUR),
            DATE_SUB('2026-04-01 09:00:00', INTERVAL i HOUR),
            DATE_SUB('2026-06-02 20:00:00', INTERVAL i HOUR),
            0
        )
        ON DUPLICATE KEY UPDATE
            password = VALUES(password),
            nickname = VALUES(nickname),
            email = VALUES(email),
            phone = VALUES(phone),
            avatar = VALUES(avatar),
            bio = VALUES(bio),
            status = VALUES(status),
            last_login_time = VALUES(last_login_time),
            is_deleted = VALUES(is_deleted),
            update_time = VALUES(update_time);

        INSERT INTO sys_user_role (id, user_id, role_id)
        VALUES (9300 + i, 9200 + i, 1001)
        ON DUPLICATE KEY UPDATE
            role_id = VALUES(role_id),
            is_deleted = 0,
            update_time = CURRENT_TIMESTAMP;

        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 120 DO
        SET article_id = 7300 + i;
        SET article_status = CASE
            WHEN MOD(i, 28) = 0 THEN 2
            WHEN MOD(i, 15) = 0 THEN 0
            ELSE 1
        END;
        SET publish_at = CASE
            WHEN article_status = 1 THEN DATE_SUB('2026-06-02 10:00:00', INTERVAL (i * 6) HOUR)
            ELSE NULL
        END;

        INSERT INTO blog_article (
            id, author_id, category_id, title, summary, content, cover_image,
            status, is_top, comment_status, view_count, like_count, favorite_count,
            comment_count, publish_time, create_time, update_time, is_deleted
        )
        VALUES (
            article_id,
            9201 + MOD(i - 1, 50),
            5001 + MOD(i - 1, 12),
            CASE MOD(i, 20)
                WHEN 0 THEN CONCAT('Spring Boot 项目启动慢的排查清单：第 ', i, ' 次真实记录')
                WHEN 1 THEN CONCAT('从接口返回值开始整理一个可维护的博客后端：案例 ', i)
                WHEN 2 THEN CONCAT('Vue 3 写后台表格时最容易忽略的状态设计：实践 ', i)
                WHEN 3 THEN CONCAT('MySQL 分页、索引和排序的几个细节：复盘 ', i)
                WHEN 4 THEN CONCAT('JWT 登录失效以后，前后端应该怎样配合：笔记 ', i)
                WHEN 5 THEN CONCAT('一次评论模块联调带来的数据一致性思考：记录 ', i)
                WHEN 6 THEN CONCAT('用 MyBatis Plus 写 CRUD，哪些地方不能偷懒：第 ', i, ' 篇')
                WHEN 7 THEN CONCAT('技术博客首页如何组织分类、标签和热门文章：方案 ', i)
                WHEN 8 THEN CONCAT('从 0 到可上线：一个后端 MVP 的拆解方法 ', i)
                WHEN 9 THEN CONCAT('Redis 缓存预留设计：现在不用，也要留好边界 ', i)
                WHEN 10 THEN CONCAT('Docker 部署 Spring Boot 服务的本地演练 ', i)
                WHEN 11 THEN CONCAT('Nginx 代理前后端分离项目时的常见坑 ', i)
                WHEN 12 THEN CONCAT('权限控制不是菜单隐藏：接口鉴权实践 ', i)
                WHEN 13 THEN CONCAT('写文章页面的草稿、预览和发布流程设计 ', i)
                WHEN 14 THEN CONCAT('后台管理列表筛选条件应该怎样设计 ', i)
                WHEN 15 THEN CONCAT('测试数据为什么要像真实用户一样有节奏 ', i)
                WHEN 16 THEN CONCAT('一次 SQL 统计字段不一致的修复过程 ', i)
                WHEN 17 THEN CONCAT('OpenAPI 文档如何帮助前后端少吵架 ', i)
                WHEN 18 THEN CONCAT('GitHub Actions 跑 Maven 测试的最小配置 ', i)
                ELSE CONCAT('技术项目复盘：把可用性放在炫技前面 ', i)
            END,
            CASE MOD(i, 10)
                WHEN 0 THEN '围绕真实项目开发中的配置、联调、权限和数据一致性问题，整理一套可以直接复用的排查思路。'
                WHEN 1 THEN '这篇文章从一个具体模块切入，记录需求拆解、代码实现、测试验证和上线前检查。'
                WHEN 2 THEN '适合正在做 Spring Boot + Vue 前后端分离项目的同学，用来对照自己的实现细节。'
                WHEN 3 THEN '文章包含一些容易被忽略的小问题，比如状态值、分页排序、接口错误码和后台筛选。'
                WHEN 4 THEN '不是纯理论，而是把项目中实际遇到的问题整理成可操作的清单。'
                WHEN 5 THEN '重点讨论数据表、服务层和页面状态之间如何保持一致，避免后期维护成本暴涨。'
                WHEN 6 THEN '从代码结构、数据库脚本和接口文档三个角度，复盘一次功能落地过程。'
                WHEN 7 THEN '用博客系统里的常见业务对象，解释如何做更清晰的工程边界。'
                WHEN 8 THEN '读完可以直接拿去检查自己的项目，尤其适合 MVP 阶段联调前使用。'
                ELSE '这是一篇偏实践的技术笔记，关注稳定、清晰、可维护，而不是堆砌复杂方案。'
            END,
            CONCAT(
                '# ', CASE MOD(i, 6)
                    WHEN 0 THEN '问题背景'
                    WHEN 1 THEN '实现思路'
                    WHEN 2 THEN '联调过程'
                    WHEN 3 THEN '排查记录'
                    WHEN 4 THEN '工程复盘'
                    ELSE '方案整理'
                END, '\n\n',
                '这篇文章来自本地种子数据，用来模拟真实技术博客里的长内容。它包含背景、方案、实现细节和复盘，方便测试文章详情、Markdown 渲染、后台管理和搜索筛选。\n\n',
                '## 背景\n\n',
                '在一个多用户技术博客系统里，空数据页面很难验证交互是否自然。真实感数据应该覆盖不同作者、分类、标签、状态、评论、点赞和收藏。\n\n',
                '## 关键点\n\n',
                '- 保持文章发布时间有先后顺序\n',
                '- 不同文章拥有不同的分类和标签\n',
                '- 草稿、已发布、下架文章都要出现\n',
                '- 评论和互动数量要与真实记录一致\n',
                '- 后台表格要能看到足够多的筛选样本\n\n',
                '## 实践建议\n\n',
                '先保证核心数据稳定，再补充更多视觉和统计数据。对于 MVP 项目来说，真实感来自业务关系完整，而不是单纯堆数量。\n\n',
                '## 小结\n\n',
                '第 ', i, ' 篇文章用于验证列表、详情、权限和后台管理流程。'
            ),
            CONCAT('https://picsum.photos/seed/blog-', article_id, '/960/420'),
            article_status,
            CASE WHEN MOD(i, 37) = 0 THEN 1 ELSE 0 END,
            CASE WHEN MOD(i, 19) = 0 THEN 0 ELSE 1 END,
            CASE WHEN article_status = 1 THEN 80 + MOD(i * 73, 2200) ELSE 0 END,
            0,
            0,
            0,
            publish_at,
            DATE_SUB(COALESCE(publish_at, '2026-06-02 10:00:00'), INTERVAL 2 HOUR),
            DATE_SUB('2026-06-02 18:00:00', INTERVAL i HOUR),
            0
        )
        ON DUPLICATE KEY UPDATE
            author_id = VALUES(author_id),
            category_id = VALUES(category_id),
            title = VALUES(title),
            summary = VALUES(summary),
            content = VALUES(content),
            cover_image = VALUES(cover_image),
            status = VALUES(status),
            is_top = VALUES(is_top),
            comment_status = VALUES(comment_status),
            view_count = VALUES(view_count),
            publish_time = VALUES(publish_time),
            create_time = VALUES(create_time),
            update_time = VALUES(update_time),
            is_deleted = VALUES(is_deleted);

        INSERT INTO blog_article_tag (id, article_id, tag_id)
        VALUES
            (760000 + i * 10 + 1, article_id, 6001 + MOD(i, 22)),
            (760000 + i * 10 + 2, article_id, 6001 + MOD(i + 5, 22)),
            (760000 + i * 10 + 3, article_id, 6001 + MOD(i + 11, 22))
        ON DUPLICATE KEY UPDATE
            article_id = VALUES(article_id),
            tag_id = VALUES(tag_id),
            is_deleted = 0,
            update_time = CURRENT_TIMESTAMP;

        IF article_status = 1 THEN
            SET j = 1;
            WHILE j <= 4 DO
                INSERT INTO blog_comment (
                    id, article_id, user_id, parent_id, root_id, content, status,
                    create_time, update_time, is_deleted
                )
                VALUES (
                    780000 + i * 10 + j,
                    article_id,
                    9201 + MOD(i + j * 2, 50),
                    0,
                    0,
                    CASE MOD(i + j, 8)
                        WHEN 0 THEN '这篇写得很像真实项目里的复盘，尤其是数据一致性那部分很有用。'
                        WHEN 1 THEN '收藏了，后面做后台管理筛选的时候可以照着检查一遍。'
                        WHEN 2 THEN '接口状态和页面提示这里讲得清楚，联调时确实经常踩坑。'
                        WHEN 3 THEN '希望后面可以再补一篇关于测试用例设计的详细文章。'
                        WHEN 4 THEN '这个思路适合 MVP 阶段，先跑通业务闭环，再慢慢优化。'
                        WHEN 5 THEN '分类和标签的关系解释得不错，新手看起来不会太绕。'
                        WHEN 6 THEN '我之前也遇到过类似问题，最后也是靠日志和数据回填定位的。'
                        ELSE '文章内容不空泛，有背景、有步骤，也有结论，读起来比较顺。'
                    END,
                    CASE WHEN MOD(i + j, 31) = 0 THEN 0 ELSE 1 END,
                    DATE_ADD(publish_at, INTERVAL (j * 18) MINUTE),
                    DATE_ADD(publish_at, INTERVAL (j * 18) MINUTE),
                    0
                )
                ON DUPLICATE KEY UPDATE
                    article_id = VALUES(article_id),
                    user_id = VALUES(user_id),
                    parent_id = VALUES(parent_id),
                    root_id = VALUES(root_id),
                    content = VALUES(content),
                    status = VALUES(status),
                    create_time = VALUES(create_time),
                    update_time = VALUES(update_time),
                    is_deleted = VALUES(is_deleted);

                SET j = j + 1;
            END WHILE;

            SET j = 1;
            WHILE j <= 8 DO
                INSERT INTO blog_article_like (
                    id, article_id, user_id, status, create_time, update_time, is_deleted
                )
                VALUES (
                    790000 + i * 10 + j,
                    article_id,
                    9201 + MOD(i + j * 3, 50),
                    1,
                    DATE_ADD(publish_at, INTERVAL (j * 11) MINUTE),
                    DATE_ADD(publish_at, INTERVAL (j * 11) MINUTE),
                    0
                )
                ON DUPLICATE KEY UPDATE
                    status = VALUES(status),
                    update_time = VALUES(update_time),
                    delete_time = NULL,
                    is_deleted = VALUES(is_deleted);

                SET j = j + 1;
            END WHILE;

            SET j = 1;
            WHILE j <= 4 DO
                INSERT INTO blog_article_favorite (
                    id, article_id, user_id, status, create_time, update_time, is_deleted
                )
                VALUES (
                    795000 + i * 10 + j,
                    article_id,
                    9201 + MOD(i + j * 7, 50),
                    1,
                    DATE_ADD(publish_at, INTERVAL (j * 23) MINUTE),
                    DATE_ADD(publish_at, INTERVAL (j * 23) MINUTE),
                    0
                )
                ON DUPLICATE KEY UPDATE
                    status = VALUES(status),
                    update_time = VALUES(update_time),
                    delete_time = NULL,
                    is_deleted = VALUES(is_deleted);

                SET j = j + 1;
            END WHILE;
        END IF;

        SET i = i + 1;
    END WHILE;
END$$
DELIMITER ;

CALL seed_realistic_blog_data();
DROP PROCEDURE seed_realistic_blog_data;

UPDATE blog_article a
SET
    comment_count = (
        SELECT COUNT(*)
        FROM blog_comment c
        WHERE c.article_id = a.id
          AND c.status = 1
          AND c.is_deleted = 0
    ),
    like_count = (
        SELECT COUNT(*)
        FROM blog_article_like l
        WHERE l.article_id = a.id
          AND l.status = 1
          AND l.is_deleted = 0
    ),
    favorite_count = (
        SELECT COUNT(*)
        FROM blog_article_favorite f
        WHERE f.article_id = a.id
          AND f.status = 1
          AND f.is_deleted = 0
    )
WHERE a.id BETWEEN 7001 AND 7420
  AND a.is_deleted = 0;

UPDATE blog_tag t
SET article_count = (
    SELECT COUNT(*)
    FROM blog_article_tag at
    INNER JOIN blog_article a ON a.id = at.article_id
    WHERE at.tag_id = t.id
      AND at.is_deleted = 0
      AND a.is_deleted = 0
      AND a.status = 1
)
WHERE t.id BETWEEN 6001 AND 6022;
