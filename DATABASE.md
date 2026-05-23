

## 1. 数据库设计概述

### 1.1 设计目标

本数据库用于支撑一个多用户技术博客系统，系统核心功能包括：

- 用户注册与登录
- 用户角色与权限控制
- 文章发布、草稿保存、文章预览
- 分类与标签管理
- 评论互动
- 点赞与收藏
- 后台管理
- 操作日志记录

数据库设计重点是保证：

- 业务结构清晰
- 表之间关系明确
- 支持后续功能扩展
- 支持权限控制
- 支持文章、评论、点赞、收藏等核心数据统计
- 避免直接物理删除核心数据，优先使用逻辑删除

### 1.2 数据库类型

建议使用 MySQL 作为主数据库。

推荐版本：

- MySQL 8.x

### 1.3 命名规范

表名建议使用小写字母加下划线。

字段名建议使用小写字母加下划线。

主键统一使用 id 作为字段名。

时间字段统一使用：

- create_time：创建时间
- update_time：更新时间
- delete_time：删除时间

逻辑删除字段统一使用：

- is_deleted

状态字段统一使用：

- status

---

## 2. 数据表总览

| 表名 | 说明 | 是否 MVP 必需 |
| --- | --- | --- |
| sys_user | 用户表 | 是 |
| sys_role | 角色表 | 是 |
| sys_user_role | 用户角色关联表 | 是 |
| sys_permission | 权限表 | 是 |
| sys_role_permission | 角色权限关联表 | 是 |
| blog_article | 文章表 | 是 |
| blog_category | 分类表 | 是 |
| blog_tag | 标签表 | 是 |
| blog_article_tag | 文章标签关联表 | 是 |
| blog_comment | 评论表 | 是 |
| blog_article_like | 文章点赞表 | 是 |
| blog_article_favorite | 文章收藏表 | 是 |
| blog_article_view | 文章浏览记录表 | 可选 |
| sys_file | 文件资源表 | 可选 |
| sys_operation_log | 操作日志表 | 可选 |
| sys_notice | 通知表 | 后续版本 |

---

## 3. 用户与权限相关表

## 3.1 用户表：sys_user

### 表说明

用于存储系统用户信息，包括普通用户、管理员和超级管理员。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 用户 ID，主键 |
| username | varchar(50) | 是 | 用户名，唯一 |
| password | varchar(255) | 是 | 加密后的密码 |
| nickname | varchar(50) | 是 | 用户昵称 |
| email | varchar(100) | 否 | 邮箱，建议唯一 |
| phone | varchar(20) | 否 | 手机号，建议唯一 |
| avatar | varchar(255) | 否 | 用户头像地址 |
| bio | varchar(255) | 否 | 个人简介 |
| status | tinyint | 是 | 用户状态 |
| last_login_time | datetime | 否 | 最后登录时间 |
| create_time | datetime | 是 | 创建时间 |
| update_time | datetime | 是 | 更新时间 |
| is_deleted | tinyint | 是 | 是否逻辑删除 |

### 状态说明

| status 值 | 说明 |
| --- | --- |
| 0 | 禁用 |
| 1 | 正常 |

### 设计说明

- 密码不能明文存储，建议使用 BCrypt 加密。
- username 必须唯一。
- email 和 phone 如果作为登录方式，也需要唯一。
- 用户删除建议使用逻辑删除。
- 普通用户注册后默认状态为正常。

---

## 3.2 角色表：sys_role

### 表说明

用于存储系统角色信息，例如普通用户、管理员、超级管理员。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 角色 ID，主键 |
| role_name | varchar(50) | 是 | 角色名称 |
| role_key | varchar(50) | 是 | 角色标识，唯一 |
| description | varchar(255) | 否 | 角色描述 |
| status | tinyint | 是 | 角色状态 |
| create_time | datetime | 是 | 创建时间 |
| update_time | datetime | 是 | 更新时间 |
| is_deleted | tinyint | 是 | 是否逻辑删除 |

### 角色建议

| role_key | 角色说明 |
| --- | --- |
| visitor | 游客 |
| user | 普通用户 |
| admin | 管理员 |
| super_admin | 超级管理员 |

### 设计说明

- 游客一般不需要真实存入用户角色关联表，可以作为未登录状态处理。
- 普通用户注册后默认绑定 user 角色。
- 管理员和超级管理员建议由后台创建或数据库初始化。

---

