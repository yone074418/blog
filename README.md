# 多用户技术博客系统

这是一个面向技术内容创作与社区互动的多用户博客系统。项目第一阶段优先完成后端基础能力，为用户注册登录、文章发布、草稿、评论、点赞收藏、后台管理和权限控制打基础。

## 项目定位

本项目整体形态参考基础博客社区功能，MVP 阶段不追求完整复刻大型社区平台，而是先完成一个清晰、稳定、可运行、方便后续扩展的技术博客后端。

## 技术栈

后端当前已初始化：

- Java 17
- Spring Boot
- Maven
- Spring Web
- Spring Validation
- Spring Security
- JWT 相关依赖
- MyBatis Plus
- MySQL Driver
- SpringDoc OpenAPI

前端将在后端核心功能稳定后再接入，候选技术为 Vue 3、Vite、TypeScript、Element Plus、Pinia、Vue Router 和 Axios。

## 目录结构

```text
.
├─ backend                  # Spring Boot 后端项目
│  ├─ src/main/java/com/example/blog
│  │  ├─ BlogApplication.java
│  │  ├─ common             # 通用能力
│  │  │  ├─ result          # 统一响应结构
│  │  │  ├─ constant        # 常量
│  │  │  ├─ enums           # 枚举
│  │  │  └─ utils           # 工具类
│  │  ├─ config             # 配置类
│  │  ├─ controller         # 接口控制器
│  │  ├─ service            # 业务接口
│  │  │  └─ impl            # 业务实现
│  │  ├─ mapper             # MyBatis Plus Mapper
│  │  ├─ entity             # 数据库实体
│  │  ├─ dto                # 请求对象
│  │  ├─ vo                 # 响应对象
│  │  ├─ security           # 认证与权限
│  │  ├─ exception          # 异常处理
│  │  └─ aspect             # 切面
│  └─ src/main/resources
│     ├─ application.yml
│     ├─ db/init.sql
│     ├─ mapper
│     └─ static
├─ PRD.md                   # 产品需求文档
├─ TECH_DESIGN.md           # 技术设计文档
├─ DATABASE.md              # 数据库设计文档
├─ API_SPEC.md              # 接口说明文档
├─ VIBE_CODING_ROADMAP.md   # 开发路线文档
└─ NOTES.md                 # 项目备注
```

## 当前已完成

- 后端 Maven 项目与 `com.example.blog` 标准包结构。
- 统一响应结构 `Result<T>`、分页响应 `PageResult<T>` 和统一错误码。
- `BusinessException` 与 `GlobalExceptionHandler` 全局异常处理。
- Spring Security + JWT 登录认证。
- 用户注册、登录、当前用户信息和个人资料维护。
- 文章草稿、预览、发布、编辑、删除、我的文章、公开文章列表和公开文章详情。
- 分类、标签管理与公开查询。
- 评论发布、删除、公开评论列表和后台评论管理。
- 文章点赞、取消点赞、收藏、取消收藏和我的收藏列表。
- 后台首页统计、用户管理、文章管理、评论管理、分类标签分页筛选和角色权限管理。
- SpringDoc OpenAPI 文档。
- Web 层与基础单元测试。

## 核心接口

接口统一返回：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

需要登录的接口请在请求头中携带：

```http
Authorization: Bearer <token>
```

### 认证

```http
POST /api/auth/register
POST /api/auth/login
GET  /api/users/me
PUT  /api/users/me
PUT  /api/users/me/password
```

### 文章

```http
POST   /api/articles/drafts
POST   /api/articles/preview
POST   /api/articles/{id}/publish
PUT    /api/articles/{id}
DELETE /api/articles/{id}
GET    /api/users/me/articles
GET    /api/articles
GET    /api/articles/{id}
```

公开文章列表和详情只返回 `status = 1` 且 `is_deleted = 0` 的文章。

### 评论

```http
GET    /api/articles/{articleId}/comments
POST   /api/articles/{articleId}/comments
DELETE /api/comments/{id}
```

### 点赞与收藏

```http
POST   /api/articles/{articleId}/like
DELETE /api/articles/{articleId}/like
POST   /api/articles/{articleId}/favorite
DELETE /api/articles/{articleId}/favorite
GET    /api/users/me/favorites?pageNum=1&pageSize=10
```

点赞和收藏接口需要登录，且只能操作已发布、未删除的文章。

幂等规则：

- 重复点赞不会新增重复记录，也不会重复增加 `like_count`。
- 未点赞时取消点赞直接返回成功，`like_count` 不会小于 0。
- 重复收藏不会新增重复记录，也不会重复增加 `favorite_count`。
- 未收藏时取消收藏直接返回成功，`favorite_count` 不会小于 0。

计数维护：

- 首次点赞或恢复点赞后，`blog_article.like_count + 1`。
- 取消有效点赞后，`blog_article.like_count - 1`，最低为 0。
- 首次收藏或恢复收藏后，`blog_article.favorite_count + 1`。
- 取消有效收藏后，`blog_article.favorite_count - 1`，最低为 0。

如果调用点赞或收藏时返回：

