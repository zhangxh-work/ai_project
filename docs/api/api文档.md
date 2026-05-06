# 企业级后台管理系统 API 接口文档

## 1. 系统概述

本系统是一个企业级后台管理系统，基于Spring Boot + Spring Data JPA + MySQL + Redis技术栈，实现了完整的RBAC权限管理架构。系统包含用户管理、部门管理、菜单管理、角色管理、权限控制和日志管理等功能模块。

## 2. 基础信息

- 接口基础路径：`/api`
- 认证方式：JWT Token
- 请求方式：GET、POST、PUT、DELETE
- 返回格式：统一JSON格式

## 3. 统一响应格式

```json
{
  "code": 200, // 状态码，200表示成功，500表示失败
  "message": "操作成功", // 提示信息
  "data": {} // 返回数据
}
```

## 4. 认证接口

### 4.1 登录
- URL: `/api/auth/login`
- 方法: POST
- 参数:
  - username: 用户名
  - password: 密码
- 返回值:
  ```json
  {
    "code": 200,
    "message": "登录成功",
    "data": {
      "token": "JWT Token",
      "user": {
        "id": 1,
        "username": "admin",
        "nickName": "超级管理员",
        "email": "admin@example.com",
        "deptId": 1,
        "roles": [
          {
            "id": 1,
            "roleName": "超级管理员",
            "roleKey": "admin"
          }
        ]
      }
    }
  }
  ```

### 4.2 注册
- URL: `/api/auth/register`
- 方法: POST
- 参数:
  - username: 用户名
  - password: 密码
  - email: 邮箱
  - deptId: 部门ID
- 返回值:
  ```json
  {
    "code": 200,
    "message": "注册成功",
    "data": {
      "id": 2,
      "username": "user",
      "email": "user@example.com",
      "deptId": 1
    }
  }
  ```

## 5. 用户管理接口

### 5.1 获取用户列表
- URL: `/api/user/list`
- 方法: GET
- 参数:
  - page: 页码，默认0
  - size: 每页大小，默认10
  - sortBy: 排序字段，默认id
- 权限: `system:user:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "content": [
        {
          "id": 1,
          "username": "admin",
          "nickName": "超级管理员",
          "email": "admin@example.com",
          "deptId": 1,
          "enabled": true,
          "createTime": "2024-01-01 00:00:00",
          "updateTime": "2024-01-01 00:00:00"
        }
      ],
      "totalElements": 1,
      "totalPages": 1,
      "number": 0,
      "size": 10
    }
  }
  ```

### 5.2 获取用户详情
- URL: `/api/user/get/{id}`
- 方法: GET
- 参数:
  - id: 用户ID
- 权限: `system:user:query`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 1,
      "username": "admin",
      "nickName": "超级管理员",
      "email": "admin@example.com",
      "deptId": 1,
      "enabled": true,
      "createTime": "2024-01-01 00:00:00",
      "updateTime": "2024-01-01 00:00:00",
      "roles": [
        {
          "id": 1,
          "roleName": "超级管理员",
          "roleKey": "admin"
        }
      ]
    }
  }
  ```

### 5.3 添加用户
- URL: `/api/user/add`
- 方法: POST
- 参数:
  ```json
  {
    "username": "user",
    "nickName": "普通用户",
    "email": "user@example.com",
    "phone": "13800138000",
    "password": "123456",
    "deptId": 1,
    "enabled": true,
    "roleIds": [2]
  }
  ```
- 权限: `system:user:add`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 2,
      "username": "user",
      "nickName": "普通用户",
      "email": "user@example.com",
      "phone": "13800138000",
      "deptId": 1,
      "enabled": true,
      "createTime": "2024-01-01 00:00:00",
      "updateTime": "2024-01-01 00:00:00"
    }
  }
  ```