## 3.3 用户角色关联表：sys_user_role

### 表说明

用于维护用户和角色之间的多对多关系。

一个用户可以拥有多个角色，一个角色也可以分配给多个用户。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 主键 ID |
| user_id | bigint | 是 | 用户 ID |
| role_id | bigint | 是 | 角色 ID |
| create_time | datetime | 是 | 创建时间 |

### 设计说明

- user_id 对应 sys_user.id。
- role_id 对应 sys_role.id。
- 需要限制同一个用户不能重复绑定同一个角色。
- MVP 阶段也可以设计为一个用户一个角色，但保留中间表有利于后续扩展。

---

## 3.4 权限表：sys_permission

### 表说明

用于存储系统权限信息，可以控制菜单权限、按钮权限和接口权限。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 权限 ID，主键 |
| permission_name | varchar(100) | 是 | 权限名称 |
| permission_key | varchar(100) | 是 | 权限标识，唯一 |
| permission_type | tinyint | 是 | 权限类型 |
| parent_id | bigint | 否 | 父级权限 ID |
| path | varchar(255) | 否 | 前端路由路径或接口路径 |
| method | varchar(20) | 否 | 请求方式，如 GET、POST、PUT、DELETE |
| sort_order | int | 否 | 排序值 |
| status | tinyint | 是 | 权限状态 |
| create_time | datetime | 是 | 创建时间 |
| update_time | datetime | 是 | 更新时间 |
| is_deleted | tinyint | 是 | 是否逻辑删除 |

### 权限类型说明

| permission_type 值 | 说明 |
| --- | --- |
| 1 | 菜单权限 |
| 2 | 按钮权限 |
| 3 | 接口权限 |

### 设计说明

- 后台菜单显示可以根据菜单权限控制。
- 页面按钮显示可以根据按钮权限控制。
- 后端接口必须根据接口权限进行校验。
- 前端隐藏按钮不能代替后端权限校验。

---

## 3.5 角色权限关联表：sys_role_permission

### 表说明

用于维护角色和权限之间的多对多关系。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 主键 ID |
| role_id | bigint | 是 | 角色 ID |
| permission_id | bigint | 是 | 权限 ID |
| create_time | datetime | 是 | 创建时间 |

### 设计说明

- role_id 对应 sys_role.id。
- permission_id 对应 sys_permission.id。
- 需要限制同一个角色不能重复绑定同一个权限。

---

## 4. 文章相关表

## 4.1 文章表：blog_article

### 表说明

用于存储文章主体信息，包括草稿、已发布文章、下架文章等。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 文章 ID，主键 |
| author_id | bigint | 是 | 作者用户 ID |
| category_id | bigint | 否 | 分类 ID |
| title | varchar(200) | 是 | 文章标题 |
| summary | varchar(500) | 否 | 文章摘要 |
| content | longtext | 是 | 文章正文内容 |
| cover_image | varchar(255) | 否 | 文章封面图 |
| status | tinyint | 是 | 文章状态 |
| view_count | int | 是 | 浏览数量 |
| like_count | int | 是 | 点赞数量 |
| favorite_count | int | 是 | 收藏数量 |
| comment_count | int | 是 | 评论数量 |
| is_top | tinyint | 是 | 是否置顶 |
| is_recommend | tinyint | 是 | 是否推荐 |
| publish_time | datetime | 否 | 发布时间 |
| create_time | datetime | 是 | 创建时间 |
| update_time | datetime | 是 | 更新时间 |
| is_deleted | tinyint | 是 | 是否逻辑删除 |
| delete_time | datetime | 否 | 删除时间 |

### 文章状态说明

| status 值 | 说明 |
| --- | --- |
| 0 | 草稿 |
| 1 | 已发布 |
| 2 | 已下架 |
| 3 | 待审核 |
| 4 | 审核不通过 |

### 设计说明

- 草稿文章只有作者本人可以查看。
- 已发布文章可以被游客和登录用户查看。
- 已下架文章不在前台展示。
- 删除文章建议使用逻辑删除。
- view_count、like_count、favorite_count、comment_count 是冗余统计字段，用于提升列表查询性能。
- 点赞、收藏、评论的真实记录应以对应记录表为准。
- category_id 可以为空，但发布时建议要求必须选择分类。

---

## 4.2 分类表：blog_category

### 表说明

