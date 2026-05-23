# 技术设计文档（Tech Design）

## 1. 技术栈选择

### 1.1 前端

* **语言与框架**: HTML5 + CSS3 + JavaScript + Vue.js 或 React
* **UI 库**: Element Plus / Ant Design Vue（Vue）或 Ant Design React（React）
* **富文本编辑器**: TipTap 或 Quill（用于 Markdown 编辑或文章创作）
* **状态管理**: Vuex / Pinia（Vue）或 Redux（React）
* **路由管理**: Vue Router（Vue）或 React Router（React）
* **前端构建**: Vite 或 Webpack

### 1.2 后端

* **语言与框架**: Java 17 + Spring Boot
* **安全**: Spring Security + JWT
* **数据库访问**: MyBatis Plus 
* **缓存**: Redis
* **任务调度**: Spring Task / Quartz（用于定时任务，如浏览量统计）

### 1.3 数据库

* **关系型数据库**: MySQL
* **主要表**: 用户表、文章表、评论表、标签表、分类表、收藏表、点赞记录表、角色权限表
* **索引设计**: 常用查询字段（用户名、文章标题、作者 ID、分类 ID、发布时间）
* **分区/优化**: 可选分库分表，预留性能扩展空间

### 1.4 其他工具

* **版本管理**: Git + GitHub 
* **依赖管理**: Maven
* **API 文档**: Swagger 或 SpringDoc OpenAPI
* **监控与日志**: Spring Boot Actuator + ELK 或 Prometheus + Grafana

---

## 2. 项目结构

```
backend/                   # 后端项目
├─ src/main/java
│  ├─ com.project.blog
│  │  ├─ controller       # 接口层
│  │  ├─ service          # 业务逻辑层
│  │  ├─ mapper           # 数据访问层
│  │  ├─ entity           # 实体类
│  │  ├─ dto              # 请求对象
│  │  ├─ vo               # 响应对象
│  │  ├─ config           # 配置类
│  │  ├─ security         # 认证与权限
│  │  ├─ exception        # 异常处理
│  │  └─ util             # 工具类
├─ src/main/resources
│  ├─ application.yml     # 配置文件
│  ├─ mapper              # SQL Mapper 文件
frontend/                  # 前端项目
├─ src
│  ├─ components           # 可复用组件
│  ├─ views                # 页面视图
│  ├─ router               # 路由
│  ├─ store                # 状态管理
│  └─ assets               # 静态资源
```

* 前后端分离，接口规范统一。
* 后端提供 RESTful API。
* 前端通过路由、组件化进行页面管理。

---

## 3. 关键技术点

### 3.1 权限控制

* 前后端角色权限分离。
* 使用 JWT + Spring Security 实现接口访问控制。
* 后端严格校验每个操作权限，防止越权。
* 数据权限控制：用户只能访问自己的草稿/文章，管理员可以管理全部数据。

### 3.2 Markdown 富文本编辑与渲染

* 支持技术文章排版和代码高亮。
* 前端编辑器与后端存储 HTML/Markdown 原始内容。
* 防止 XSS 攻击，渲染前过滤危险标签。

### 3.3 数据一致性与缓存

* 点赞、收藏、浏览量统计采用 Redis 缓存优化性能。
* 数据库表中冗余点赞/收藏数量，用于列表展示。
* 定时任务同步缓存数据到数据库，保证数据一致性。

### 3.4 搜索与筛选

* MVP 阶段使用 MySQL LIKE 模糊搜索。
* 后续可使用 Elasticsearch 提升全文检索性能。
* 支持文章标题、正文、作者、标签、分类等多维度搜索。

### 3.5 后端性能优化

* 分页查询，避免一次性加载大量数据。
* 热门文章、分类、标签列表可缓存。
* 数据库索引设计，优化常用查询。

### 3.6 日志与监控

* 用户操作日志：登录、文章发布、评论等。
* 管理员操作日志：管理文章、用户、评论、分类、标签。
* 异常日志记录与报警。
* 后期可接入监控系统如 Prometheus + Grafana。

### 3.7 安全

* 密码加密存储（BCrypt）。
* 登录验证（JWT Token）。
* 防止 SQL 注入、XSS 和 CSRF 攻击。
* 文件上传限制：类型、大小，防止恶意脚本上传。
* 敏感词过滤（后期扩展）。
