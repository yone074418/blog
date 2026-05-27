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
