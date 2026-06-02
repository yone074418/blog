# 多用户技术博客系统 Vibe Coding 路线图

## 1. 使用方式

这份路线图用于你按阶段推进项目。每一步都尽量产出一个能运行、能验证的小闭环，不建议一上来把所有模块同时铺开。

你的当前开发思路是正确的：**先完成后端基本功能，再完善前端页面**。因此本路线图把第一阶段重点放在后端，包括数据库、认证、权限、文章、评论、点赞收藏和后台管理接口。前端放在后端接口稳定之后再开始做，这样联调时不会一边改页面一边猜接口。

推荐节奏：

1. 每次只做一个阶段。
2. 每个阶段完成后先跑通接口，再继续下一阶段。
3. 每完成一个小闭环就提交一次 Git。
4. 先后端，后前端，最后联调。

## 2. 总体开发顺序

```text
第 1 步：搭建后端项目骨架
第 2 步：设计并初始化数据库
第 3 步：统一返回、异常处理、参数校验
第 4 步：用户注册登录和 JWT 认证
第 5 步：角色权限基础能力
第 6 步：分类和标签接口
第 7 步：文章草稿、发布、列表、详情
第 8 步：评论接口
第 9 步：点赞和收藏接口
第 10 步：后台管理接口
第 11 步：接口文档和联调整理
第 12 步：前端页面开发
第 13 步：前后端联调与优化
```

其中第 1 步到第 11 步都属于后端阶段。完成后，你应该拥有一套可以通过 Postman、Apifox 或 Swagger 独立验证的后端 API。第 12 步再开始前端页面开发。

## 2.1 后端优先的开发边界

后端第一阶段要做到：

- 数据库表结构完整。
- 用户注册、登录、JWT 认证可用。
- 普通用户、管理员、超级管理员权限边界清楚。
- 分类、标签基础数据可维护。
- 文章能保存草稿、编辑、发布、删除、列表展示、详情查看。
- 评论、点赞、收藏核心互动可用。
- 后台能管理用户、文章、评论、分类、标签。
- 所有核心接口能独立测试，不依赖前端页面。

后端第一阶段暂时不要做：

- 精致前端页面。
- 复杂文件上传。
- Redis 缓存优化。
- Elasticsearch 全文搜索。
- 消息通知。
- 评论多级回复。
- 文章审核流。
- 推荐算法。

这个边界能让你保持节奏，不会在 MVP 早期被扩展功能拖散。

## 3. 第 1 步：搭建后端项目骨架(完成)

### 目标

先把 Spring Boot 后端项目跑起来，形成稳定的目录结构。

### 要实现的内容

- 创建 `backend/` Maven 项目。
- 使用 Java 17。
- 引入 Spring Boot Web、Validation、MyBatis Plus、MySQL Driver、Spring Security、JWT、SpringDoc OpenAPI。
- 创建基础包结构：

```text
backend/src/main/java/com/example/blog
├─ BlogApplication.java
├─ common
│  ├─ result
│  ├─ constant
│  ├─ enums
│  └─ utils
├─ config
├─ controller
├─ service
│  └─ impl
├─ mapper
├─ entity
├─ dto
├─ vo
├─ security
├─ exception
└─ aspect
```

### 建议先做的文件

- `BlogApplication.java`
- `application.yml`
- `common/result/Result.java`
- `common/result/ResultCode.java`
- `exception/GlobalExceptionHandler.java`

### 验收标准

