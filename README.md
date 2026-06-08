# 实验四：用户登录与权限管理系统

## 1. How to Run

```bash
docker compose up --build -d
```

## 2. Services

| 服务 | 访问地址 | 说明 |
|------|----------|------|
| 前端界面 | http://localhost:8084 | Vue 3 用户登录与管理界面 |
| 后端 API | http://localhost:8082 | Spring Boot REST API |
| 健康检查 | http://localhost:8082/actuator/health | 后端健康状态 |
| 数据库 | localhost:8083 | MySQL 8.0 (user: labuser / labpass123) |

## 3. 测试账号

| 角色 | 用户名 | 密码 | 权限说明 |
|------|--------|------|----------|
| 管理员 | admin | admin123 | 全部权限：查看、创建、更新、删除用户 |
| 普通用户 | user | user123 | 仅查看权限：只能查看用户列表 |

## 4. 题目内容

实验四：实现用户登录与权限管理

一、目标
1. 实现用户登录功能：
   - 设计并实现一个用户友好的前端登录表单
   - 后端接收前端发送的用户名和密码，通过数据库验证用户身份
   - 验证成功后，生成并返回安全的认证令牌（如JWT），前端存储该令牌用于后续请求的身份验证

2. 使用Shiro实现用户权限管理：
   - 明确用户角色和权限模型，并在数据库中创建相应的表结构
   - 配置Shiro以支持基于角色的访问控制（RBAC）
   - 实现用户认证流程，包括密码的加密存储和验证
   - 实现用户授权流程，确保用户只能访问其被授权的资源

---

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.2.0 |
| 安全框架 | Apache Shiro | 1.13.0 |
| 令牌认证 | JWT (java-jwt) | 4.4.0 |
| ORM 框架 | MyBatis Plus | 3.5.5 |
| 数据库 | MySQL | 8.0 |
| 前端框架 | Vue 3 | 3.4.x |
| UI 组件库 | Element Plus | 2.5.x |
| 构建工具 | Vite | 5.0.x |
| 容器化 | Docker Compose | 3.8 |

## Mock 策略

本项目不依赖任何外部 API，所有功能均在本地 Docker 容器中运行：

| 依赖项 | Mock 方式 |
|--------|-----------|
| MySQL 数据库 | Docker 容器化，使用官方 mysql:8.0 镜像 |
| 测试用户数据 | 后端 DataInitializer 自动创建，确保密码正确加密 |
| 角色权限数据 | SQL 初始化脚本自动插入 |

## 与题目要求的偏差说明

| 题目要求 | 实际实现 | 说明 |
|----------|----------|------|
| HTML/CSS/JS 或 Vue/React | Vue 3 + Element Plus | 选择 Vue 3 作为前端框架，符合可选项 |
| MySQL 或 PostgreSQL | MySQL 8.0 | 选择 MySQL 作为数据库 |
| 权限表（可选） | 已实现 | 完整实现了权限表及角色权限关联 |

## 项目结构

```
label-02505/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/lab/auth/
│   │   ├── config/            # Shiro、CORS、MyBatis 配置
│   │   ├── controller/        # REST 控制器
│   │   ├── entity/            # JPA 实体类
│   │   ├── mapper/            # MyBatis Mapper
│   │   ├── service/           # 业务逻辑层
│   │   ├── shiro/             # Shiro 相关类
│   │   └── util/              # 工具类
│   └── Dockerfile
├── frontend-user/              # Vue 3 前端
│   ├── src/
│   │   ├── api/               # Axios 请求封装
│   │   ├── router/            # Vue Router
│   │   ├── stores/            # Pinia 状态管理
│   │   └── views/             # 页面组件
│   └── Dockerfile
├── mysql/init/                 # 数据库初始化脚本
├── docs/                       # 项目文档
└── docker-compose.yml
```

## API 接口列表

### 认证接口 (公开)

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/login | 用户登录，返回 JWT |
| POST | /api/auth/logout | 用户登出 |
| GET | /api/auth/info | 获取当前用户信息 |

### 用户管理接口 (需认证)

| 方法 | 路径 | 所需权限 |
|------|------|----------|
| GET | /api/user/list | user:view |
| POST | /api/user | user:create |
| PUT | /api/user/{id} | user:update |
| DELETE | /api/user/{id} | user:delete + ADMIN 角色 |

## 数据库表结构

- `sys_user` - 用户表 (id, username, password, salt, nickname, email, status)
- `sys_role` - 角色表 (id, role_name, role_desc)
- `sys_permission` - 权限表 (id, perm_name, perm_desc)
- `sys_user_role` - 用户角色关联表
- `sys_role_permission` - 角色权限关联表
