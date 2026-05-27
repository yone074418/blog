# 前后端联调说明

## 1. 后端启动

进入后端目录：

```powershell
cd backend
mvn spring-boot:run
```

默认服务地址：

```text
http://localhost:8080
```

健康检查：

```http
GET http://localhost:8080/api/health
```

## 2. 数据库初始化

项目使用 MySQL 8.x，初始化脚本位于：

```text
backend/src/main/resources/db/init.sql
```

本地执行：

```powershell
mysql -u root -p < backend/src/main/resources/db/init.sql
```

后端数据库连接可通过环境变量覆盖：

```text
BLOG_DB_URL
BLOG_DB_USERNAME
BLOG_DB_PASSWORD
```

## 3. 接口文档

Swagger UI：

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON：

```text
http://localhost:8080/v3/api-docs
```

接口规格文档：

```text
API_SPEC.md
```

Postman 集合：

```text
docs/api/blog-mvp.postman_collection.json
```

## 4. 认证方式

登录接口返回 JWT Token。需要登录的接口统一携带请求头：

```http
Authorization: Bearer <token>
```

Postman 集合中已配置变量：

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| baseUrl | http://localhost:8080 | 后端服务地址 |
| userToken | 空 | 普通用户 Token |
| adminToken | 空 | 管理员 Token |
| rootToken | 空 | 超级管理员 Token |

登录请求的 test script 会自动写入对应 Token 变量。

## 5. 推荐测试账号

初始化 SQL 已包含以下联调用账号，明文测试密码均为 `12345678`，密码在数据库中使用 BCrypt 密文保存。

| 角色 | 用户名 | 说明 |
| --- | --- | --- |
| 普通用户 | user01 | 发文章、评论、点赞收藏 |
| 管理员 | admin01 | 后台管理 |
| 超级管理员 | root | 角色权限管理 |

## 6. 权限边界

| 角色 | 权限范围 |
| --- | --- |
| 游客 | 访问公开文章、公开评论、分类、标签、注册、登录和健康检查 |
| 普通用户 | 游客能力，另可维护个人资料、文章、评论、点赞和收藏 |
| 管理员 | 普通用户能力，另可访问 `/api/admin/**` 下的后台查询和内容管理接口 |
| 超级管理员 | 管理员能力，另可修改用户角色和角色权限 |

后台接口统一使用管理员或超级管理员 Token。修改用户角色、修改角色权限必须使用 `rootToken`。

## 7. 常见错误响应

未登录或 Token 无效：

```json
{
  "code": 40100,
  "message": "未登录或登录已失效",
  "data": null
}
```

权限不足：

```json
{
  "code": 40300,
  "message": "权限不足",
  "data": null
}
```

参数错误：

```json
{
  "code": 40001,
  "message": "参数校验失败",
  "data": {
    "username": "用户名不能为空"
  }
}
```

业务错误：

```json
{
  "code": 50001,
  "message": "文章不存在或未发布",
  "data": null
}
```

## 8. 建议联调顺序

1. 注册 / 登录
2. 获取当前用户
3. 查询分类标签
4. 保存草稿
5. 发布文章
6. 查询文章列表和详情
7. 评论
8. 点赞收藏
9. 后台管理接口

## 9. 响应约定

所有 Controller 接口统一返回 `Result<T>`。分页接口统一返回 `Result<PageResult<T>>`，分页数据字段为 `records`、`total`、`pageNum`、`pageSize`、`pages`、`hasPrevious` 和 `hasNext`。

前端不要依赖 `password`、`isDeleted`、`deleteTime` 等内部字段；这些字段不应出现在接口响应中。