用于存储文章分类，例如 Java、前端、后端、数据库等。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 分类 ID，主键 |
| category_name | varchar(100) | 是 | 分类名称 |
| description | varchar(255) | 否 | 分类描述 |
| sort_order | int | 否 | 排序值 |
| status | tinyint | 是 | 分类状态 |
| create_time | datetime | 是 | 创建时间 |
| update_time | datetime | 是 | 更新时间 |
| is_deleted | tinyint | 是 | 是否逻辑删除 |

### 状态说明

| status 值 | 说明 |
| --- | --- |
| 0 | 禁用 |
| 1 | 启用 |

### 设计说明

- 分类名称建议唯一。
- 分类禁用后，前台不展示该分类。
- 已有文章使用的分类不建议直接物理删除。

---

## 4.3 标签表：blog_tag

### 表说明

用于存储文章标签，例如 Spring Boot、Redis、MySQL、JWT 等。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 标签 ID，主键 |
| tag_name | varchar(100) | 是 | 标签名称 |
| status | tinyint | 是 | 标签状态 |
| create_time | datetime | 是 | 创建时间 |
| update_time | datetime | 是 | 更新时间 |
| is_deleted | tinyint | 是 | 是否逻辑删除 |

### 状态说明

| status 值 | 说明 |
| --- | --- |
| 0 | 禁用 |
| 1 | 启用 |

### 设计说明

- 标签名称建议唯一。
- 标签和文章是多对多关系。
- 标签可以由管理员维护。
- 后续也可以允许用户发布文章时创建新标签，但需要审核或去重。

---

## 4.4 文章标签关联表：blog_article_tag

### 表说明

用于维护文章和标签之间的多对多关系。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 主键 ID |
| article_id | bigint | 是 | 文章 ID |
| tag_id | bigint | 是 | 标签 ID |
| create_time | datetime | 是 | 创建时间 |

### 设计说明

- article_id 对应 blog_article.id。
- tag_id 对应 blog_tag.id。
- 同一篇文章不能重复绑定同一个标签。
- 删除文章时，可以逻辑删除文章，不一定需要删除关联记录。
- 如果物理删除文章，需要同步删除对应关联记录。

---

## 5. 评论相关表

## 5.1 评论表：blog_comment

### 表说明

用于存储文章评论。

MVP 阶段可以只做一级评论，后续可通过 parent_id 支持评论回复。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 评论 ID，主键 |
| article_id | bigint | 是 | 文章 ID |
| user_id | bigint | 是 | 评论用户 ID |
| parent_id | bigint | 否 | 父评论 ID |
| reply_user_id | bigint | 否 | 被回复用户 ID |
| content | varchar(1000) | 是 | 评论内容 |
| status | tinyint | 是 | 评论状态 |
| like_count | int | 是 | 评论点赞数 |
| create_time | datetime | 是 | 创建时间 |
| update_time | datetime | 是 | 更新时间 |
| is_deleted | tinyint | 是 | 是否逻辑删除 |
| delete_time | datetime | 否 | 删除时间 |

### 评论状态说明

| status 值 | 说明 |
| --- | --- |
| 0 | 隐藏 |
| 1 | 正常 |
| 2 | 待审核 |
| 3 | 审核不通过 |

### 设计说明

- article_id 对应 blog_article.id。
- user_id 对应 sys_user.id。
- parent_id 为空表示一级评论。
- parent_id 不为空表示回复某条评论。
- MVP 阶段可以先不展示多级回复，但字段可以提前预留。
- 删除评论建议使用逻辑删除。
- 新增评论时，需要同步增加文章表 comment_count。
- 删除评论时，需要同步减少文章表 comment_count。

---

## 6. 点赞与收藏相关表

## 6.1 文章点赞表：blog_article_like

### 表说明

用于记录用户对文章的点赞行为。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 主键 ID |
| article_id | bigint | 是 | 文章 ID |
| user_id | bigint | 是 | 用户 ID |
| create_time | datetime | 是 | 点赞时间 |

### 设计说明

- article_id 对应 blog_article.id。
- user_id 对应 sys_user.id。
- 同一个用户对同一篇文章只能点赞一次。
- 点赞时新增记录，并增加 blog_article.like_count。
- 取消点赞时删除记录，并减少 blog_article.like_count。
- 可以通过 article_id 和 user_id 建立唯一约束，防止重复点赞。

---

## 6.2 文章收藏表：blog_article_favorite

### 表说明

