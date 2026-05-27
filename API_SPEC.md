# 多用户技术博客系统接口说明文档

## 1. 文档说明

本文档根据 `AGENTS.md`、`PRD.md`、`TECH_DESIGN.md`、`DATABASE.md` 整理，用于指导后端接口开发和后续前后端联调。

第一阶段建议采用前后端分离 RESTful API，后端使用 Java 17 + Spring Boot + Spring Security + JWT + MyBatis Plus + MySQL。

## 2. 通用约定

### 2.1 基础路径

```text
后端服务地址: http://localhost:8080
接口基础路径: /api
后台接口路径: /api/admin
```

### 2.2 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 2.3 常用状态码

| code | 说明 |
| --- | --- |
| 200 | 操作成功 |
| 400 | 参数错误 |
| 401 | 未登录或 Token 无效 |
| 403 | 权限不足 |
| 404 | 数据不存在 |
| 409 | 数据冲突，例如用户名重复 |
| 500 | 服务器异常 |
| 40001 | 参数校验失败 |
| 50001 | 业务处理失败 |

### 2.4 分页请求参数

列表接口统一使用以下分页参数：

| 参数 | 类型 | 必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| pageNum | int | 否 | 1 | 当前页码 |
| pageSize | int | 否 | 10 | 每页数量 |

