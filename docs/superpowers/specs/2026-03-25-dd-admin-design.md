# DD-Admin 系统设计文档

## 概述

DD-Admin 是一个后台管理系统，包含 Spring Boot API 服务和 Vue3 后管前端，部署在 Render 免费层。

## 项目结构

```
dongdong/
├── server/
│   └── dd-admin/            # Spring Boot 3 后管 API
└── web/
    └── dd-admin-web/        # Vite + Vue3 + Element Plus 后管前端
```

## 技术选型

| 层         | 技术                                      |
| ---------- | ----------------------------------------- |
| 后端框架   | Spring Boot 3 + Java 17                   |
| 安全       | Spring Security + JWT                     |
| ORM        | Spring Data JPA                           |
| 数据库     | Neon 免费 PostgreSQL                      |
| 前端框架   | Vue 3 + Vite                              |
| UI 组件库  | Element Plus                              |
| 状态管理   | Pinia                                     |
| 路由       | Vue Router 4                              |
| HTTP 客户端| Axios                                     |
| 构建工具   | Maven (server) / npm (web)                |

## 后端设计（dd-admin）

### 模块划分

```
dd-admin/
├── src/main/java/com/dd/admin/
│   ├── DdAdminApplication.java
│   ├── common/              # 通用：响应格式、异常处理、工具类
│   ├── config/              # 配置：Security、JWT、CORS
│   ├── entity/              # 实体：User、Role
│   ├── repository/          # JPA Repository
│   ├── service/             # 业务逻辑
│   ├── controller/          # REST 接口
│   └── dto/                 # 请求/响应 DTO
└── src/main/resources/
    └── application.yml
```

### 数据模型

#### User 表
| 字段         | 类型         | 说明       |
| ------------ | ------------ | ---------- |
| id           | BIGINT PK    | 主键       |
| username     | VARCHAR(50)  | 用户名，唯一 |
| password     | VARCHAR(255) | BCrypt 加密 |
| nickname     | VARCHAR(50)  | 昵称       |
| email        | VARCHAR(100) | 邮箱       |
| enabled      | BOOLEAN      | 是否启用   |
| created_at   | TIMESTAMP    | 创建时间   |
| updated_at   | TIMESTAMP    | 更新时间   |

#### Role 表
| 字段        | 类型         | 说明         |
| ----------- | ------------ | ------------ |
| id          | BIGINT PK    | 主键         |
| name        | VARCHAR(50)  | 角色名，唯一 |
| description | VARCHAR(200) | 角色描述     |
| created_at  | TIMESTAMP    | 创建时间     |
| updated_at  | TIMESTAMP    | 更新时间     |

#### User_Role 关联表
| 字段    | 类型   | 说明   |
| ------- | ------ | ------ |
| user_id | BIGINT | 用户ID |
| role_id | BIGINT | 角色ID |

> 联合主键 `PRIMARY KEY (user_id, role_id)`

### API 接口

#### 认证
| 方法 | 路径              | 说明   | 权限   |
| ---- | ----------------- | ------ | ------ |
| POST | /api/auth/login   | 登录   | 公开   |
| POST | /api/auth/register| 注册   | 公开（仅开发阶段，生产可关闭） |
| GET  | /api/auth/me      | 当前用户| 登录  |

#### 用户管理
| 方法   | 路径              | 说明       | 权限  |
| ------ | ----------------- | ---------- | ----- |
| GET    | /api/users        | 用户列表（分页：page/size） | ADMIN |
| GET    | /api/users/{id}   | 用户详情   | ADMIN |
| POST   | /api/users        | 创建用户   | ADMIN |
| PUT    | /api/users/{id}   | 更新用户   | ADMIN |
| DELETE | /api/users/{id}   | 删除用户   | ADMIN |

#### 角色管理
| 方法   | 路径              | 说明       | 权限  |
| ------ | ----------------- | ---------- | ----- |
| GET    | /api/roles        | 角色列表   | ADMIN |
| POST   | /api/roles        | 创建角色   | ADMIN |
| PUT    | /api/roles/{id}   | 更新角色   | ADMIN |
| DELETE | /api/roles/{id}   | 删除角色   | ADMIN |

### 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### JWT 方案
- 登录成功返回 access_token
- Token 有效期 24 小时
- 请求头携带：`Authorization: Bearer <token>`
- Spring Security Filter 链中校验

### 默认数据
- 启动时自动初始化 ADMIN 和 USER 两个角色
- 自动创建 admin 管理员账号，密码从环境变量 `ADMIN_DEFAULT_PASSWORD` 读取（默认 admin123）

### JPA DDL 策略
- `spring.jpa.hibernate.ddl-auto=update`（MVP 阶段自动建表）
- 后续可迁移到 Flyway

### Render 免费层限制
- 免费 Web Service 15 分钟无流量自动休眠，冷启动约 30-60 秒
- 开启 `spring.main.lazy-initialization=true` 加速启动

## 前端设计（dd-admin-web）

### 目录结构

```
dd-admin-web/
├── src/
│   ├── api/                # 接口请求封装
│   ├── assets/             # 静态资源
│   ├── components/         # 公共组件
│   ├── layouts/            # 布局组件（侧边栏+头部）
│   ├── router/             # 路由配置
│   ├── stores/             # Pinia 状态管理
│   ├── utils/              # 工具（axios 封装、token 管理）
│   ├── views/              # 页面
│   │   ├── login/          # 登录页
│   │   ├── dashboard/      # 首页仪表盘
│   │   ├── user/           # 用户管理
│   │   └── role/           # 角色管理
│   ├── App.vue
│   └── main.js
├── index.html
├── vite.config.js
└── package.json
```

### 页面清单
1. **登录页** — 用户名密码登录
2. **Dashboard** — 简单欢迎页 + 用户/角色统计
3. **用户管理** — 表格列表、搜索、新增/编辑弹窗、删除确认、角色分配
4. **角色管理** — 表格列表、新增/编辑弹窗、删除确认

### 布局
- 左侧菜单栏 + 顶部导航栏 + 内容区
- Element Plus 标准后台布局

### 路由守卫
- 未登录跳转登录页
- Token 过期自动跳转登录页
- ADMIN 角色才能访问管理页面

## 部署方案（Render）

### dd-admin（Web Service - 免费）
- **构建命令**：`cd server/dd-admin && ./mvnw package -DskipTests`
- **启动命令**：`java -jar server/dd-admin/target/dd-admin.jar`（Maven 中配置固定 jar 名）
- **环境变量**：
  - `SPRING_DATASOURCE_URL` — Neon PostgreSQL 连接串
  - `SPRING_DATASOURCE_USERNAME` — 数据库用户名
  - `SPRING_DATASOURCE_PASSWORD` — 数据库密码
  - `JWT_SECRET` — JWT 签名密钥

### dd-admin-web（Static Site - 免费）
- **构建命令**：`cd web/dd-admin-web && npm install && npm run build`
- **发布目录**：`web/dd-admin-web/dist`
- **环境变量**：
  - `VITE_API_BASE_URL` — 后端 API 地址

### CORS 配置
- 后端允许前端 Static Site 域名的跨域请求