用于记录用户收藏文章的行为。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 主键 ID |
| article_id | bigint | 是 | 文章 ID |
| user_id | bigint | 是 | 用户 ID |
| create_time | datetime | 是 | 收藏时间 |

### 设计说明

- article_id 对应 blog_article.id。
- user_id 对应 sys_user.id。
- 同一个用户不能重复收藏同一篇文章。
- 收藏时新增记录，并增加 blog_article.favorite_count。
- 取消收藏时删除记录，并减少 blog_article.favorite_count。
- 可以通过 article_id 和 user_id 建立唯一约束，防止重复收藏。

---

## 6.3 文章浏览记录表：blog_article_view

### 表说明

用于记录文章浏览行为。

MVP 阶段可以不做该表，只在用户打开文章详情页时直接增加 view_count。

如果后续需要统计用户浏览历史、限制短时间重复计数，可以增加该表。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 主键 ID |
| article_id | bigint | 是 | 文章 ID |
| user_id | bigint | 否 | 用户 ID，游客可为空 |
| ip_address | varchar(50) | 否 | 访问 IP |
| user_agent | varchar(500) | 否 | 浏览器信息 |
| create_time | datetime | 是 | 浏览时间 |

### 设计说明

- 登录用户可以记录 user_id。
- 游客访问可以记录 ip_address。
- 后续可以用于浏览历史、访问统计和防刷浏览量。

---

## 7. 文件与日志相关表

## 7.1 文件资源表：sys_file

### 表说明

用于存储用户头像、文章封面图、文章内图片等文件资源信息。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 文件 ID，主键 |
| original_name | varchar(255) | 是 | 原始文件名 |
| file_name | varchar(255) | 是 | 存储文件名 |
| file_url | varchar(500) | 是 | 文件访问地址 |
| file_type | varchar(50) | 否 | 文件类型 |
| file_size | bigint | 否 | 文件大小 |
| upload_user_id | bigint | 是 | 上传用户 ID |
| business_type | varchar(50) | 否 | 业务类型 |
| create_time | datetime | 是 | 上传时间 |
| is_deleted | tinyint | 是 | 是否逻辑删除 |

### business_type 建议

| business_type | 说明 |
| --- | --- |
| avatar | 用户头像 |
| article_cover | 文章封面 |
| article_image | 文章内容图片 |

### 设计说明

- 文件上传时需要限制文件类型和大小。
- 文件名建议重新生成，避免重复和安全问题。
- 不建议直接暴露服务器真实路径。
- MVP 阶段如果文件上传较简单，也可以先不建该表，只保存文件 URL。

---

## 7.2 操作日志表：sys_operation_log

### 表说明

用于记录用户或管理员的重要操作，方便后续审计和问题排查。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 日志 ID，主键 |
| user_id | bigint | 否 | 操作用户 ID |
| operation_type | varchar(50) | 是 | 操作类型 |
| operation_desc | varchar(255) | 否 | 操作描述 |
| request_method | varchar(20) | 否 | 请求方式 |
| request_url | varchar(255) | 否 | 请求地址 |
| ip_address | varchar(50) | 否 | 操作 IP |
| user_agent | varchar(500) | 否 | 浏览器信息 |
| result | tinyint | 是 | 操作结果 |
| error_message | varchar(1000) | 否 | 错误信息 |
| create_time | datetime | 是 | 操作时间 |

### 操作结果说明

| result 值 | 说明 |
| --- | --- |
| 0 | 失败 |
| 1 | 成功 |

### 设计说明

建议记录以下操作：

- 用户登录
- 用户注册
- 发布文章
- 删除文章
- 管理员下架文章
- 管理员禁用用户
- 管理员删除评论
- 权限修改

MVP 阶段可以先记录管理员操作日志，后续再扩展普通用户操作日志。

---

## 8. 通知相关表

## 8.1 通知表：sys_notice

### 表说明

用于存储系统通知、评论通知、点赞通知、收藏通知等。

该表属于后续版本功能，MVP 阶段可以暂不实现。

### 字段设计

| 字段名 | 类型建议 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | bigint | 是 | 通知 ID，主键 |
| receiver_id | bigint | 是 | 接收用户 ID |
| sender_id | bigint | 否 | 发送用户 ID |
| notice_type | varchar(50) | 是 | 通知类型 |
| title | varchar(100) | 是 | 通知标题 |
| content | varchar(500) | 否 | 通知内容 |
| related_id | bigint | 否 | 关联业务 ID |
| is_read | tinyint | 是 | 是否已读 |
| create_time | datetime | 是 | 创建时间 |