### 2.5 分页响应格式

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [],
    "total": 0,
    "pageNum": 1,
    "pageSize": 10,
    "pages": 0
  }
}
```

### 2.6 认证方式

登录成功后返回 JWT Token。需要登录的接口统一在请求头中携带：

```http
Authorization: Bearer <token>
```

### 2.7 角色约定

| role_key | 说明 |
| --- | --- |
| visitor | 游客，未登录状态 |
| user | 普通用户 |
| admin | 管理员 |
| super_admin | 超级管理员 |

### 2.8 业务状态约定

用户状态：

| status | 说明 |
| --- | --- |
| 0 | 禁用 |
| 1 | 正常 |

文章状态：

| status | 说明 |
| --- | --- |
| 0 | 草稿 |
| 1 | 已发布 |
| 2 | 已下架 |
| 3 | 待审核，MVP 可预留 |
| 4 | 审核不通过，MVP 可预留 |

分类、标签状态：

| status | 说明 |
| --- | --- |
| 0 | 禁用 |
| 1 | 启用 |

评论状态：

| status | 说明 |
| --- | --- |
| 0 | 隐藏 |
| 1 | 正常 |
| 2 | 待审核，MVP 可预留 |
| 3 | 审核不通过，MVP 可预留 |

## 3. 用户与认证接口

### 3.1 用户注册

```http
POST /api/auth/register
```

权限：游客

请求体：

```json
{
  "username": "zhangsan",
  "password": "123456",
  "nickname": "张三",
  "email": "zhangsan@example.com"
}
```

响应数据：

```json
{
  "id": 1,
  "username": "zhangsan",
  "nickname": "张三"
}
```

规则：

- 用户名不能重复。
- 密码必须使用 BCrypt 加密存储。
- 注册成功后默认绑定 `user` 角色。
- 注册成功后用户状态为正常。

### 3.2 用户登录

```http
POST /api/auth/login
```

权限：游客

请求体：

```json
{
  "username": "zhangsan",
  "password": "123456"
}
```

说明：当前已实现版本使用 `username` 登录。

响应数据：

```json
{
  "token": "jwt-token",
  "user": {
    "id": 1,
    "username": "zhangsan",
    "nickname": "张三",
    "avatar": "",
    "roles": ["user"]
  }
}
```

### 3.3 退出登录

```http
POST /api/auth/logout
```

权限：登录用户

说明：MVP 阶段可以由前端清除 Token；如果后端实现 Token 黑名单，则该接口负责让当前 Token 失效。

### 3.4 获取当前用户信息

```http
GET /api/users/me
```

权限：登录用户

响应数据：

```json
{
  "id": 1,
  "username": "zhangsan",
  "nickname": "张三",
  "email": "zhangsan@example.com",
  "avatar": "",
  "roles": ["user"],
  "createTime": "2026-05-23 12:00:00"
}
```

### 3.5 修改当前用户信息

```http
PUT /api/users/me
```

权限：登录用户

请求体：

```json
{
  "nickname": "新的昵称",
  "email": "new@example.com",
  "avatar": "https://example.com/avatar.png",
  "bio": "个人简介"
}
```

规则：

- 不允许修改用户 ID、角色、状态、创建时间。
- 当前已实现版本可修改昵称、邮箱、头像和个人简介。

### 3.6 修改密码

```http
PUT /api/users/me/password
```

权限：登录用户

请求体：

```json
{
  "oldPassword": "123456",
  "newPassword": "abcdef",
  "confirmPassword": "abcdef"
}
```

规则：

- 旧密码必须正确。
- 新密码和确认密码必须一致。
- 新密码使用 BCrypt 加密后保存。

## 4. 文章接口

### 4.1 前台文章列表

```http
GET /api/articles
```

权限：游客

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | int | 否 | 当前页 |
| pageSize | int | 否 | 每页数量 |
| keyword | string | 否 | 搜索关键词，匹配标题、摘要、正文、作者昵称 |
| categoryId | long | 否 | 分类 ID |
| tagId | long | 否 | 标签 ID |

响应数据为 `PageResult<CommentVO>`，数据项：

```json
{
  "id": 1,
  "title": "Spring Boot 入门",
  "summary": "文章摘要",
  "coverImage": "",
  "authorId": 1,
  "authorNickname": "张三",
  "category": {
    "id": 1,
    "categoryName": "Java"
  },
  "tags": [
    {
      "id": 1,
      "tagName": "Spring Boot"
    }
  ],
  "viewCount": 10,
  "likeCount": 2,
  "favoriteCount": 1,
  "commentCount": 3,
  "publishTime": "2026-05-23 12:00:00"
}
```

规则：

- 只返回 `status = 1` 且未逻辑删除的文章。
- 必须分页。

### 4.2 文章详情

```http
GET /api/articles/{id}
```

权限：游客

响应数据：

```json
{
  "id": 1,
  "title": "Spring Boot 入门",
  "summary": "文章摘要",
  "content": "# 正文 Markdown",
  "coverImage": "",
  "authorId": 1,
  "authorNickname": "张三",
  "category": {
    "id": 1,
    "categoryName": "Java"
  },
  "tags": [],
  "viewCount": 11,
  "likeCount": 2,
  "favoriteCount": 1,
  "commentCount": 3,
  "liked": false,
  "favorited": false,
  "publishTime": "2026-05-23 12:00:00",
  "updateTime": "2026-05-23 12:10:00"
}
```

规则：

- 游客只能查看已发布文章。
- 登录用户查看详情时，可以返回当前用户是否已点赞、是否已收藏。
- MVP 阶段可以每次访问文章详情时直接让 `view_count + 1`。

### 4.3 创建或保存草稿

```http
POST /api/articles/drafts
```

权限：普通用户

请求体：

```json
{
  "title": "草稿标题",
  "summary": "草稿摘要",
  "content": "# 草稿内容",
  "coverImage": "",
  "categoryId": 1,
  "tagIds": [1, 2]
}
```

响应数据：

```json
{
  "id": 1,
  "status": 0
}
```

规则：

- 草稿状态为 `0`。
- 草稿只有作者本人可以查看和编辑。

### 4.4 更新文章或草稿

```http
PUT /api/articles/{id}
```

权限：文章作者或管理员

请求体：

```json
{
  "title": "新的标题",
  "summary": "新的摘要",
  "content": "# 新内容",
  "coverImage": "",
  "categoryId": 1,
  "tagIds": [1, 2]
}
```

规则：

- 普通用户只能更新自己的文章。
- 管理员可根据权限更新或管理所有文章。
- 每次更新需要刷新 `update_time`。

### 4.5 预览文章

```http
POST /api/articles/preview
```

权限：登录用户

请求体：

```json
{
  "title": "预览标题",
  "summary": "预览摘要",
  "content": "# Markdown 内容",
  "coverImage": "",
  "categoryId": 1,
  "tagIds": [1, 2]
}
```

说明：

- 预览接口不保存数据。
- 可用于前端将分类、标签、作者信息组合成预览对象。

### 4.6 发布文章

```http
POST /api/articles/{id}/publish
```

权限：文章作者

规则：

- 标题不能为空。
- 正文不能为空。
- 分类不能为空。
- 发布后文章状态改为 `1`。
- 发布时记录 `publish_time`。

### 4.7 删除文章

```http
DELETE /api/articles/{id}
```

权限：文章作者或管理员

规则：

- 建议逻辑删除：`is_deleted = 1`，记录 `delete_time`。
- 普通用户只能删除自己的文章。

### 4.8 我的文章列表

```http
GET /api/users/me/articles
```

权限：登录用户

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | int | 否 | 当前页 |
| pageSize | int | 否 | 每页数量 |
| keyword | string | 否 | 标题或摘要关键字 |
| categoryId | long | 否 | 分类 ID |
| tagId | long | 否 | 标签 ID |

说明：用于个人中心的我的文章、我的草稿。

## 5. 分类接口

### 5.1 前台分类列表

```http
GET /api/categories
```

权限：游客

规则：只返回启用且未删除的分类。

### 5.2 分类详情

```http
GET /api/categories/{id}
```

权限：游客

## 6. 标签接口

### 6.1 前台标签列表

```http
GET /api/tags
```

权限：游客

规则：只返回启用且未删除的标签。

### 6.2 标签详情

```http
GET /api/tags/{id}
```

权限：游客

## 7. 评论接口

### 7.1 文章评论列表

```http
GET /api/articles/{articleId}/comments
```

权限：游客

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | int | 否 | 当前页 |
| pageSize | int | 否 | 每页数量 |

响应数据项：

```json
{
  "id": 1,
  "articleId": 1,
  "userId": 1,
  "userNickname": "张三",
  "userAvatar": "",
  "parentId": 0,
  "rootId": 0,
  "content": "评论内容",
  "createTime": "2026-05-23 12:00:00"
}
```

规则：

- 只返回正常状态、未删除的评论。
- MVP 阶段先实现一级评论即可。

### 7.2 发表评论

```http
POST /api/articles/{articleId}/comments
```

权限：登录用户

请求体：

```json
{
  "content": "评论内容"
}
```

规则：

- 评论内容不能为空。
- 评论内容长度建议限制为 1000 字以内。
- 新增评论后同步增加文章 `comment_count`。

### 7.3 删除评论

```http
DELETE /api/comments/{id}
```

权限：评论作者、文章作者或管理员

规则：

- 建议逻辑删除。
- 删除后同步减少文章 `comment_count`。

## 8. 点赞接口

### 8.1 点赞文章

```http
POST /api/articles/{articleId}/like
```

权限：登录用户

规则：

- 同一用户对同一文章只能点赞一次。
- 点赞成功后新增 `blog_article_like` 记录，并让文章 `like_count + 1`。

### 8.2 取消点赞

```http
DELETE /api/articles/{articleId}/like
```

权限：登录用户

规则：

- 取消点赞后删除点赞记录，并让文章 `like_count - 1`。
- 如果用户未点赞，可以返回操作成功或业务提示，建议保持幂等。

## 9. 收藏接口

### 9.1 收藏文章

```http
POST /api/articles/{articleId}/favorite
```

权限：登录用户

规则：

- 同一用户不能重复收藏同一篇文章。
- 收藏成功后新增 `blog_article_favorite` 记录，并让文章 `favorite_count + 1`。

### 9.2 取消收藏

```http
DELETE /api/articles/{articleId}/favorite
```

权限：登录用户

规则：

- 取消收藏后删除收藏记录，并让文章 `favorite_count - 1`。
- 建议保持幂等。

### 9.3 我的收藏列表

```http
GET /api/users/me/favorites
```

权限：登录用户

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | int | 否 | 当前页 |
| pageSize | int | 否 | 每页数量 |

## 10. 后台管理接口

后台接口统一要求 `admin` 或 `super_admin` 权限。角色和权限列表允许管理员查看，修改用户角色和修改角色权限仅允许 `super_admin`。

### 10.1 后台首页统计

```http
GET /api/admin/dashboard
```

权限：管理员

响应数据：

```json
{
  "userTotal": 100,
  "articleTotal": 200,
  "commentTotal": 300,
  "todayNewUsers": 5,
  "todayNewArticles": 8,
  "hotArticles": []
}
```

### 10.2 后台用户列表

```http
GET /api/admin/users
```

权限：管理员

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| username | string | 否 | 用户名，支持模糊查询 |
| nickname | string | 否 | 昵称，支持模糊查询 |
| status | int | 否 | 用户状态 |
| pageNum | int | 否 | 当前页 |
| pageSize | int | 否 | 每页数量 |

### 10.3 后台用户详情

```http
GET /api/admin/users/{id}
```

权限：管理员

### 10.4 启用或禁用用户

```http
PUT /api/admin/users/{id}/status
```

权限：管理员

请求体：

```json
{
  "status": 0
}
```

规则：

- 普通管理员不能禁用或修改超级管理员账号。

### 10.5 修改用户角色

```http
PUT /api/admin/users/{id}/roles
```

权限：超级管理员

请求体：

```json
{
  "roleIds": [2, 3]
}
```

### 10.6 后台文章列表

```http
GET /api/admin/articles
```

权限：管理员

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| keyword | string | 否 | 文章标题或作者 |
| authorId | long | 否 | 作者 ID |
| status | int | 否 | 文章状态 |
| pageNum | int | 否 | 当前页 |
| pageSize | int | 否 | 每页数量 |

### 10.7 下架文章

```http
PUT /api/admin/articles/{id}/offline
```

权限：管理员

规则：文章状态改为 `2`。

### 10.8 恢复文章

```http
PUT /api/admin/articles/{id}/restore
```

权限：管理员

规则：文章状态改为 `1`。

### 10.9 删除文章

```http
DELETE /api/admin/articles/{id}
```

权限：管理员

规则：逻辑删除文章。

### 10.10 后台评论列表

```http
GET /api/admin/comments
```

权限：管理员

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| keyword | string | 否 | 评论内容 |
| articleId | long | 否 | 文章 ID |
| status | int | 否 | 评论状态 |
| pageNum | int | 否 | 当前页 |
| pageSize | int | 否 | 每页数量 |

### 10.11 删除或隐藏评论

```http
DELETE /api/admin/comments/{id}
```

权限：管理员

规则：逻辑删除评论，并同步文章评论数。

### 10.12 后台分类列表

```http
GET /api/admin/categories
```

权限：管理员

### 10.13 新增分类

```http
POST /api/admin/categories
```

权限：管理员

请求体：

```json
{
  "categoryName": "Java",
  "description": "Java 技术文章",
  "sortOrder": 1,
  "status": 1
}
```

### 10.14 修改分类

```http
PUT /api/admin/categories/{id}
```

权限：管理员

### 10.15 删除分类

```http
DELETE /api/admin/categories/{id}
```

权限：管理员

规则：建议逻辑删除；已有文章使用的分类不建议物理删除。

### 10.16 后台标签列表

```http
GET /api/admin/tags
```

权限：管理员

### 10.17 新增标签

```http
POST /api/admin/tags
```

权限：管理员

请求体：

```json
{
  "tagName": "Spring Boot",
  "status": 1
}
```

### 10.18 修改标签

```http
PUT /api/admin/tags/{id}
```

权限：管理员

### 10.19 删除标签

```http
DELETE /api/admin/tags/{id}
```

权限：管理员

### 10.20 角色列表

```http
GET /api/admin/roles
```

权限：管理员或超级管理员

### 10.21 权限列表

```http
GET /api/admin/permissions
```

权限：管理员或超级管理员

### 10.22 修改角色权限

```http
PUT /api/admin/roles/{id}/permissions
```

权限：超级管理员

请求体：

```json
{
  "permissionIds": [1, 2, 3]
}
```

## 11. MVP 接口优先级

### 11.1 第一批必须先做

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/users/me`
- `PUT /api/users/me`
- `PUT /api/users/me/password`
- `GET /api/categories`
- `GET /api/tags`