### 5.4 更新用户
- URL: `/api/user/edit`
- 方法: PUT
- 参数:
  ```json
  {
    "id": 2,
    "username": "user",
    "nickName": "普通用户",
    "email": "user@example.com",
    "phone": "13800138000",
    "deptId": 1,
    "enabled": true,
    "roleIds": [2]
  }
  ```
- 权限: `system:user:edit`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 2,
      "username": "user",
      "nickName": "普通用户",
      "email": "user@example.com",
      "phone": "13800138000",
      "deptId": 1,
      "enabled": true,
      "createTime": "2024-01-01 00:00:00",
      "updateTime": "2024-01-01 00:00:00"
    }
  }
  ```

### 5.5 删除用户
- URL: `/api/user/delete/{id}`
- 方法: DELETE
- 参数:
  - id: 用户ID
- 权限: `system:user:delete`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": null
  }
  ```

### 5.6 修改密码
- URL: `/api/user/changePassword`
- 方法: POST
- 参数:
  - id: 用户ID
  - oldPassword: 旧密码
  - newPassword: 新密码
- 权限: `system:user:resetPwd`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": null
  }
  ```

### 5.7 根据部门ID获取用户列表
- URL: `/api/user/byDept/{deptId}`
- 方法: GET
- 参数:
  - deptId: 部门ID
- 权限: `system:user:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": [
      {
        "id": 1,
        "username": "admin",
        "nickName": "超级管理员",
        "email": "admin@example.com",
        "deptId": 1,
        "enabled": true,
        "createTime": "2024-01-01 00:00:00",
        "updateTime": "2024-01-01 00:00:00"
      }
    ]
  }
  ```

## 6. 部门管理接口

### 6.1 获取部门列表
- URL: `/api/department/list`
- 方法: GET
- 参数:
  - page: 页码，默认0
  - size: 每页大小，默认10
  - sortBy: 排序字段，默认orderNum
- 权限: `system:department:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "content": [
        {
          "id": 1,
          "deptName": "总公司",
          "parentId": 0,
          "orderNum": 0,
          "createTime": "2024-01-01 00:00:00",
          "updateTime": "2024-01-01 00:00:00"
        }
      ],
      "totalElements": 1,
      "totalPages": 1,
      "number": 0,
      "size": 10
    }
  }
  ```

### 6.2 获取部门详情
- URL: `/api/department/get/{id}`
- 方法: GET
- 参数:
  - id: 部门ID
- 权限: `system:department:query`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 1,
      "deptName": "总公司",
      "parentId": 0,
      "orderNum": 0,
      "createTime": "2024-01-01 00:00:00",
      "updateTime": "2024-01-01 00:00:00"
    }
  }
  ```

### 6.3 添加部门
- URL: `/api/department/add`
- 方法: POST
- 参数:
  ```json
  {
    "deptName": "技术部",
    "parentId": 1,
    "orderNum": 1
  }
  ```
- 权限: `system:department:add`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 2,
      "deptName": "技术部",
      "parentId": 1,
      "orderNum": 1,
      "createTime": "2024-01-01 00:00:00",
      "updateTime": "2024-01-01 00:00:00"
    }
  }
  ```

### 6.4 更新部门
- URL: `/api/department/edit`
- 方法: PUT
- 参数:
  ```json
  {
    "id": 2,
    "deptName": "技术部",
    "parentId": 1,
    "orderNum": 1
  }
  ```
- 权限: `system:department:edit`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 2,
      "deptName": "技术部",
      "parentId": 1,
      "orderNum": 1,
      "createTime": "2024-01-01 00:00:00",
      "updateTime": "2024-01-01 00:00:00"
    }
  }
  ```

### 6.5 删除部门
- URL: `/api/department/delete/{id}`
- 方法: DELETE
- 参数:
  - id: 部门ID
