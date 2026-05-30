# 博客管理系统后端 — 项目规划文档

## 1. 项目概述

基于 Spring Boot 3.x 的博客管理系统后端，提供用户管理、博客发布、评论互动等 RESTful API 服务。

## 2. 技术栈

| 模块 | 选择 | 说明 |
|------|------|------|
| 框架 | Spring Boot 3.2+ | 最新稳定版 |
| 构建工具 | Maven | 依赖管理 |
| 语言 | Java 17 | LTS 版本 |
| 数据库 | MySQL 8.0+ | 关系型数据库 |
| ORM | Spring Data JPA + Hibernate | 自动建表 + 查询 |
| 认证授权 | Spring Security + JWT (jjwt) | 无状态 Token 认证 |
| 接口文档 | Knife4j (Swagger 增强) | 访问 `/doc.html` 调试 |
| 参数校验 | Jakarta Validation | `@Valid` + 注解 |
| 测试 | JUnit 5 + Mockito + H2 | 单元测试 + 内存数据库 |
| 密码加密 | BCryptPasswordEncoder | Spring Security 内置 |

## 3. 数据库设计

### 3.1 数据库概要

- **数据库名**: `blog_db`
- **字符集**: `utf8mb4` / `utf8mb4_unicode_ci`

### 3.2 表结构

#### users（用户表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| username | VARCHAR(50) | UNIQUE, NOT NULL | 用户名 |
| password | VARCHAR(255) | NOT NULL | BCrypt 加密密码 |
| email | VARCHAR(100) | UNIQUE, NOT NULL | 邮箱 |
| role | VARCHAR(10) | NOT NULL, DEFAULT 'USER' | USER / ADMIN |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

#### blogs（博客表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| title | VARCHAR(200) | NOT NULL | 标题 |
| content | LONGTEXT | NOT NULL | 内容（支持长文本） |
| pinned | TINYINT(1) | NOT NULL, DEFAULT 0 | 0=普通, 1=置顶 |
| user_id | BIGINT | FK → users.id, NOT NULL | 作者 |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

#### comments（评论表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| content | TEXT | NOT NULL | 评论内容 |
| user_id | BIGINT | FK → users.id, NOT NULL | 评论者 |
| blog_id | BIGINT | FK → blogs.id, NOT NULL | 所属博客 |
| created_at | DATETIME | NOT NULL | 创建时间 |

### 3.3 初始化数据

- 默认管理员账号：`admin` / `admin123`
- 默认普通用户：`zhangsan` / `123456`、`lisi` / `123456`
- 3 篇模拟博客（admin 发布 1 篇置顶 + 1 篇普通，zhangsan 发布 1 篇普通）
- 若干模拟评论

## 4. 项目结构

```
blog-system/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/blog/
│   │   │   ├── BlogApplication.java
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java      # Spring Security 配置
│   │   │   │   ├── JwtAuthFilter.java       # JWT 请求过滤器
│   │   │   │   ├── JwtUtil.java             # JWT 工具类
│   │   │   │   └── Knife4jConfig.java       # Knife4j/Swagger 配置
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java      # 认证接口
│   │   │   │   ├── BlogController.java      # 博客接口
│   │   │   │   └── CommentController.java   # 评论接口
│   │   │   ├── service/
│   │   │   │   ├── UserService.java
│   │   │   │   ├── BlogService.java
│   │   │   │   └── CommentService.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── BlogRepository.java
│   │   │   │   └── CommentRepository.java
│   │   │   ├── entity/
│   │   │   │   ├── User.java
│   │   │   │   ├── Blog.java
│   │   │   │   └── Comment.java
│   │   │   ├── dto/
│   │   │   │   ├── LoginRequest.java        # 登录请求
│   │   │   │   ├── RegisterRequest.java     # 注册请求
│   │   │   │   ├── BlogRequest.java         # 博客请求
│   │   │   │   ├── CommentRequest.java      # 评论请求
│   │   │   │   └── ApiResponse.java         # 统一响应封装
│   │   │   └── exception/
│   │   │       ├── GlobalExceptionHandler.java  # 全局异常处理
│   │   │       └── ResourceNotFoundException.java
│   │   └── resources/
│   │       ├── application.yml              # 主配置
│   │       ├── application-dev.yml          # 开发环境配置
│   │       └── data.sql                     # 初始化数据
│   └── test/
│       └── java/com/blog/
│           ├── controller/
│           │   ├── AuthControllerTest.java
│           │   ├── BlogControllerTest.java
│           │   └── CommentControllerTest.java
│           └── service/
│               ├── BlogServiceTest.java
│               └── CommentServiceTest.java
```

## 5. RESTful API 设计

### 5.1 认证模块

| 方法 | 路径 | 认证 | 说明 |
|------|------|------|------|
| POST | `/api/auth/register` | 公开 | 注册新用户 |
| POST | `/api/auth/login` | 公开 | 登录，返回 JWT token |