### 11.2 第二批文章闭环

- `POST /api/articles/drafts`
- `PUT /api/articles/{id}`
- `POST /api/articles/{id}/publish`
- `GET /api/articles`
- `GET /api/articles/{id}`
- `DELETE /api/articles/{id}`
- `GET /api/users/me/articles`

### 11.3 第三批互动闭环

- `GET /api/articles/{articleId}/comments`
- `POST /api/articles/{articleId}/comments`
- `DELETE /api/comments/{id}`
- `POST /api/articles/{articleId}/like`
- `DELETE /api/articles/{articleId}/like`
- `POST /api/articles/{articleId}/favorite`
- `DELETE /api/articles/{articleId}/favorite`
- `GET /api/users/me/favorites`

### 11.4 第四批后台管理

- 后台用户管理接口
- 后台文章管理接口
- 后台评论管理接口
- 后台分类管理接口
- 后台标签管理接口
- 角色权限接口

## 12. 权限校验重点

| 场景 | 权限规则 |
| --- | --- |
| 查看文章列表 | 游客可访问，只能查看已发布文章 |
| 查看文章详情 | 游客可访问，只能查看已发布文章 |
| 保存草稿 | 必须登录 |
| 查看草稿 | 只能作者本人查看 |
| 编辑文章 | 作者本人或管理员 |
| 删除文章 | 作者本人或管理员 |
| 发表评论 | 必须登录 |
| 删除评论 | 评论作者、文章作者或管理员 |
| 点赞收藏 | 必须登录 |
| 后台接口 | 管理员或超级管理员 |
| 角色权限管理 | 超级管理员 |

