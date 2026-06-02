# 技术博客系统

前后端分离的多用户技术博客项目，支持文章、草稿、评论、点赞、收藏、后台管理和权限控制。

## 技术栈

- 后端：Java 17、Spring Boot、Spring Security、JWT、MyBatis Plus、MySQL
- 前端：Vue 3、Vite、TypeScript、Element Plus、Pinia、Vue Router

## 本地运行

```powershell
mysql -u root -p < backend/src/main/resources/db/init.sql

cd backend
mvn spring-boot:run

cd ../frontend
npm install
npm run dev
```

访问地址：

- 前端：http://localhost:5173
- 后端：http://localhost:8080
- Swagger：http://localhost:8080/swagger-ui.html

## 环境变量

```text
BLOG_DB_URL
BLOG_DB_USERNAME
BLOG_DB_PASSWORD
BLOG_JWT_SECRET
BLOG_JWT_EXPIRATION_MILLIS
```
