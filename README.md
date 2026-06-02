# 技术博客系统

一个前后端分离的多用户技术博客项目，包含文章、草稿、评论、点赞、收藏、后台管理和权限控制等基础功能。

## 技术栈

- 后端：Java 17、Spring Boot、Spring Security、JWT、MyBatis Plus、MySQL、Maven
- 前端：Vue 3、Vite、TypeScript、Element Plus、Pinia、Vue Router、Axios
- 文档：SpringDoc OpenAPI

## 主要功能

- 用户注册、登录、退出和个人资料维护
- 文章发布、编辑、删除、草稿保存和预览
- 文章列表、详情、分类和标签
- 评论、点赞、收藏
- 后台用户、文章、评论、分类、标签管理
- 角色权限和接口权限校验

## 项目结构

```text
backend/    Spring Boot 后端
frontend/   Vue 3 前端
docs/       接口联调文档
```

## 本地运行

初始化数据库：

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

## 环境变量

敏感配置建议使用环境变量覆盖，不要提交真实密钥或生产数据库信息。

```text
BLOG_DB_URL
BLOG_DB_USERNAME
BLOG_DB_PASSWORD
BLOG_JWT_SECRET
BLOG_JWT_EXPIRATION_MILLIS
```

更多接口和数据库说明见 `API_SPEC.md`、`DATABASE.md` 和 `docs/`。