- 权限: `system:department:delete`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": null
  }
  ```

### 6.6 获取部门树形结构
- URL: `/api/department/tree`
- 方法: GET
- 权限: `system:department:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": [
      {
        "id": 1,
        "deptName": "总公司",
        "parentId": 0,
        "orderNum": 0,
        "createTime": "2024-01-01 00:00:00",
        "updateTime": "2024-01-01 00:00:00",
        "children": [
          {
            "id": 2,
            "deptName": "技术部",
            "parentId": 1,
            "orderNum": 1,
            "createTime": "2024-01-01 00:00:00",
            "updateTime": "2024-01-01 00:00:00",
            "children": []
          }
        ]
      }
    ]
  }
  ```

### 6.7 获取子部门列表
- URL: `/api/department/children/{parentId}`
- 方法: GET
- 参数:
  - parentId: 父部门ID
- 权限: `system:department:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": [
      {
        "id": 2,
        "deptName": "技术部",
        "parentId": 1,
        "orderNum": 1,
        "createTime": "2024-01-01 00:00:00",
        "updateTime": "2024-01-01 00:00:00"
      }
    ]
  }
  ```

## 7. 菜单管理接口

### 7.1 获取菜单列表
- URL: `/api/menu/list`
- 方法: GET
- 参数:
  - page: 页码，默认0
  - size: 每页大小，默认10
  - sortBy: 排序字段，默认orderNum
- 权限: `system:menu:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "content": [
        {
          "id": 1,
          "menuName": "系统管理",
          "parentId": 0,
          "orderNum": 0,
          "path": "system",
          "component": "Layout",
          "menuType": "0",
          "perms": null,
          "icon": "#"
        }
      ],
      "totalElements": 1,
      "totalPages": 1,
      "number": 0,
      "size": 10
    }
  }
  ```

### 7.2 获取菜单详情
- URL: `/api/menu/get/{id}`
- 方法: GET
- 参数:
  - id: 菜单ID
- 权限: `system:menu:query`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 1,
      "menuName": "系统管理",
      "parentId": 0,
      "orderNum": 0,
      "path": "system",
      "component": "Layout",
      "menuType": "0",
      "perms": null,
      "icon": "#"
    }
  }
  ```

### 7.3 添加菜单
- URL: `/api/menu/add`
- 方法: POST
- 参数:
  ```json
  {
    "menuName": "用户管理",
    "parentId": 1,
    "orderNum": 0,
    "path": "user",
    "component": "system/user/index",
    "menuType": "1",
    "perms": "system:user:list",
    "icon": "#"
  }
  ```
- 权限: `system:menu:add`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 2,
      "menuName": "用户管理",
      "parentId": 1,
      "orderNum": 0,
      "path": "user",
      "component": "system/user/index",
      "menuType": "1",
      "perms": "system:user:list",
      "icon": "#"
    }
  }
  ```

### 7.4 更新菜单
- URL: `/api/menu/edit`
- 方法: PUT
- 参数:
  ```json
  {
    "id": 2,
    "menuName": "用户管理",
    "parentId": 1,
    "orderNum": 0,
    "path": "user",
    "component": "system/user/index",
    "menuType": "1",
    "perms": "system:user:list",
    "icon": "#"
  }
  ```
- 权限: `system:menu:edit`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 2,
      "menuName": "用户管理",
      "parentId": 1,
      "orderNum": 0,
      "path": "user",
      "component": "system/user/index",
      "menuType": "1",
      "perms": "system:user:list",
      "icon": "#"
    }
  }
  ```

### 7.5 删除菜单
- URL: `/api/menu/delete/{id}`
- 方法: DELETE
- 参数:
  - id: 菜单ID