- `mvn spring-boot:run` 能启动。
- 浏览器访问 `http://localhost:8080/doc.html` 或 SpringDoc 页面能看到 API 文档。
- 写一个临时健康检查接口 `GET /api/health`，返回统一响应：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": "ok"
}
```

### 推荐提交

```bash
git add backend
git commit -m "chore: init backend project"
```

## 4. 第 2 步：设计并初始化数据库(已完成)

### 目标

先把 MVP 必需表建好，让后续接口开发有真实数据基础。

### 要实现的内容

优先创建以下表：

- `sys_user`
- `sys_role`
- `sys_user_role`
- `sys_permission`
- `sys_role_permission`
- `blog_article`
- `blog_category`
- `blog_tag`
- `blog_article_tag`
- `blog_comment`
- `blog_article_like`
- `blog_article_favorite`

### 建议动作

1. 在 `backend/src/main/resources/db/schema.sql` 写建表 SQL。
2. 在 `backend/src/main/resources/db/data.sql` 写初始化数据。
3. 初始化角色：`user`、`admin`、`super_admin`。
4. 初始化一个超级管理员账号。
5. 初始化一批分类和标签，方便后续测试。

### 重点规则

- 密码字段存 BCrypt 后的密文。
- `username` 唯一。
- `email`、`phone` 建议唯一。
- 点赞表和收藏表添加唯一约束：`article_id + user_id`。
- 核心业务表使用 `is_deleted` 做逻辑删除。

### 验收标准

- MySQL 能成功执行建表脚本。
- 数据库中能看到初始化角色和管理员。
- Spring Boot 能正常连接 MySQL。

### 推荐提交

```bash
git add backend/src/main/resources
git commit -m "chore: add database schema"
```

## 5. 第 3 步：统一返回、异常处理、参数校验（完成）

### 目标

先把所有接口的通用底座做稳，后面写业务接口会轻松很多。

### 要实现的内容

- 统一响应对象 `Result<T>`。
- 统一状态码枚举 `ResultCode`。
- 业务异常 `BusinessException`。
- 全局异常处理 `GlobalExceptionHandler`。
- 参数校验错误统一返回。
- 分页请求对象 `PageQuery`。
- 分页响应对象 `PageResult<T>`。

### 验收标准

- 参数缺失时返回 `400` 风格的统一响应。
- 未知异常时返回 `500` 风格的统一响应。
- 业务异常能返回清晰错误信息。

### 推荐提交

```bash
git add backend/src/main/java
git commit -m "feat: add common response and exception handling"
```

## 6. 第 4 步：用户注册登录和 JWT （完成）

### 目标

完成用户系统最小闭环：注册、登录、拿 Token、用 Token 访问当前用户信息。

### 要实现的接口

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/logout`
- `GET /api/users/me`
- `PUT /api/users/me`
- `PUT /api/users/me/password`

### 要实现的后端能力

- `SysUser`、`SysRole`、`SysUserRole` 实体。
- 用户 Mapper。
- 用户 Service。
- BCrypt 密码加密。
- JWT 生成和解析。
- Spring Security 认证过滤器。
- 当前登录用户上下文。

### 开发建议

先不追求复杂权限模型，先完成：

1. 注册用户。
2. 登录返回 Token。
3. 携带 Token 访问 `/api/users/me`。
4. 不带 Token 访问用户信息时返回未登录。

### 验收标准

- 注册成功后数据库出现用户。
- 密码不是明文。
- 登录成功返回 Token。
- 携带 Token 能访问当前用户信息。
- 被禁用用户不能登录。

### 推荐提交

```bash
git add backend/src/main/java
git commit -m "feat: add user auth with jwt"
```

## 7. 第 5 步：角色权限基础能力（完成）

### 目标

把普通用户、管理员、超级管理员的接口访问控制先跑通。

### 要实现的内容

- 加载用户角色。
- Spring Security 中配置接口访问规则。
- 支持 `@PreAuthorize` 或类似方式做方法级权限。
- 后台接口要求 `admin` 或 `super_admin`。
- 角色权限管理接口先可做简化版。

### 优先实现接口

- `GET /api/admin/roles`
- `GET /api/admin/permissions`
- `PUT /api/admin/roles/{id}/permissions`

### 验收标准

- 游客不能访问 `/api/admin/**`。
- 普通用户不能访问 `/api/admin/**`。
- 管理员可以访问后台基础接口。
- 只有超级管理员可以修改角色权限。

### 推荐提交

```bash
git add backend/src/main/java
git commit -m "feat: add role based access control"
```

## 8. 第 6 步：分类和标签接口(已完成)

### 目标

先做文章系统依赖的基础数据，让写文章时能选择分类和标签。

### 要实现的接口

前台：

- `GET /api/categories`
- `GET /api/categories/{id}`
- `GET /api/tags`
- `GET /api/tags/{id}`

后台：

- `GET /api/admin/categories`
- `POST /api/admin/categories`
- `PUT /api/admin/categories/{id}`
- `DELETE /api/admin/categories/{id}`
- `GET /api/admin/tags`
- `POST /api/admin/tags`
- `PUT /api/admin/tags/{id}`
- `DELETE /api/admin/tags/{id}`

### 开发建议

分类和标签是最适合练手的 CRUD 模块，建议把 Controller、Service、Mapper、DTO、VO 的分层模式在这里定下来，后面文章和评论照这个模式扩展。

### 验收标准

- 游客只能看到启用的分类和标签。
- 管理员可以新增、修改、删除分类和标签。
- 删除建议使用逻辑删除。
- 分类名、标签名建议唯一。

### 推荐提交

```bash
git add backend/src/main/java
git commit -m "feat: add category and tag management"
```

## 9. 第 7 步：文章草稿、发布、列表、详情(已完成)

### 目标

完成博客系统最核心的文章闭环。

### 要实现的接口

- `POST /api/articles/drafts`
- `PUT /api/articles/{id}`
- `POST /api/articles/preview`
- `POST /api/articles/{id}/publish`
- `DELETE /api/articles/{id}`
- `GET /api/users/me/articles`
- `GET /api/articles`
- `GET /api/articles/{id}`

