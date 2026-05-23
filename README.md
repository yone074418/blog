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

- 创建 `backend` 后端 Maven 项目。
- 创建 `com.example.blog` 标准包结构。
- 创建 Spring Boot 启动类。
- 接入 Spring Web、Validation、Security、MyBatis Plus、MySQL、JWT、SpringDoc OpenAPI 等基础依赖。
- 创建 `application.yml`，包含服务端口、应用名称、MySQL 数据源占位、MyBatis Plus 和 SpringDoc 基础配置。
- 实现统一响应结构：
  - `Result`
  - `ResultCode`
- 实现全局异常处理：
  - 业务异常
  - 参数校验异常
  - 未知系统异常
- 创建健康检查接口：
  - `GET /api/health`
- 添加基础测试，验证统一响应和健康检查接口。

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

- 统一响应结构是否符合约定。
- 健康检查接口是否可匿名访问并返回标准响应。

## 下一步开发建议

建议下一步先完成用户认证基础闭环：

1. 创建用户、角色、权限相关数据库表初始化脚本。
2. 实现用户注册接口。
3. 实现用户登录接口。
4. 接入 JWT 签发与解析。
5. 接入 Spring Security JWT 过滤器。
6. 实现当前登录用户信息接口。
7. 建立接口权限校验基础模型。