### notice_type 建议

| notice_type | 说明 |
| --- | --- |
| system | 系统通知 |
| comment | 评论通知 |
| like | 点赞通知 |
| favorite | 收藏通知 |
| audit | 审核通知 |

### 设计说明

- receiver_id 表示通知接收者。
- sender_id 表示触发通知的用户，系统通知可以为空。
- related_id 可关联文章 ID、评论 ID 等业务数据。

---

## 9. 表关系设计

## 9.1 用户与角色关系

一个用户可以拥有多个角色。

一个角色可以分配给多个用户。

关系如下：

| 主表 | 关联表 | 目标表 | 关系 |
| --- | --- | --- | --- |
| sys_user | sys_user_role | sys_role | 多对多 |

## 9.2 角色与权限关系

一个角色可以拥有多个权限。

一个权限可以分配给多个角色。

关系如下：

| 主表 | 关联表 | 目标表 | 关系 |
| --- | --- | --- | --- |
| sys_role | sys_role_permission | sys_permission | 多对多 |

## 9.3 用户与文章关系

一个用户可以发布多篇文章。

一篇文章只属于一个作者。

关系如下：

| 主表 | 从表 | 关系 |
| --- | --- | --- |
| sys_user | blog_article | 一对多 |

## 9.4 分类与文章关系

一个分类下可以有多篇文章。

一篇文章通常只属于一个分类。

关系如下：

| 主表 | 从表 | 关系 |
| --- | --- | --- |
| blog_category | blog_article | 一对多 |

## 9.5 文章与标签关系

一篇文章可以有多个标签。

一个标签可以关联多篇文章。

关系如下：

| 主表 | 关联表 | 目标表 | 关系 |
| --- | --- | --- | --- |
| blog_article | blog_article_tag | blog_tag | 多对多 |

## 9.6 文章与评论关系

一篇文章可以有多条评论。

一条评论只属于一篇文章。

关系如下：

| 主表 | 从表 | 关系 |
| --- | --- | --- |
| blog_article | blog_comment | 一对多 |

## 9.7 用户与点赞关系

一个用户可以点赞多篇文章。

一篇文章可以被多个用户点赞。

关系如下：

| 主表 | 关联表 | 目标表 | 关系 |
| --- | --- | --- | --- |
| sys_user | blog_article_like | blog_article | 多对多 |

## 9.8 用户与收藏关系

一个用户可以收藏多篇文章。

一篇文章可以被多个用户收藏。

关系如下：

| 主表 | 关联表 | 目标表 | 关系 |
| --- | --- | --- | --- |
| sys_user | blog_article_favorite | blog_article | 多对多 |

---

## 10. 索引设计建议

## 10.1 用户表索引

| 表名 | 字段 | 索引目的 |
| --- | --- | --- |
| sys_user | username | 登录查询、唯一校验 |
| sys_user | email | 邮箱登录、唯一校验 |
| sys_user | phone | 手机号登录、唯一校验 |
| sys_user | status | 后台用户筛选 |

## 10.2 文章表索引

| 表名 | 字段 | 索引目的 |
| --- | --- | --- |
| blog_article | author_id | 查询某个用户的文章 |
| blog_article | category_id | 按分类查询文章 |
| blog_article | status | 查询已发布文章 |
| blog_article | publish_time | 按发布时间排序 |
| blog_article | view_count | 热门文章排序 |
| blog_article | like_count | 高赞文章排序 |
| blog_article | title | 标题搜索 |

## 10.3 评论表索引

| 表名 | 字段 | 索引目的 |
| --- | --- | --- |
| blog_comment | article_id | 查询文章评论 |
| blog_comment | user_id | 查询用户评论 |
| blog_comment | parent_id | 查询评论回复 |
| blog_comment | status | 后台评论筛选 |

## 10.4 点赞收藏表索引

| 表名 | 字段 | 索引目的 |
| --- | --- | --- |
| blog_article_like | article_id | 查询文章点赞列表 |
| blog_article_like | user_id | 查询用户点赞记录 |
| blog_article_like | article_id + user_id | 防止重复点赞 |
| blog_article_favorite | article_id | 查询文章收藏列表 |
| blog_article_favorite | user_id | 查询用户收藏文章 |
| blog_article_favorite | article_id + user_id | 防止重复收藏 |