### 开发顺序建议

1. 先实现文章实体、Mapper、Service。
2. 实现保存草稿。
3. 实现我的文章列表。
4. 实现编辑文章。
5. 实现发布文章。
6. 实现前台文章列表。
7. 实现文章详情。
8. 实现删除文章。
9. 最后处理标签绑定和查询展示。

### 重点规则

- 草稿只有作者本人能看。
- 前台列表只展示已发布文章。
- 发布时校验标题、正文、分类。
- 编辑文章必须校验作者本人或管理员。
- 删除文章建议逻辑删除。
- 查看详情时浏览量加一。

### 验收标准

- 普通用户可以保存草稿。
- 草稿不出现在前台文章列表。
- 用户可以发布文章。
- 发布后游客能看到文章列表和详情。
- 用户不能编辑别人的文章。
- 管理员能管理文章。

### 推荐提交

```bash
git add backend/src/main/java
git commit -m "feat: add article publishing flow"
```

## 10. 第 8 步：评论接口(已完成)

### 目标

完成文章详情页的评论互动。

### 要实现的接口

- `GET /api/articles/{articleId}/comments`
- `POST /api/articles/{articleId}/comments`
- `DELETE /api/comments/{id}`
- `GET /api/admin/comments`
- `DELETE /api/admin/comments/{id}`

### 开发建议

MVP 阶段只做一级评论。`parent_id` 可以在数据库预留，但前端和接口暂时不展示多级回复。

### 重点规则

- 游客可以查看评论。
- 登录用户可以发表评论。
- 评论不能为空。
- 评论作者可以删除自己的评论。
- 文章作者可以删除自己文章下的评论。
- 管理员可以删除任意评论。
- 新增和删除评论时同步维护文章 `comment_count`。

### 验收标准

- 文章详情能查看评论列表。
- 登录后能发表评论。
- 删除评论后前台不再展示。
- 文章评论数能正确增减。

### 推荐提交

```bash
git add backend/src/main/java
git commit -m "feat: add article comments"
```

## 11. 第 9 步：点赞和收藏接口（已完成）

### 目标

完成用户对文章的基础互动行为。

### 要实现的接口

- `POST /api/articles/{articleId}/like`
- `DELETE /api/articles/{articleId}/like`
- `POST /api/articles/{articleId}/favorite`
- `DELETE /api/articles/{articleId}/favorite`
- `GET /api/users/me/favorites`

### 重点规则

- 必须登录才能点赞和收藏。
- 同一用户不能重复点赞同一文章。
- 同一用户不能重复收藏同一文章。
- 点赞、取消点赞需要同步维护 `like_count`。
- 收藏、取消收藏需要同步维护 `favorite_count`。
- 建议接口保持幂等，重复取消不会导致系统异常。

### 验收标准

- 点赞后文章详情显示点赞数增加。
- 取消点赞后点赞数减少。
- 重复点赞不会产生重复记录。
- 收藏后能在我的收藏列表看到文章。
- 取消收藏后我的收藏列表不再出现。

### 推荐提交

```bash
git add backend/src/main/java
git commit -m "feat: add article likes and favorites"
```

## 12. 第 10 步：后台管理接口(已完成)

### 目标

完成管理员对平台核心数据的管理能力。

### 要实现的模块

- 后台首页统计。
- 用户管理。
- 文章管理。
- 评论管理。
- 分类管理。
- 标签管理。
- 角色权限管理。

### 要实现的接口

- `GET /api/admin/dashboard`
- `GET /api/admin/users`
- `GET /api/admin/users/{id}`
- `PUT /api/admin/users/{id}/status`
- `PUT /api/admin/users/{id}/roles`
- `GET /api/admin/articles`
- `PUT /api/admin/articles/{id}/offline`
- `PUT /api/admin/articles/{id}/restore`
- `DELETE /api/admin/articles/{id}`
- `GET /api/admin/comments`
- `DELETE /api/admin/comments/{id}`

分类、标签后台接口如果已在第 6 步完成，这里只需要补充筛选、分页和权限校验。

### 验收标准

- 普通用户不能访问后台接口。
- 管理员可以管理用户、文章、评论、分类、标签。
- 普通管理员不能修改超级管理员。
- 超级管理员可以修改用户角色和角色权限。

### 推荐提交

```bash
git add backend/src/main/java
git commit -m "feat: add admin management APIs"
```

## 13. 第 11 步：接口文档和联调整理（已完成）

### 目标

让后端接口进入可交付状态，方便前端开发。

### 要做的事

- 完善 SpringDoc OpenAPI 注解。
- 对照 `API_SPEC.md` 检查接口是否齐全。
- 统一响应格式。
- 统一错误信息。
- 整理 Postman 或 Apifox 测试集合。
- 准备一份联调用的测试账号。

