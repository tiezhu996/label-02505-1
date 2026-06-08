# 审计报告

## 项目信息
- **项目名称**: 实验四：用户登录与权限管理系统
- **审计时间**: 2026-02-15
- **审计状态**: ✅ PASSED

---

## 评分总览

| 维度 | 分数 | 权重 | 加权分 |
|------|------|------|--------|
| 可运行性 (ARM/AMD) | 95 | 20% | 19.0 |
| 题目适配 | 95 | 25% | 23.75 |
| 完整性 | 95 | 20% | 19.0 |
| 架构清晰度 | 92 | 15% | 13.8 |
| 工程细节 | 90 | 10% | 9.0 |
| 美观度 | 90 | 10% | 9.0 |
| **总分** | - | 100% | **93.55** |

---

## 需求覆盖率

### 用户登录功能 (100%)
- [x] 前端登录表单 (Vue 3 + Element Plus)
- [x] 后端用户名密码验证 (Spring Boot + MyBatis Plus)
- [x] JWT 令牌生成与返回 (java-jwt)
- [x] 前端 localStorage 存储

### Shiro 权限管理 (100%)
- [x] RBAC 模型 (用户-角色-权限)
- [x] 数据库表结构 (5张表)
- [x] 自定义 JwtRealm
- [x] SecurityManager 配置
- [x] SHA-256 + Salt 密码加密
- [x] 过滤器链配置

### 后端实现 (100%)
- [x] DAO/Mapper 层
- [x] Service 层
- [x] Controller 层
- [x] @RequiresAuthentication 注解
- [x] @RequiresRoles 注解
- [x] @RequiresPermissions 注解

### 前端实现 (100%)
- [x] 登录页面 (Glassmorphism 风格)
- [x] 表单验证
- [x] Axios 请求拦截器
- [x] Authorization: Bearer 请求头
- [x] 路由守卫
- [x] 权限动态渲染

---

## 技术栈验证

| 要求 | 实现 | 状态 |
|------|------|------|
| Spring Boot | 3.2.0 | ✅ |
| Apache Shiro | 1.13.0 | ✅ |
| JWT | java-jwt 4.4.0 | ✅ |
| MySQL | 8.0 | ✅ |
| Vue.js | Vue 3.4.x | ✅ |
| Maven | 3.9 | ✅ |
| Docker | Compose 3.8 | ✅ |

---

## Docker 可运行性

| 检查项 | 状态 |
|--------|------|
| 多阶段构建 | ✅ |
| ARM64/AMD64 支持 | ✅ |
| 健康检查配置 | ✅ |
| Actuator 端点 | ✅ |
| 依赖等待 (depends_on) | ✅ |

---

## 安全性检查

| 检查项 | 状态 |
|--------|------|
| 密码加密存储 | ✅ SHA-256 + Salt + 1024 iterations |
| JWT 签名 | ✅ HS256 |
| 敏感数据脱敏 | ✅ 返回时清除 password/salt |
| CORS 配置 | ✅ |
| 全局异常处理 | ✅ |

---

## 结论

**STATUS: PASSED**

项目完全符合实验四的所有要求，包括：
1. 用户登录功能完整实现
2. Shiro + JWT 集成正确
3. RBAC 权限模型完善
4. Docker 可一键启动
5. 测试账号可正常使用

建议运行 `/deploy` 进行最终部署。