```json
{
  "code": 50001,
  "message": "文章不存在或未发布",
  "data": null
}
```

请确认文章满足：

```sql
SELECT id, title, status, is_deleted
FROM blog_article
WHERE id = ?;
```

其中 `status = 1` 且 `is_deleted = 0`。

### 后台管理

后台接口统一以 `/api/admin` 开头，需要在请求头中携带管理员或超级管理员 JWT：

```http
Authorization: Bearer <token>
```

后台首页统计：

```http
GET /api/admin/dashboard
```

用户管理：

```http
GET /api/admin/users?pageNum=1&pageSize=10&username=coder&nickname=代码&status=1
GET /api/admin/users/{id}
PUT /api/admin/users/{id}/status
PUT /api/admin/users/{id}/roles
```

`PUT /api/admin/users/{id}/status` 请求体示例：

```json
{
  "status": 1
}
```

`PUT /api/admin/users/{id}/roles` 请求体示例：

```json
{
  "roleIds": [1001, 1002]
}
```

文章管理：

```http
GET    /api/admin/articles?pageNum=1&pageSize=10&title=Spring&authorId=1&categoryId=5001&status=1
PUT    /api/admin/articles/{id}/offline
PUT    /api/admin/articles/{id}/restore
DELETE /api/admin/articles/{id}
```

评论管理：

```http
GET    /api/admin/comments?pageNum=1&pageSize=10&articleId=7001&userId=1&status=1
DELETE /api/admin/comments/{id}
```

分类和标签管理：

```http
GET    /api/admin/categories?pageNum=1&pageSize=10&keyword=Java&status=1
POST   /api/admin/categories
PUT    /api/admin/categories/{id}
DELETE /api/admin/categories/{id}

GET    /api/admin/tags?pageNum=1&pageSize=10&keyword=JWT&status=1
POST   /api/admin/tags
PUT    /api/admin/tags/{id}
DELETE /api/admin/tags/{id}
```

角色权限：

```http
GET /api/admin/roles
GET /api/admin/permissions
PUT /api/admin/roles/{id}/permissions
```

权限边界：

- `ADMIN` 和 `SUPER_ADMIN` 可以访问 `/api/admin/**` 下的后台查询和内容管理接口。
- 修改用户角色、修改角色权限等高危操作仅允许 `SUPER_ADMIN` 调用。
- 普通管理员不能修改超级管理员状态，避免低权限管理员禁用或影响最高权限账号。
- 后台列表和详情响应不会返回 `password`、`isDeleted`、`deleteTime` 等内部字段。

## 启动后端

进入后端目录：

```powershell
cd backend
```

启动项目：

```powershell
mvn spring-boot:run
```

默认服务地址：

```text
http://localhost:8080
```

## 健康检查

请求：

```http
GET http://localhost:8080/api/health
```

响应：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": "ok"
}
```

## API 文档

项目接入了 SpringDoc OpenAPI，启动后可访问：

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON 地址：

```text
http://localhost:8080/v3/api-docs
```

前后端联调说明、测试账号和 Postman 集合位置见：

```text
docs/api/FRONTEND_INTEGRATION.md
```

## 数据库配置

当前数据库配置使用环境变量占位，便于本地和部署环境切换：

```yaml
BLOG_DB_URL
BLOG_DB_USERNAME
BLOG_DB_PASSWORD
```

默认占位值在 `backend/src/main/resources/application.yml` 中，后续正式联调 MySQL 时建议通过环境变量覆盖。

## 数据库初始化

初始化 SQL 位于：

```text
backend/src/main/resources/db/init.sql
```

该脚本会在 MySQL 中创建 `blog` 数据库，并初始化 MVP 阶段需要的用户、角色、权限、文章、分类、标签、评论、点赞和收藏相关表。

在本地 MySQL 8.x 中执行：

```powershell
mysql -u root -p < backend/src/main/resources/db/init.sql
```

如果已经进入 MySQL 命令行，也可以执行：

```sql
SOURCE backend/src/main/resources/db/init.sql;
```

检查数据库和表是否创建成功：

```sql
SHOW DATABASES LIKE 'blog';
USE blog;
SHOW TABLES;
SELECT role_key, role_name FROM sys_role;
SELECT category_name FROM blog_category;
SELECT tag_name FROM blog_tag;
```

默认数据库连接指向 `blog`，并保留环境变量覆盖能力：

```yaml
BLOG_DB_URL
BLOG_DB_USERNAME
BLOG_DB_PASSWORD
```

## 测试

在 `backend` 目录执行：

```powershell
mvn test
```

当前测试覆盖：

- 统一响应结构和分页响应。
- 全局异常处理。
- 健康检查接口。
- 用户注册、登录和 JWT 认证。
- 文章草稿、预览、发布、列表、详情、编辑和删除。
- 分类、标签接口。
- 评论接口。
- 点赞、取消点赞、收藏、取消收藏和我的收藏列表。
- 后台首页统计、用户管理、文章管理、评论管理、分类标签分页筛选和角色权限相关接口。

## 下一步开发建议

建议下一步进入前后端联调准备，或继续扩展操作日志、审核、搜索和消息通知等后续能力。
