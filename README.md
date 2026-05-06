# AI-Project

## 项目简介

AI-Project是一个前后端分离的全栈项目，使用Vue 2.x作为前端框架，Spring Boot 2.7.x作为后端框架，实现了用户认证和基础的TODO功能。

## 技术栈

### 前端

- Vue 2.6.x
- Vue Router 3.x
- Vuex 3.x
- Axios
- Element UI

### 后端

- Spring Boot 2.7.18
- Java 8+
- Spring Security
- Spring Data JPA
- MySQL 8.0
- Lombok
- Validation
- JWT (可选)

## 项目结构

```
AI_Project/
├── app-backend/                    # 后端Spring Boot项目
├── app-frontend/                   # 前端Vue项目
├── docs/                       # 文档目录
│   ├── database/               # 数据库相关文档
│   └── api/                    # API接口文档
└── README.md                   # 项目总README
```

## 安装与运行

### 前置条件

- JDK 8+
- Maven 3.6+
- Node.js 12+
- MySQL 8.0

### 后端安装与运行

1. 配置数据库连接
   - 修改 `backend/src/main/resources/application.yml` 中的数据库连接信息

2. 初始化数据库
   - 执行 `docs/database/schema.sql` 脚本创建数据库和表

3. 构建并运行后端
   ```bash
   cd backend
   mvn clean install
   mvn spring-boot:run
   ```

### 前端安装与运行

1. 安装依赖

   ```bash
   cd frontend
   npm install
   ```

2. 运行前端开发服务器

   ```bash
   npm run serve
   ```

3. 构建生产版本
   ```bash
   npm run build
   ```

## API接口

### 认证相关

- POST /api/auth/register - 用户注册
- POST /api/auth/login - 用户登录
- POST /api/auth/logout - 用户登出
- GET /api/user/profile - 获取用户信息

## 许可证

MIT