### 5.2 博客模块

| 方法 | 路径 | 认证 | 说明 |
|------|------|------|------|
| GET | `/api/blogs` | 公开 | 博客分页列表（置顶优先） |
| GET | `/api/blogs/{id}` | 公开 | 博客详情 + 评论 |
| POST | `/api/blogs` | LOGIN | 发布博客 |
| PUT | `/api/blogs/{id}` | LOGIN | 更新（仅作者或 Admin） |
| DELETE | `/api/blogs/{id}` | LOGIN | 删除（仅作者或 Admin） |
| PUT | `/api/blogs/{id}/pin` | ADMIN | 置顶/取消置顶 |

### 5.3 评论模块

| 方法 | 路径 | 认证 | 说明 |
|------|------|------|------|
| GET | `/api/blogs/{blogId}/comments` | 公开 | 获取博客评论列表 |
| POST | `/api/blogs/{blogId}/comments` | LOGIN | 添加评论 |
| DELETE | `/api/comments/{id}` | LOGIN | 删除（仅评论者或 Admin） |

### 5.4 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

### 5.5 错误码

| HTTP 状态码 | code | 说明 |
|:-----------:|:----:|------|
| 200 | 200 | 成功 |
| 400 | 400 | 参数错误 |
| 401 | 401 | 未登录 / Token 无效 |
| 403 | 403 | 无权限 |
| 404 | 404 | 资源不存在 |
| 500 | 500 | 服务器内部错误 |

## 6. 权限控制矩阵

| 操作 | 游客 | 普通用户 | 管理员 |
|------|:----:|:--------:|:------:|
| 注册 / 登录 | ✅ | — | — |
| 查看博客列表 | ✅ | ✅ | ✅ |
| 查看博客详情 | ✅ | ✅ | ✅ |
| 发布博客 | ❌ | ✅ | ✅ |
| 编辑自己的博客 | ❌ | ✅ | ✅ |
| 编辑任何博客 | ❌ | ❌ | ✅ |
| 删除自己的博客 | ❌ | ✅ | ✅ |
| 删除任何博客 | ❌ | ❌ | ✅ |
| 置顶 / 取消置顶 | ❌ | ❌ | ✅ |
| 添加评论 | ❌ | ✅ | ✅ |
| 删除自己的评论 | ❌ | ✅ | ✅ |
| 删除任何评论 | ❌ | ❌ | ✅ |

## 7. 认证与授权流程

```
请求 → JwtAuthFilter
  ├─ 无 Token → 放行（公开接口可访问）
  └─ 有 Token → 解析 JWT → 校验签名/过期
       ├─ 无效 → 返回 401
       └─ 有效 → 设置 SecurityContext（userId + role）
                  → Controller 处理 → Service 层做细粒度权限检查
```

- JWT 载荷：`{ userId, username, role, exp }`
- Token 有效期：24 小时
- 密码存储：BCrypt（强度 10）

## 8. 单元测试策略

### 8.1 测试范围

| 测试类 | 测试内容 | 说明 |
|--------|----------|------|
| AuthControllerTest | 注册 / 登录 | 正常流程 + 异常（用户名重复等） |
| BlogControllerTest | CRUD + 权限 | 各角色对博客的操作权限验证 |
| CommentControllerTest | CRUD + 权限 | 各角色对评论的操作权限验证 |
| BlogServiceTest | 业务逻辑 | 置顶排序、权限判断等核心逻辑 |
| CommentServiceTest | 业务逻辑 | 评论归属校验等 |

### 8.2 测试方法

- 使用 **H2 内存数据库** 替代 MySQL 运行测试
- 使用 `@WebMvcTest` + `@MockBean` 测试 Controller 层
- 使用 `@SpringBootTest` + `@AutoConfigureMockMvc` 做集成测试
- JWT 验证通过 Mock 用户模拟

## 9. 环境配置

### application.yml 概要

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/blog_db?useUnicode=true&characterEncoding=utf8mb4
    username: root
    password: your_password
  jpa:
    hibernate:
      ddl-auto: update    # 自动建表
    show-sql: true

knife4j:
  enable: true

jwt:
  secret: your-secret-key-base64
  expiration: 86400000    # 24h
```

## 10. 开发步骤

1. **创建 Maven 项目** + 编写 `pom.xml`
2. **配置层** — `application.yml`、Security、JWT、Knife4j
3. **实体层** — User / Blog / Comment + Repository
4. **DTO 层** — 请求/响应封装 + `ApiResponse` 统一格式
5. **业务层** — UserService / BlogService / CommentService
6. **控制层** — AuthController / BlogController / CommentController
7. **异常处理** — GlobalExceptionHandler
8. **初始化数据** — `data.sql` + 默认账号
9. **单元测试** — Controller + Service 测试
10. **验证** — 启动应用，访问 `http://localhost:8080/doc.html` 调试
