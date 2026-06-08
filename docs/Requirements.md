# 需求规格说明书

## 项目名称
实验四：用户登录与权限管理系统

## 版本
v1.0 | 2026-02-15

---

## 1. 项目概述

### 1.1 目标
构建一个完整的用户认证与授权系统，实现：
- 用户登录功能（前端表单 + 后端验证 + JWT 令牌）
- 基于 Shiro 的 RBAC 权限管理

### 1.2 技术栈

| 层级 | 技术选型 |
|------|----------|
| 后端框架 | Spring Boot 3.x |
| 安全框架 | Apache Shiro + JWT |
| 数据库 | MySQL 8.0 |
| 前端框架 | Vue 3 + Vite |
| 容器化 | Docker + Docker Compose |

---

## 2. 功能需求

### 2.1 用户登录功能

#### FR-001: 登录表单
- **描述**: 提供用户友好的登录界面
- **输入**: 用户名、密码
- **验证**: 
  - 用户名非空，长度 3-20 字符
  - 密码非空，长度 6-20 字符
- **交互**: 错误提示、加载状态

#### FR-002: 身份验证
- **描述**: 后端验证用户身份
- **流程**:
  1. 接收用户名和密码
  2. 查询数据库验证用户存在性
  3. 使用 SHA-256 + Salt 验证密码
  4. 验证成功返回 JWT 令牌
- **响应**: 
  - 成功: `{ code: 200, token: "xxx", user: {...} }`
  - 失败: `{ code: 401, message: "用户名或密码错误" }`

#### FR-003: JWT 令牌管理
- **生成**: 登录成功后生成 JWT
- **内容**: 用户ID、用户名、角色、过期时间
- **有效期**: 24 小时
- **存储**: 前端存储于 localStorage
- **使用**: 请求头 `Authorization: Bearer <token>`

### 2.2 权限管理功能

#### FR-004: RBAC 模型
- **角色定义**:
  - `ADMIN`: 管理员，拥有全部权限
  - `USER`: 普通用户，拥有基本权限
- **权限定义**:
  - `user:view` - 查看用户列表
  - `user:create` - 创建用户
  - `user:update` - 更新用户
  - `user:delete` - 删除用户

#### FR-005: Shiro 集成
- **Realm**: 自定义 Realm 连接数据库
- **认证流程**: 
  1. 提取 JWT 令牌
  2. 验证令牌有效性
  3. 加载用户权限信息
- **授权流程**:
  1. 检查用户角色
  2. 检查用户权限
  3. 允许/拒绝访问

#### FR-006: 访问控制
- **公开接口**: `/api/auth/login`, `/api/auth/register`
- **认证接口**: `/api/user/**` 需要登录
- **授权接口**: 
  - `GET /api/user/list` - 需要 `user:view`
  - `POST /api/user` - 需要 `user:create`
  - `DELETE /api/user/{id}` - 需要 `user:delete` 且角色为 ADMIN

---

## 3. 数据库设计

### 3.1 用户表 (sys_user)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 用户ID |
| username | VARCHAR(50) | 用户名（唯一） |
| password | VARCHAR(100) | 密码（SHA-256加密） |
| salt | VARCHAR(50) | 密码盐值 |
| nickname | VARCHAR(50) | 昵称 |
| email | VARCHAR(100) | 邮箱 |
| status | TINYINT | 状态: 0禁用 1启用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### 3.2 角色表 (sys_role)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 角色ID |
| role_name | VARCHAR(50) | 角色标识 |
| role_desc | VARCHAR(100) | 角色描述 |
| create_time | DATETIME | 创建时间 |

### 3.3 权限表 (sys_permission)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 权限ID |
| perm_name | VARCHAR(50) | 权限标识 |
| perm_desc | VARCHAR(100) | 权限描述 |
| create_time | DATETIME | 创建时间 |

### 3.4 用户角色关联表 (sys_user_role)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| user_id | BIGINT FK | 用户ID |
| role_id | BIGINT FK | 角色ID |

### 3.5 角色权限关联表 (sys_role_permission)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| role_id | BIGINT FK | 角色ID |
| perm_id | BIGINT FK | 权限ID |

---

## 4. API 设计

### 4.1 认证接口

```
POST /api/auth/login
Request: { "username": "admin", "password": "123456" }
Response: { "code": 200, "data": { "token": "xxx", "user": {...} } }

POST /api/auth/logout
Headers: Authorization: Bearer <token>
Response: { "code": 200, "message": "登出成功" }

GET /api/auth/info
Headers: Authorization: Bearer <token>
Response: { "code": 200, "data": { "user": {...}, "roles": [...], "permissions": [...] } }
```

### 4.2 用户管理接口

```
GET /api/user/list
权限: user:view
Response: { "code": 200, "data": [...] }

POST /api/user
权限: user:create
Request: { "username": "xxx", "password": "xxx", "roleIds": [...] }
Response: { "code": 200, "data": {...} }

PUT /api/user/{id}
权限: user:update
Request: { "nickname": "xxx", "email": "xxx" }
Response: { "code": 200, "data": {...} }

DELETE /api/user/{id}
权限: user:delete, 角色: ADMIN
Response: { "code": 200, "message": "删除成功" }
```

---

## 5. 前端页面

### 5.1 页面列表
| 页面 | 路由 | 权限 |
|------|------|------|
| 登录页 | /login | 公开 |
| 首页/仪表盘 | / | 需登录 |
| 用户管理 | /user | user:view |

### 5.2 UI 要求
- 现代简洁风格
- 响应式布局
- 表单验证提示
- 加载状态反馈
- 权限不足提示

---

## 6. 测试账号

| 角色 | 用户名 | 密码 | 权限 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 全部权限 |
| 普通用户 | user | user123 | user:view |

---

## 7. 非功能需求

### 7.1 安全性
- 密码使用 SHA-256 + 随机盐值加密
- JWT 使用 HS256 签名
- 敏感接口需要权限验证

### 7.2 部署
- Docker Compose 一键启动
- 支持 ARM64/AMD64 架构
- 前后端分离部署

---

## 8. 验收标准

- [ ] 登录功能正常工作
- [ ] JWT 令牌生成和验证正确
- [ ] 权限控制生效（无权限返回 403）
- [ ] Docker Compose 一键启动成功
- [ ] 测试账号可正常使用

---

## 状态
**FROZEN** - 需求已冻结

## 下一步
输入 `/build` 开始实现
