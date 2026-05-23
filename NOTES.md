# 项目备注

## 初始化说明

本次初始化的目标是先让后端项目稳定跑起来，不提前实现用户、文章、评论、点赞收藏等具体业务功能。

当前后端已经具备以下基础能力：

- 标准 Spring Boot Maven 项目结构。
- 统一 API 返回格式。
- 全局异常处理。
- Spring Security 基础配置。
- SpringDoc OpenAPI 基础配置。
- MyBatis Plus 与 MySQL 依赖和配置占位。
- 健康检查接口。
- 基础自动化测试。

## 统一响应约定

接口统一返回：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

当前常用业务码约定：

- `200`：操作成功
- `400`：参数错误
- `401`：未登录或 Token 无效
- `403`：权限不足
- `404`：数据不存在
- `409`：数据冲突
- `500`：服务器异常

## 安全配置备注

项目已经引入 Spring Security。为了保证初始化阶段健康检查和接口文档可访问，当前暂时放行：

- `GET /api/health`
- `/v3/api-docs/**`
- `/swagger-ui/**`
- `/swagger-ui.html`

其他接口默认需要认证。后续接入 JWT 后，需要把登录、注册等公开接口加入白名单，并实现 Token 过滤器。

## 数据库备注

当前只保留 MySQL 数据源占位配置，没有创建业务表和实体类。后续应优先根据 `DATABASE.md` 建立 MVP 必需表：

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

## 开发顺序建议

推荐按下面顺序推进：

1. 用户、角色、权限表结构与初始化数据。
2. 注册、登录、JWT、当前用户信息。
3. 分类和标签基础管理。
4. 文章草稿、发布、编辑、删除和详情。
5. 评论、点赞、收藏。
6. 后台管理接口。
7. 前后端联调。

## 提交备注

本次提交是项目首次初始化提交，重点是建立后端基础骨架和中文项目说明，为后续业务模块开发提供统一结构和约定。
