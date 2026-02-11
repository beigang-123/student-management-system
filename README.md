# Student Management System

> 基于 Spring Boot 3.2.0 和 Vue 3 的学生信息管理系统

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.x-brightgreen.svg)](https://vuejs.org/)
[![Java](https://img.shields.io/badge/Java-19-orange.svg)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 项目简介

学生管理系统是一个前后端分离的全栈应用，为学校、培训机构等教育场景提供便捷的学生信息管理解决方案。系统采用 RESTful API 设计风格，实现了学生信息的完整生命周期管理。

### 核心特性

- 用户认证与授权（JWT + Spring Security）
- 角色权限控制（管理员、教师、学生）
- 学生信息管理（CRUD、批量操作）
- 成绩管理（统计分析、Excel导出）
- 班级管理
- 用户管理
- 数据导出功能（Excel/Word格式）
- 多环境配置支持
- Docker 容器化部署

## 技术栈

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 19 | 开发语言 |
| Spring Boot | 3.2.0 | 应用框架 |
| Spring Data JPA | 3.2.0 | 数据持久化 |
| Spring Security | - | 安全框架 |
| Hibernate | 6.x | ORM 框架 |
| MySQL | 8.0+ | 关系型数据库 |
| JWT | 0.11.5 | 身份认证 |
| Lombok | Latest | 简化 Java 代码 |
| Apache POI | 5.2.5 | Word 文档导出 |
| Maven | 3.6+ | 项目构建工具 |

### 前端

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.x | 前端框架 |
| Vite | Latest | 构建工具 |
| Font Awesome | Latest | 图标库 |
| Axios | Latest | HTTP 客户端 |

## 快速开始

### 环境要求

- **JDK:** 19 或更高版本
- **Maven:** 3.6+
- **MySQL:** 8.0+
- **Node.js:** 16+ (前端开发)

### 数据库配置

1. 创建数据库：

```sql
CREATE DATABASE IF NOT EXISTS student_management
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

2. 配置数据库连接，编辑 [`src/main/resources/application.yml`](src/main/resources/application.yml)：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/student_management
    username: root
    password: your_password
```

### 后端启动

```bash
# 方式一：Maven 运行
mvn spring-boot:run

# 方式二：打包后运行
mvn clean package
java -jar target/Student-Management-System-1.0.0.jar

# 方式三：IDE 运行
# 运行 StudentManagementSystemApplication 主类
```

后端服务启动于 `http://localhost:8080`

### 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 开发模式运行
npm run dev

# 生产环境打包
npm run build
```

前端服务启动于 `http://localhost:5173`

## 项目结构

```
Student-Management-System/
├── src/
│   └── main/
│       ├── java/com/example/sms/
│       │   ├── StudentManagementSystemApplication.java  # 主启动类
│       │   ├── common/
│       │   │   └── Result.java                          # 统一响应结果
│       │   ├── controller/
│       │   │   └── StudentController.java               # 学生控制器
│       │   ├── entity/
│       │   │   └── Student.java                         # 学生实体
│       │   ├── exception/
│       │   │   ├── BusinessException.java               # 业务异常
│       │   │   └── GlobalExceptionHandler.java          # 全局异常处理
│       │   ├── repository/
│       │   │   └── StudentRepository.java               # 数据访问层
│       │   └── service/
│       │       └── StudentService.java                  # 业务逻辑层
│       └── resources/
│           └── application.yml                          # 应用配置
├── frontend/                                           # 前端项目
├── pom.xml                                             # Maven 配置
├── 功能文档.md                                         # 功能文档
├── 开发文档.md                                         # 开发文档
└── API接口文档.md                                      # API 文档
```

## 功能模块

### 学生信息管理

- 创建学生信息
- 查询学生（支持按 ID、学号、姓名、专业、班级查询）
- 更新学生信息
- 删除学生（单个/批量）

### 数据验证

- 学号唯一性校验
- 邮箱格式验证
- 手机号格式验证
- 必填字段验证

### 系统特性

- 统一响应格式
- 全局异常处理
- 事务管理
- 自动时间戳
- 跨域支持

## API 文档

详细的 API 接口文档请参阅 [API接口文档.md](API接口文档.md)

### 主要接口示例

```bash
# 查询所有学生
GET http://localhost:8080/api/students

# 创建学生
POST http://localhost:8080/api/students
Content-Type: application/json

{
  "studentNumber": "2024001",
  "name": "张三",
  "gender": "男",
  "age": 20,
  "major": "计算机科学与技术",
  "className": "计科2401",
  "email": "zhangsan@example.com",
  "phone": "13800138000"
}

# 按学号查询
GET http://localhost:8080/api/students/number/2024001

# 更新学生
PUT http://localhost:8080/api/students/{id}

# 删除学生
DELETE http://localhost:8080/api/students/{id}
```

## 数据模型

### 学生实体 (Student)

| 字段名 | 类型 | 必填 | 唯一 | 说明 |
|--------|------|------|------|------|
| id | Long | 是 | 是 | 主键 ID |
| studentNumber | String | 是 | 是 | 学号 |
| name | String | 是 | 否 | 姓名 |
| gender | String | 否 | 否 | 性别 |
| age | Integer | 否 | 否 | 年龄 |
| major | String | 否 | 否 | 专业 |
| className | String | 否 | 否 | 班级 |
| email | String | 否 | 否 | 邮箱 |
| phone | String | 否 | 否 | 手机号 |
| address | String | 否 | 否 | 地址 |
| createTime | LocalDateTime | 是 | 否 | 创建时间 |
| updateTime | LocalDateTime | 是 | 否 | 更新时间 |

## 适用场景

- 中小学学生信息管理
- 培训机构学员管理
- 大学院系学生档案管理
- 在线教育平台用户管理

## 部署方式

### Docker 部署（推荐）

使用 Docker Compose 一键启动全部服务：

```bash
# 启动所有服务（MySQL + 后端 + 前端）
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 停止所有服务
docker-compose down
```

访问地址：
- 前端：http://localhost:5173
- 后端：http://localhost:8080
- 数据库：localhost:3306

### 传统部署

详见上方「快速开始」部分。

## 未来规划

- [ ] 课程管理模块
- [ ] 考勤管理模块
- [ ] 数据导入功能（Excel批量导入）
- [ ] Redis 缓存集成
- [ ] 分页查询优化
- [ ] Swagger 接口文档
- [ ] 消息通知功能
- [ ] 数据统计报表

## 常见问题

### 数据库连接失败

1. 检查 MySQL 服务是否启动
2. 验证数据库用户名和密码
3. 确认数据库已创建

### 端口被占用

修改 [`application.yml`](src/main/resources/application.yml) 中的端口配置：

```yaml
server:
  port: 8081
```

### 跨域问题

确保 Controller 添加了 `@CrossOrigin` 注解，或配置全局 CORS 过滤器。

## 文档

- [功能文档.md](功能文档.md) - 详细的功能说明
- [开发文档.md](开发文档.md) - 开发指南
- [API接口文档.md](API接口文档.md) - API 接口文档

## 许可证

本项目采用 [MIT License](LICENSE) 开源协议。

## 联系方式

如有问题或建议，欢迎提交 Issue 或 Pull Request。

---

**版本:** v1.0.0
