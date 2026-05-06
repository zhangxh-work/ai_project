# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

AI-Project 是一个前后端分离的全栈后台管理系统，采用 Vue 2.6.x + Spring Boot 2.7.x 架构。实现了用户认证（JWT）、基于角色的权限控制（RBAC）、部门/角色/菜单管理以及系统日志功能。

## 全局规范

- 所有回答和代码注释必须使用中文。 包括但不限于：与用户的对话回复，代码中的注释（单行注释、多行注释、JSDoc）， Commit 信息，错误提示文案
- 后端接口统一采用Get和Post请求，简单的查询使用Get请求，复杂查询使用Post请求，修改删除新增都使用Post请求。
- 分页查询入参统一使用XXXQuery实体类，继承BaseQuery类，包含分页参数（pageNum, pageSize），响应统一使用Result类返回。
- 前端使用node 14.x，使用 npm 管理依赖。后端使用 Java 8，使用 Maven 管理依赖。
- 优先复用已有组件，避免重复造轮子。
- 不要随意新增依赖
- 所有的接口和方法要标明注释 ，包括参数、返回值、异常等，实体类字段要标明注释。
- 每次修改或新增表时，都要在 docs/database/mysql_schema.sql 中记录, 标注修改时间、创建人、修改内容和sql语句。

## 目录结构

```
AI_Project/
├── app-backend/                 # Spring Boot 2.7.x 后端（Java 8）
│   ├── src/main/java/com/ai/
│   │   ├── annotation/          # 自定义注解（@DataPermission）
│   │   ├── aspect/              # AOP 切面（@SysLogAspect, @DataPermissionAspect）
│   │   ├── common/              # 公共类：Result, JwtUtil
│   │   ├── config/              # 配置类（Security, Cors, MybatisPlus 等）
│   │   ├── controller/          # REST 控制器（Auth, User, Role, Department, Menu, Log）
│   │   ├── dto/                 # 请求/响应 DTO 和查询对象
│   │   ├── entity/              # JPA/MyBatis-Plus 实体（User, Role, Menu, Department, SysLog, LoginLog）
│   │   ├── exception/           # 全局异常处理器 GlobalExceptionHandler
│   │   ├── mapper/              # MyBatis-Plus Mapper（XML 在 resources/mapper/ 下）
│   │   ├── service/             # Service 接口 + impl/ 实现包
│   │   └── utils/               # 工具类 SecurityUtils
│   └── src/main/resources/
│       ├── application.yml      # 配置文件：端口 8090, MySQL, Redis, JWT
│       └── mapper/              # MyBatis XML 映射文件
├── app-frontend/                # Vue 2.6.x + Element UI 前端
│   ├── src/
│   │   ├── api/axios.js         # Axios 实例（含拦截器）
│   │   ├── router/index.js      # Vue Router（含 beforeEach 守卫）
│   │   ├── store/               # Vuex 状态管理（store/modules/auth.js）
│   │   └── views/               # 页面组件（Login, Register, Profile, Home, system/*, log/*）
│   └── vue.config.js
└── docs/
    ├── database/mysql_schema.sql
    └── api/api文档.md
```

## 后端架构

分层架构：`Controller → Service → Service.impl → Mapper → Database`。DTO 与 Entity 分离，API 契约不直接暴露实体。MyBatis-Plus 处理 ORM，复杂 SQL 使用 XML 映射文件。JWT 令牌通过 `JwtUtil` 管理，由 Spring Security（`SecurityConfig`）校验。密码使用 `PasswordEncoder` 加密。软删除通过 `is_deleted` 字段实现。

## 常用命令

### 后端
```bash
cd app-backend
mvn clean install            # 构建
mvn spring-boot:run          # 启动开发服务（端口 8090）
```

### 前端
```bash
cd app-frontend
npm install                   # 安装依赖
npm run serve                 # 启动开发服务器
npm run build                 # 生产构建
npm run lint                  # ESLint 检查
```

## 关键配置

- **后端配置**: `app-backend/src/main/resources/application.yml` — MySQL（localhost:3306/ai-project）、Redis（localhost:6379）、JWT 密钥及过期时间
- **前端配置**: 代理/API 基础地址在 `vue.config.js` 或 axios 拦截器中配置
- **数据库结构**: `docs/database/mysql_schema.sql`
