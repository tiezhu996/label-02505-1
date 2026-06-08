# 项目路线图

## 项目名称
实验四：用户登录与权限管理系统

## 里程碑

### M1: 基础架构 ✅
- [x] 项目目录结构
- [x] Docker Compose 配置
- [x] 数据库初始化脚本

### M2: 后端核心
- [x] Spring Boot 项目搭建
- [x] MyBatis Plus 集成
- [x] Shiro + JWT 配置
- [x] 用户认证接口
- [x] 权限控制接口

### M3: 前端实现
- [x] Vue 3 项目搭建
- [x] 登录页面
- [x] 用户管理页面
- [x] 路由守卫

### M4: 集成测试
- [x] Docker 一键启动
- [x] 功能验证

## 技术架构

```
┌─────────────────────────────────────────────────────────┐
│                     Docker Compose                       │
├─────────────────┬─────────────────┬─────────────────────┤
│   frontend-user │     backend     │       mysql         │
│    (Vue 3)      │ (Spring Boot)   │     (MySQL 8)       │
│    Port: 5173   │   Port: 8080    │    Port: 3306       │
├─────────────────┴─────────────────┴─────────────────────┤
│                    Network: lab-network                  │
└─────────────────────────────────────────────────────────┘
```

## 目录结构

```
label-02505/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/lab/auth/
│   │   ├── config/            # 配置类
│   │   ├── controller/        # 控制器
│   │   ├── entity/            # 实体类
│   │   ├── mapper/            # MyBatis Mapper
│   │   ├── service/           # 业务逻辑
│   │   ├── shiro/             # Shiro 配置
│   │   └── util/              # 工具类
│   └── src/main/resources/
│       └── application.yml
├── frontend-user/              # Vue 3 前端
│   ├── src/
│   │   ├── api/               # API 请求
│   │   ├── components/        # 组件
│   │   ├── router/            # 路由
│   │   ├── stores/            # Pinia 状态
│   │   └── views/             # 页面
│   └── vite.config.js
├── mysql/
│   └── init/                  # 数据库初始化脚本
├── docs/
│   ├── Requirements.md
│   ├── Roadmap.md
│   └── DesignSpec.md
└── docker-compose.yml
```