---

## 11. 数据一致性设计

## 11.1 点赞数量一致性

文章点赞数据涉及两处：

- blog_article_like：真实点赞记录
- blog_article.like_count：冗余统计数量

处理规则：

- 点赞时新增 blog_article_like 记录，同时 like_count 加 1。
- 取消点赞时删除 blog_article_like 记录，同时 like_count 减 1。
- 需要防止重复点赞。
- 如果出现数据不一致，可以定时根据点赞记录表重新统计修复。

## 11.2 收藏数量一致性

文章收藏数据涉及两处：

- blog_article_favorite：真实收藏记录
- blog_article.favorite_count：冗余统计数量

处理规则：

- 收藏时新增 blog_article_favorite 记录，同时 favorite_count 加 1。
- 取消收藏时删除 blog_article_favorite 记录，同时 favorite_count 减 1。
- 需要防止重复收藏。
- 如果出现数据不一致，可以定时根据收藏记录表重新统计修复。

## 11.3 评论数量一致性

文章评论数据涉及两处：

- blog_comment：真实评论记录
- blog_article.comment_count：冗余统计数量

处理规则：

- 新增评论时 comment_count 加 1。
- 删除评论时 comment_count 减 1。
- 只统计正常状态的评论。
- 隐藏或审核不通过的评论不计入有效评论数。

## 11.4 浏览量一致性

MVP 阶段可以每次访问文章详情时直接增加 view_count。

后续优化方案：

- 使用 Redis 暂存浏览量。
- 定时任务批量同步到数据库。
- 对同一用户或同一 IP 的短时间重复访问进行限制。
- 需要防止恶意刷浏览量。

---

## 12. 逻辑删除设计

建议以下表使用逻辑删除：

- sys_user
- sys_role
- sys_permission
- blog_article
- blog_category
- blog_tag
- blog_comment
- sys_file

逻辑删除字段：

| 字段名 | 说明 |
| --- | --- |
| is_deleted | 是否删除，0 表示未删除，1 表示已删除 |
| delete_time | 删除时间，可选 |

不建议逻辑删除的表：

- sys_user_role
- sys_role_permission
- blog_article_tag
- blog_article_like
- blog_article_favorite

这些关联表或行为记录表可以根据业务选择物理删除。

---

## 13. MVP 阶段必需数据表

MVP 阶段建议优先完成以下表：

| 表名 | 说明 |
| --- | --- |
| sys_user | 用户表 |
| sys_role | 角色表 |
| sys_user_role | 用户角色关联表 |
| sys_permission | 权限表 |
| sys_role_permission | 角色权限关联表 |
| blog_article | 文章表 |
| blog_category | 分类表 |
| blog_tag | 标签表 |
| blog_article_tag | 文章标签关联表 |
| blog_comment | 评论表 |
| blog_article_like | 文章点赞表 |
| blog_article_favorite | 文章收藏表 |

可延后实现的表：

| 表名 | 说明 |
| --- | --- |
| blog_article_view | 浏览记录表 |
| sys_file | 文件资源表 |
| sys_operation_log | 操作日志表 |
| sys_notice | 通知表 |

---

## 14. 后续扩展建议

后续如果要增加更多类似 CSDN 的功能，可以继续扩展以下表：

| 功能 | 可新增表 |
| --- | --- |
| 用户关注 | blog_user_follow |
| 私信 | sys_message |
| 文章审核 | blog_article_audit |
| 评论举报 | blog_comment_report |
| 文章举报 | blog_article_report |
| 专栏 | blog_column |
| 专栏文章关联 | blog_column_article |
| 积分系统 | sys_user_points |
| 积分流水 | sys_points_record |
| 消息通知 | sys_notice |
| 搜索历史 | blog_search_history |

---

## 15. 总结

本数据库设计围绕多用户技术博客系统的核心业务展开。

MVP 阶段重点完成：

- 用户系统
- 角色权限系统
- 文章系统
- 分类标签系统
- 评论系统
- 点赞收藏系统
- 后台管理基础数据支持

设计时需要特别注意：

- 密码加密存储
- 后端权限校验
- 用户数据隔离
- 文章状态管理
- 逻辑删除
- 点赞、收藏、评论数量一致性
- 常用查询字段建立索引
- 为后续审核、通知、搜索、专栏等功能预留扩展空间
"""