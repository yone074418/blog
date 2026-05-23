

## 1. 项目概述

本项目是一个多用户技术博客系统，整体形态参考 CSDN 的基础博客社区功能，但第一阶段不追求完整复刻 CSDN，而是优先完成一个清晰、稳定、可用的技术博客平台。

系统核心业务流程如下：

- 用户注册 / 登录
- 写文章
- 保存草稿
- 预览文章
- 发布文章
- 浏览文章
- 评论文章
- 点赞文章
- 收藏文章
- 后台管理
- 权限控制

项目开发思路：

1. 先完成后端基础功能。
2. 再完成前端页面。
3. 最后进行前后端联调和功能优化。

第一阶段重点是后端能力，包括用户系统、文章系统、分类标签系统、评论系统、点赞收藏系统、后台管理和权限控制。

---

## 2. 项目目标

### 2.1 MVP 目标

MVP 阶段必须完成以下核心功能：

- 用户注册、登录、退出
- 用户个人信息管理
- 文章发布、编辑、删除
- 文章草稿保存
- 文章预览
- 文章列表和文章详情
- 分类管理
- 标签管理
- 评论发布和删除
- 文章点赞和取消点赞
- 文章收藏和取消收藏
- 后台用户管理
- 后台文章管理
- 后台评论管理
- 后台分类管理
- 后台标签管理
- 角色权限控制
- 接口权限校验
- 数据权限校验

### 2.2 后续版本目标

MVP 完成后，可以逐步扩展：

- 评论回复
- 文章审核
- 评论审核
- 敏感词过滤
- 用户关注
- 私信功能
- 消息通知
- 全文搜索
- 热门文章推荐
- 专栏功能
- 数据统计
- 操作日志
- 文件资源管理

---

## 3. 技术栈要求

## 3.1 后端技术栈

后端使用 Java 技术栈。

推荐技术：

- Java 17
- Spring Boot
- Spring Security
- JWT
- MyBatis Plus
- MySQL 8.x
- Redis
- Maven
- Spring Validation
- SpringDoc OpenAPI 或 Swagger

说明：

- MVP 阶段 Redis 不是强制必须，但代码结构需要预留缓存扩展空间。
- 权限认证建议使用 Spring Security + JWT。
- 数据访问层建议使用 MyBatis Plus。
- API 文档建议使用 SpringDoc OpenAPI。

---

## 3.2 前端技术栈

前端在后端基础功能完成后再开发。

可选技术：

- Vue 3 + Vite + TypeScript
- Element Plus
- Pinia
- Vue Router
- Axios
- Markdown 编辑器
- Markdown 渲染组件

如果选择 React，也可以使用：

- React
- Vite
- TypeScript
- Ant Design
- React Router
- Zustand 或 Redux Toolkit
- Axios

前端第一阶段重点：

- 首页
- 文章列表页
- 文章详情页
- 登录注册页
- 写文章页面
- 个人中心
- 后台管理页面

---

## 3.3 数据库

数据库使用 MySQL。

核心表包括：

- sys_user
- sys_role
- sys_user_role
- sys_permission
- sys_role_permission
- blog_article
- blog_category
- blog_tag
- blog_article_tag
- blog_comment
- blog_article_like
- blog_article_favorite

可延后实现的表：

- blog_article_view
- sys_file
- sys_operation_log
- sys_notice

---

## 4. 项目结构规范

## 4.1 后端项目结构

后端建议结构如下：

```text
backend/
├─ src/main/java
│  └─ com/example/blog
│     ├─ BlogApplication.java
│     ├─ common
│     │  ├─ result
│     │  ├─ constant
│     │  ├─ enums
│     │  └─ utils
│     ├─ config
│     ├─ controller
│     ├─ service
│     │  └─ impl
│     ├─ mapper
│     ├─ entity
│     ├─ dto
│     ├─ vo
│     ├─ security
│     ├─ exception
│     └─ aspect
└─ src/main/resources
   ├─ application.yml
   ├─ mapper
   └─ static