- 权限: `system:menu:delete`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": null
  }
  ```

### 7.6 获取菜单树形结构
- URL: `/api/menu/tree`
- 方法: GET
- 权限: `system:menu:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": [
      {
        "id": 1,
        "menuName": "系统管理",
        "parentId": 0,
        "orderNum": 0,
        "path": "system",
        "component": "Layout",
        "menuType": "0",
        "perms": null,
        "icon": "#",
        "children": [
          {
            "id": 2,
            "menuName": "用户管理",
            "parentId": 1,
            "orderNum": 0,
            "path": "user",
            "component": "system/user/index",
            "menuType": "1",
            "perms": "system:user:list",
            "icon": "#",
            "children": []
          }
        ]
      }
    ]
  }
  ```

### 7.7 获取子菜单列表
- URL: `/api/menu/children/{parentId}`
- 方法: GET
- 参数:
  - parentId: 父菜单ID
- 权限: `system:menu:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": [
      {
        "id": 2,
        "menuName": "用户管理",
        "parentId": 1,
        "orderNum": 0,
        "path": "user",
        "component": "system/user/index",
        "menuType": "1",
        "perms": "system:user:list",
        "icon": "#"
      }
    ]
  }
  ```

### 7.8 根据角色ID获取菜单列表
- URL: `/api/menu/byRole/{roleId}`
- 方法: GET
- 参数:
  - roleId: 角色ID
- 权限: `system:menu:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": [
      {
        "id": 1,
        "menuName": "系统管理",
        "parentId": 0,
        "orderNum": 0,
        "path": "system",
        "component": "Layout",
        "menuType": "0",
        "perms": null,
        "icon": "#"
      },
      {
        "id": 2,
        "menuName": "用户管理",
        "parentId": 1,
        "orderNum": 0,
        "path": "user",
        "component": "system/user/index",
        "menuType": "1",
        "perms": "system:user:list",
        "icon": "#"
      }
    ]
  }
  ```

## 8. 角色管理接口

### 8.1 获取角色列表
- URL: `/api/role/list`
- 方法: GET
- 参数:
  - page: 页码，默认0
  - size: 每页大小，默认10
  - sortBy: 排序字段，默认roleSort
- 权限: `system:role:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "content": [
        {
          "id": 1,
          "roleName": "超级管理员",
          "roleKey": "admin",
          "roleSort": 0,
          "dataScope": "1",
          "status": "0"
        }
      ],
      "totalElements": 1,
      "totalPages": 1,
      "number": 0,
      "size": 10
    }
  }
  ```

### 8.2 获取角色详情
- URL: `/api/role/get/{id}`
- 方法: GET
- 参数:
  - id: 角色ID
- 权限: `system:role:query`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 1,
      "roleName": "超级管理员",
      "roleKey": "admin",
      "roleSort": 0,
      "dataScope": "1",
      "status": "0",
      "menus": [
        {
          "id": 1,
          "menuName": "系统管理",
          "parentId": 0,
          "orderNum": 0,
          "path": "system",
          "component": "Layout",
          "menuType": "0",
          "perms": null,
          "icon": "#"
        }
      ]
    }
  }
  ```

### 8.3 添加角色
- URL: `/api/role/add`
- 方法: POST
- 参数:
  ```json
  {
    "roleName": "普通用户",
    "roleKey": "user",
    "roleSort": 1,
    "dataScope": "4",
    "status": "0",
    "menuIds": [1, 2]
  }
  ```
- 权限: `system:role:add`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 2,
      "roleName": "普通用户",
      "roleKey": "user",
      "roleSort": 1,
      "dataScope": "4",
      "status": "0"
    }
  }
  ```

### 8.4 更新角色
- URL: `/api/role/edit`
- 方法: PUT
- 参数:
  ```json
  {
    "id": 2,
    "roleName": "普通用户",
    "roleKey": "user",
    "roleSort": 1,
    "dataScope": "4",
    "status": "0",
    "menuIds": [1, 2]
  }
  ```
- 权限: `system:role:edit`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "id": 2,
      "roleName": "普通用户",
      "roleKey": "user",
      "roleSort": 1,
      "dataScope": "4",
      "status": "0"
    }
  }
  ```

