# 多用户技术博客系统

一个前后端分离的技术博客系统，支持用户发文、草稿、评论、点赞、收藏和后台管理，适合作为 Spring Boot + Vue 的完整业务闭环项目。

## 技术栈

- 后端：Java 17、Spring Boot、Spring Security、JWT、MyBatis Plus、MySQL、Maven
- 前端：Vue 3、Vite、TypeScript、Element Plus、Pinia、Vue Router、Axios
- 文档：SpringDoc OpenAPI

## 功能

- 用户注册、登录、退出、个人资料维护
- 文章草稿、预览、发布、编辑、删除
- 前台文章列表、文章详情、评论列表
- 评论、点赞、收藏及数量同步
- 后台用户、文章、评论、分类、标签管理
- 管理员、超级管理员角色权限控制
- 统一 `Result<T>` 响应和 `PageResult<T>` 分页响应

## 目录

```text
backend/     Spring Boot 后端
frontend/    Vue 3 前端
docs/        接口联调文档和 Postman 集合
API_SPEC.md  接口说明
DATABASE.md  数据库设计
```

## 本地启动

初始化 MySQL：

```powershell
mysql -u root -p < backend/src/main/resources/db/init.sql
```

启动后端：

```powershell
cd backend
mvn spring-boot:run
```

启动前端：

```powershell
cd frontend
npm install
npm run dev
```

默认访问地址：

- 前端：http://localhost:5173
- 后端：http://localhost:8080
- Swagger：http://localhost:8080/swagger-ui.html

## 配置

本地数据库和 JWT 配置在 `backend/src/main/resources/application.yml`，正式环境请使用环境变量覆盖，不要提交真实密钥或生产数据库信息。

常用环境变量：

```text
BLOG_DB_URL
BLOG_DB_USERNAME
BLOG_DB_PASSWORD
BLOG_JWT_SECRET
BLOG_JWT_EXPIRATION_MILLIS
```

## 测试

后端：

```powershell
cd backend
mvn test
```

前端：

```powershell
cd frontend
npm run build
```

## 联调账号

初始化脚本内置以下本地联调账号，密码均为 `12345678`：

```text
user01   普通用户
admin01  管理员
root     超级管理员
```

更多接口细节见 `API_SPEC.md` 和 `docs/api/FRONTEND_INTEGRATION.md`。
