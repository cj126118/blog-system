# 博客管理系统 — 开发进度记录

> 最后更新: 2026-05-26

## ✅ 已完成

### 主源码（27 个文件，全部编译通过 ✅）

| 模块 | 文件 | 说明 |
|------|------|------|
| 启动类 | `BlogApplication.java` | Spring Boot 主入口 |
| 配置层 | `SecurityConfig.java` | Spring Security + JWT 无状态配置 |
| | `JwtAuthFilter.java` | JWT Token 校验过滤器 |
| | `JwtUtil.java` | JWT 生成/解析工具类 |
| | `Knife4jConfig.java` | Swagger 文档配置（`/doc.html`） |
| | `DataInitializer.java` | 启动时自动创建默认账号 + 模拟数据 |
| 实体层 | `User.java` | 用户实体（含角色枚举 USER/ADMIN） |
| | `Blog.java` | 博客实体（含置顶标志 + 评论列表） |
| | `Comment.java` | 评论实体 |
| Repository | `UserRepository.java` | 用户数据访问 |
| | `BlogRepository.java` | 博客数据访问（含置顶优先排序） |
| | `CommentRepository.java` | 评论数据访问 |
| DTO | `ApiResponse.java` | 统一响应 `{code, message, data}` |
| | `LoginRequest.java` / `RegisterRequest.java` | 登录/注册请求 |
| | `LoginResponse.java` | 登录响应（含 JWT token） |
| | `BlogRequest.java` / `CommentRequest.java` | 博客/评论请求 |
| Service | `UserService.java` | 注册 + 登录 + JWT 颁发 |
| | `BlogService.java` | CRUD + 置顶 + 权限校验 |
| | `CommentService.java` | CRUD + 权限校验 |
| Controller | `AuthController.java` | `/api/auth/register` + `/api/auth/login` |
| | `BlogController.java` | 博客增删改查 + 置顶 |
| | `CommentController.java` | 评论增删 |
| 异常处理 | `GlobalExceptionHandler.java` | 全局异常统一返回 `ApiResponse` |
| | `BusinessException.java` / `ResourceNotFoundException.java` | 自定义异常 |
| 资源 | `application.yml` / `application-dev.yml` | 配置（MySQL + JWT + Knife4j） |
| 规划 | `PROJECT_PLAN.md` | 完整项目规划文档 |

### 默认账号（由 DataInitializer 自动创建）

| 用户名 | 密码 | 角色 |
|--------|------|------|
| `admin` | `admin123` | ADMIN（管理员） |
| `zhangsan` | `123456` | USER（普通用户） |
| `lisi` | `123456` | USER（普通用户） |

### 技术栈

- Spring Boot **2.7.18** + Java **8**
- MySQL + JPA (Hibernate)
- Spring Security + JWT (jjwt 0.9.1)
- Knife4j 3.0.3（Swagger 增强，访问 `/doc.html`）
- Lombok
- JUnit 5 + Mockito + H2（测试）

## 🔄 当前状态

### 测试进展

| 测试类 | 状态 | 通过数 |
|--------|:----:|:------:|
| `AuthControllerTest.java` | ✅ 通过 | 5/5 |
| `BlogControllerTest.java` | ✅ 通过 | 8/8 |
| `CommentControllerTest.java` | ✅ 通过 | 4/4 |
| `BlogServiceTest.java` | ✅ 通过 | 9/9 |
| `CommentServiceTest.java` | ✅ 通过 | 6/6 |
| **总计** | **✅ 全部通过** | **32/32** |

### 🔧 剩余工作

1. **启动验证** — 配置好本地 MySQL 后启动项目，访问 `http://localhost:8080/doc.html` 调试接口。

### 已修复问题

1. **Controller Authentication 注入问题** — 将 `Authentication` 方法参数改为从 `SecurityContextHolder.getContext().getAuthentication()` 获取，避免 `@WebMvcTest(addFilters = false)` 下 Spring 不注入参数导致的 NPE。
2. **测试 SecurityContext 传递** — 通过 `@BeforeEach` + `SecurityContextHolder.setAuthentication()` 直接设置认证上下文，替代 `with(authentication(...))`。
3. **Knife4j + Spring Boot 2.7.x 兼容** — `application-test.yml` 添加 `spring.mvc.pathmatch.matching-strategy: ant_path_matcher`。
4. **DataInitializer 测试冲突** — 添加 `@Profile("!test")` 使数据初始化跳过测试环境。
5. **Service 测试删数据顺序** — 先删 comments → blogs → users，避免外键约束冲突。

## 📁 项目结构

```
blog-system/
├── pom.xml
├── PROJECT_PLAN.md          # 规划文档
├── PROGRESS.md              # 本文件（进度跟踪）
├── src/main/java/com/blog/
│   ├── BlogApplication.java
│   ├── config/     (5 files)
│   ├── controller/ (3 files)
│   ├── service/    (3 files)
│   ├── repository/ (3 files)
│   ├── entity/     (3 files)
│   ├── dto/        (6 files)
│   └── exception/  (3 files)
├── src/main/resources/
│   ├── application.yml
│   └── application-dev.yml
└── src/test/
    ├── java/com/blog/
    │   ├── controller/ (3 files)
    │   └── service/    (2 files)
    └── resources/
        └── application-test.yml
```
