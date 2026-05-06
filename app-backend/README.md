# AI-Project Backend

## 项目简介

AI-Project的后端服务，使用Spring Boot 2.7.18开发，提供用户认证和TODO管理功能。

## 技术栈

- Spring Boot 2.7.18
- Java 8+
- Spring Security
- Spring Data JPA
- MySQL 8.0
- Lombok
- Validation
- JWT (可选)

## 目录结构

```
backend/
├── src/main/java/com/company/todo/
│   ├── controller/     # 控制器层
│   ├── service/        # 服务层
│   ├── entity/         # 实体类
│   ├── repository/     # 数据访问层
│   ├── dto/            # 数据传输对象
│   ├── config/         # 配置类
│   └── AppApplication.java
├── src/main/resources/
│   ├── application.yml # 配置文件
│   └── static/         # 静态资源
├── pom.xml             # Maven依赖管理
└── README.md           # 后端README
```

## 安装与运行

### 前置条件

- JDK 8+
- Maven 3.6+
- MySQL 8.0

### 配置数据库

1. 修改 `src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/todo_app?useSSL=false&serverTimezone=UTC
    username: root
    password: password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

2. 执行 `docs/database/schema.sql` 脚本创建数据库和表：

```bash
mysql -u root -p < docs/database/schema.sql
```

### 构建与运行

1. 构建项目：

```bash
mvn clean install
```

2. 运行项目：

```bash
mvn spring-boot:run
```

## API接口

### 认证相关

- POST /api/auth/register - 用户注册
- POST /api/auth/login - 用户登录
- POST /api/auth/logout - 用户登出
- GET /api/user/profile - 获取用户信息

## 许可证

MIT