### 推荐测试账号

| 角色 | 用户名 | 说明 |
| --- | --- | --- |
| 普通用户 | user01 | 发文章、评论、点赞收藏 |
| 管理员 | admin01 | 后台管理 |
| 超级管理员 | root | 角色权限管理 |

### 验收标准

- 所有 MVP 接口能在接口文档中看到。
- 关键接口能通过 Postman 或 Apifox 调通。
- 未登录、权限不足、参数错误都有明确响应。

### 推荐提交

```bash
git add backend
git commit -m "docs: complete backend api documentation"
```

## 14. 第 12 步：前端页面开发(已完成)

### 目标

在后端接口稳定后，开始做前台和后台页面。

### 推荐技术栈

优先建议：

- Vue 3
- Vite
- TypeScript
- Element Plus
- Pinia
- Vue Router
- Axios
- Markdown 编辑器和 Markdown 渲染组件

### 前台页面顺序

1. 登录注册页。
2. 首页文章列表。
3. 文章详情页。
4. 写文章页面。
5. 个人中心。
6. 我的文章。
7. 我的草稿。
8. 我的收藏。

### 后台页面顺序

1. 后台登录后布局。
2. 后台首页统计。
3. 用户管理。
4. 文章管理。
5. 评论管理。
6. 分类管理。
7. 标签管理。
8. 角色权限管理。

### 验收标准

- 游客可以浏览文章。
- 用户可以登录、写文章、发布文章。
- 用户可以评论、点赞、收藏。
- 管理员可以进入后台管理数据。

## 15. 第 13 步：前后端联调与优化（已完成）

### 目标

把完整业务闭环跑通，并修复体验和权限问题。

### 联调核心链路

1. 注册普通用户。
2. 登录。
3. 修改个人资料。
4. 创建草稿。
5. 发布文章。
6. 游客查看文章列表和详情。
7. 另一个用户登录后评论文章。
8. 点赞文章。
9. 收藏文章。
10. 管理员登录后台。
11. 管理员下架文章。
12. 前台不再展示下架文章。

### 必查问题

- Token 过期后是否跳回登录。
- 普通用户是否能访问后台接口。
- 普通用户是否能编辑别人的文章。
- 草稿是否会出现在前台。
- 文章删除后是否还可访问。
- 评论、点赞、收藏数量是否正确。
- 列表接口是否分页。

### 验收标准

- 核心业务闭环能完整跑通。
- 权限校验没有明显越权漏洞。
- 接口响应格式统一。
- 前端页面没有明显空白、报错、按钮无反馈问题。

## 16. 建议的 MVP 里程碑

### 里程碑 1：后端基础可运行

完成第 1 步到第 3 步。

结果：项目能启动，数据库能连接，统一响应和异常处理可用。

### 里程碑 2：用户认证可运行

完成第 4 步到第 5 步。

结果：用户能注册登录，Token 和权限校验可用。

### 里程碑 3：文章闭环可运行

完成第 6 步到第 7 步。

结果：用户能保存草稿、发布文章，游客能浏览文章。

### 里程碑 4：互动闭环可运行

完成第 8 步到第 9 步。

结果：评论、点赞、收藏可用。

### 里程碑 5：后台管理可运行

完成第 10 步到第 11 步。

结果：管理员可以管理平台核心数据。

### 里程碑 6：前端可用

完成第 12 步到第 13 步。

结果：形成一个真正可用的多用户技术博客系统。

## 17. 每天 vibe coding 的推荐节奏

### 开始前

- 先看当前阶段目标。
- 只选 1 到 2 个接口或页面做。
- 明确今天验收标准。

### 开发中

- 先写数据库字段或 DTO。
- 再写 Service。
- 再写 Controller。
- 最后用接口工具测试。

### 结束前

- 跑一遍相关接口。
- 记录还没做完的问题。
- 提交 Git。

## 18. 暂时不要做的内容

这些功能可以后续扩展，MVP 阶段不要过早投入：

- 评论多级回复。
- 文章审核。
- 评论审核。
- 敏感词过滤。
- 私信。
- 消息通知。
- 全文搜索引擎。
- 推荐算法。
- 专栏。
- 积分系统。
- 复杂数据统计。
- Redis 浏览量异步同步。

## 19. 最推荐的第一天任务

第一天不要急着写文章系统。最推荐只做后端基础骨架：

1. 创建 Spring Boot 项目。
2. 配好 Maven 依赖。
3. 配好 MySQL 连接。
4. 建好基础包结构。
5. 写 `Result` 统一返回。
6. 写 `GlobalExceptionHandler`。
7. 写 `GET /api/health`。
8. 跑起来并提交。

第一天的目标不是功能多，而是让项目从一堆文档变成一个能启动、能访问、能继续扩展的后端服务。
