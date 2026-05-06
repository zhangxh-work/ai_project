# AI-Project Frontend

## 项目简介

AI-Project 的前端应用，使用 Vue 2.6.x 开发，提供用户界面和交互功能。

## 技术栈

- Vue 2.6.x
- Vue Router 3.x
- Vuex 3.x
- Axios
- Element UI

## 目录结构

```
frontend/
├── public/             # 静态资源
├── src/
│   ├── components/     # 组件
│   ├── views/          # 页面视图
│   ├── router/         # 路由配置
│   ├── store/          # Vuex状态管理
│   ├── api/            # API接口封装
│   ├── assets/         # 静态资源
│   └── main.js         # 入口文件
├── package.json        # npm依赖管理
├── vue.config.js       # Vue CLI配置
└── README.md           # 前端README
```

## 安装与运行

### 前置条件

- Node.js 12+
- npm 6+

### 安装依赖

```bash
npm install
```

### 运行开发服务器

```bash
npm run serve
```

开发服务器将在 http://localhost:8081 启动。

### 构建生产版本

```bash
npm run build
```

构建产物将生成在 `dist` 目录中。

## 页面说明

- /login - 登录页面
- /register - 注册页面
- /profile - 个人资料页面
- / - 主页

## 许可证

MIT