## 13. 数据一致性重点

- 发布文章时维护 `status` 和 `publish_time`。
- 文章详情访问时维护 `view_count`。
- 新增评论时维护 `comment_count + 1`。
- 删除评论时维护 `comment_count - 1`。
- 点赞时维护点赞记录和 `like_count + 1`。
- 取消点赞时维护点赞记录和 `like_count - 1`。
- 收藏时维护收藏记录和 `favorite_count + 1`。
- 取消收藏时维护收藏记录和 `favorite_count - 1`。
- 点赞、收藏建议在数据库层添加唯一约束：`article_id + user_id`。

## 14. 第 11 步接口核对结果

本节按当前已实现代码核对 MVP 接口，接口路径以代码为准。

| 模块 | 核对结果 | 说明 |
| --- | --- | --- |
| 认证接口 | 已实现 | 注册、登录、退出登录均返回 `Result`。 |
| 当前用户接口 | 已实现 | 获取当前用户、修改资料、修改密码均需要登录。 |
| 文章接口 | 已实现 | 草稿、预览、发布、编辑、删除、我的文章、公开列表、公开详情均已实现。 |
| 评论接口 | 已实现 | 公开评论列表已按 `Result<PageResult<CommentVO>>` 返回，发表和删除评论已实现。 |
| 点赞收藏接口 | 已实现 | 点赞、取消点赞、收藏、取消收藏、我的收藏列表均已实现。 |
| 分类接口 | 已实现 | 前台分类列表和详情、后台分类管理均已实现。 |
| 标签接口 | 已实现 | 前台标签列表和详情、后台标签管理均已实现。 |
| 后台管理接口 | 已实现 | Dashboard、用户、文章、评论、分类、标签管理接口均已实现。 |
| 角色权限接口 | 已实现 | 角色列表、权限列表允许管理员查看；修改用户角色和角色权限仅超级管理员可操作。 |

文档已按当前代码校准：登录字段使用 `username`，分页响应字段使用 `records`，用户资料接口不包含手机号修改，公开评论列表为分页接口。