### 8.5 删除角色
- URL: `/api/role/delete/{id}`
- 方法: DELETE
- 参数:
  - id: 角色ID
- 权限: `system:role:delete`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": null
  }
  ```

### 8.6 获取所有角色
- URL: `/api/role/all`
- 方法: GET
- 权限: `system:role:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": [
      {
        "id": 1,
        "roleName": "超级管理员",
        "roleKey": "admin",
        "roleSort": 0,
        "dataScope": "1",
        "status": "0"
      },
      {
        "id": 2,
        "roleName": "普通用户",
        "roleKey": "user",
        "roleSort": 1,
        "dataScope": "4",
        "status": "0"
      }
    ]
  }
  ```

### 8.7 更新角色菜单
- URL: `/api/role/updateMenus/{roleId}`
- 方法: PUT
- 参数:
  - roleId: 角色ID
  - menuIds: 菜单ID列表
- 权限: `system:role:edit`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": null
  }
  ```

## 9. 日志管理接口

### 9.1 获取系统日志列表
- URL: `/api/syslog/list`
- 方法: GET
- 参数:
  - page: 页码，默认0
  - size: 每页大小，默认10
  - sortBy: 排序字段，默认createTime
- 权限: `system:syslog:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "content": [
        {
          "id": 1,
          "userId": 1,
          "username": "admin",
          "operation": "list",
          "method": "controller.com.ai.UserController.list",
          "params": "page=0, size=10, sortBy=id",
          "ip": "127.0.0.1",
          "createTime": "2024-01-01 00:00:00"
        }
      ],
      "totalElements": 1,
      "totalPages": 1,
      "number": 0,
      "size": 10
    }
  }
  ```

### 9.2 删除系统日志
- URL: `/api/syslog/delete/{id}`
- 方法: DELETE
- 参数:
  - id: 日志ID
- 权限: `system:syslog:delete`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": null
  }
  ```

### 9.3 清空系统日志
- URL: `/api/syslog/deleteAll`
- 方法: DELETE
- 权限: `system:syslog:delete`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": null
  }
  ```

### 9.4 获取登录日志列表
- URL: `/api/loginlog/list`
- 方法: GET
- 参数:
  - page: 页码，默认0
  - size: 每页大小，默认10
  - sortBy: 排序字段，默认loginTime
- 权限: `system:loginlog:list`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": {
      "content": [
        {
          "id": 1,
          "userId": 1,
          "username": "admin",
          "ip": "127.0.0.1",
          "status": "1",
          "loginTime": "2024-01-01 00:00:00"
        }
      ],
      "totalElements": 1,
      "totalPages": 1,
      "number": 0,
      "size": 10
    }
  }
  ```

### 9.5 删除登录日志
- URL: `/api/loginlog/delete/{id}`
- 方法: DELETE
- 参数:
  - id: 日志ID
- 权限: `system:loginlog:delete`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": null
  }
  ```

### 9.6 清空登录日志
- URL: `/api/loginlog/deleteAll`
- 方法: DELETE
- 权限: `system:loginlog:delete`
- 返回值:
  ```json
  {
    "code": 200,
    "message": "操作成功",
    "data": null
  }
  ```

## 10. 权限控制

### 10.1 按钮级权限控制
- 前端根据用户的权限列表，动态渲染按钮
- 后端使用`@PreAuthorize`注解进行权限校验

### 10.2 数据权限控制
- 根据角色的数据范围配置，在查询时自动添加过滤条件
- 数据范围包括：全部数据权限、本部门及以下数据权限、本部门数据权限、仅本人数据权限

## 11. 系统配置

### 11.1 数据库配置
- 数据库类型：MySQL
- 数据库名称：ai_project
- 用户名：root
- 密码：123456

### 11.2 Redis配置
- 主机：localhost
- 端口：6379
- 密码：
- 数据库：0

### 11.3 服务器配置
- 端口：8090
- 上下文路径：/
