# 学生管理系统 API 接口文档

## 基础信息

- **Base URL**: `http://localhost:8080`
- **API 前缀**: `/api/students`
- **数据格式**: JSON
- **字符编码**: UTF-8

## 统一响应格式

所有接口均返回以下格式的 JSON 数据:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

**响应字段说明:**
- `code`: 状态码 (200: 成功, 400: 参数错误, 500: 服务器错误)
- `message`: 提示信息
- `data`: 返回的数据

## 学生实体结构

```json
{
  "id": 1,
  "studentNumber": "2024001",
  "name": "张三",
  "gender": "男",
  "age": 20,
  "major": "计算机科学与技术",
  "className": "软件1班",
  "email": "zhangsan@example.com",
  "phone": "13800138000",
  "address": "北京市海淀区",
  "createTime": "2024-01-01T10:00:00",
  "updateTime": "2024-01-01T10:00:00"
}
```

**字段说明:**
- `id`: 学生ID (自动生成)
- `studentNumber`: 学号 (必填, 唯一)
- `name`: 姓名 (必填)
- `gender`: 性别
- `age`: 年龄
- `major`: 专业
- `className`: 班级
- `email`: 邮箱 (需符合邮箱格式)
- `phone`: 手机号 (需符合手机号格式)
- `address`: 地址
- `createTime`: 创建时间 (自动生成)
- `updateTime`: 更新时间 (自动更新)

---

## API 接口列表

### 1. 创建学生

**接口地址:** `POST /api/students`

**请求示例:**
```json
{
  "studentNumber": "2024001",
  "name": "张三",
  "gender": "男",
  "age": 20,
  "major": "计算机科学与技术",
  "className": "软件1班",
  "email": "zhangsan@example.com",
  "phone": "13800138000",
  "address": "北京市海淀区"
}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "学生创建成功",
  "data": {
    "id": 1,
    "studentNumber": "2024001",
    "name": "张三",
    "gender": "男",
    "age": 20,
    "major": "计算机科学与技术",
    "className": "软件1班",
    "email": "zhangsan@example.com",
    "phone": "13800138000",
    "address": "北京市海淀区",
    "createTime": "2024-01-01T10:00:00",
    "updateTime": "2024-01-01T10:00:00"
  }
}
```

**错误响应:**
```json
{
  "code": 500,
  "message": "学号已存在: 2024001",
  "data": null
}
```

---

### 2. 根据ID查询学生

**接口地址:** `GET /api/students/{id}`

**路径参数:**
- `id`: 学生ID

**请求示例:**
```
GET /api/students/1
```

**响应示例:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "studentNumber": "2024001",
    "name": "张三",
    "gender": "男",
    "age": 20,
    "major": "计算机科学与技术",
    "className": "软件1班",
    "email": "zhangsan@example.com",
    "phone": "13800138000",
    "address": "北京市海淀区",
    "createTime": "2024-01-01T10:00:00",
    "updateTime": "2024-01-01T10:00:00"
  }
}
```

**错误响应:**
```json
{
  "code": 500,
  "message": "学生不存在: id=1",
  "data": null
}
```

---

### 3. 根据学号查询学生

**接口地址:** `GET /api/students/number/{studentNumber}`

**路径参数:**
- `studentNumber`: 学号

**请求示例:**
```
GET /api/students/number/2024001
```

**响应示例:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "studentNumber": "2024001",
    "name": "张三",
    ...
  }
}
```

---

### 4. 查询所有学生

**接口地址:** `GET /api/students`

**请求示例:**
```
GET /api/students
```

**响应示例:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "studentNumber": "2024001",
      "name": "张三",
      ...
    },
    {
      "id": 2,
      "studentNumber": "2024002",
      "name": "李四",
      ...
    }
  ]
}
```

---

### 5. 根据姓名模糊查询

**接口地址:** `GET /api/students/search?name={name}`

**查询参数:**
- `name`: 姓名关键字

**请求示例:**
```
GET /api/students/search?name=张
```

**响应示例:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "studentNumber": "2024001",
      "name": "张三",
      ...
    },
    {
      "id": 3,
      "studentNumber": "2024003",
      "name": "张伟",
      ...
    }
  ]
}
```

---

### 6. 根据专业查询

**接口地址:** `GET /api/students/major/{major}`

**路径参数:**
- `major`: 专业名称

**请求示例:**
```
GET /api/students/major/计算机科学与技术
```

**响应示例:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "studentNumber": "2024001",
      "name": "张三",
      "major": "计算机科学与技术",
      ...
    }
  ]
}
```

---

### 7. 根据班级查询

**接口地址:** `GET /api/students/class/{className}`

**路径参数:**
- `className`: 班级名称

**请求示例:**
```
GET /api/students/class/软件1班
```

**响应示例:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "studentNumber": "2024001",
      "name": "张三",
      "className": "软件1班",
      ...
    }
  ]
}
```

---

### 8. 更新学生信息

**接口地址:** `PUT /api/students/{id}`

**路径参数:**
- `id`: 学生ID

**请求示例:**
```json
PUT /api/students/1

{
  "studentNumber": "2024001",
  "name": "张三",
  "gender": "男",
  "age": 21,
  "major": "软件工程",
  "className": "软件2班",
  "email": "zhangsan@example.com",
  "phone": "13800138000",
  "address": "北京市朝阳区"
}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "学生信息更新成功",
  "data": {
    "id": 1,
    "studentNumber": "2024001",
    "name": "张三",
    "gender": "男",
    "age": 21,
    "major": "软件工程",
    "className": "软件2班",
    "email": "zhangsan@example.com",
    "phone": "13800138000",
    "address": "北京市朝阳区",
    "createTime": "2024-01-01T10:00:00",
    "updateTime": "2024-01-01T11:00:00"
  }
}
```

**错误响应:**
```json
{
  "code": 500,
  "message": "学生不存在: id=1",
  "data": null
}
```

---

### 9. 删除学生

**接口地址:** `DELETE /api/students/{id}`

**路径参数:**
- `id`: 学生ID

**请求示例:**
```
DELETE /api/students/1
```

**响应示例:**
```json
{
  "code": 200,
  "message": "学生删除成功",
  "data": null
}
```

**错误响应:**
```json
{
  "code": 500,
  "message": "学生不存在: id=1",
  "data": null
}
```

---

### 10. 批量删除学生

**接口地址:** `DELETE /api/students/batch`

**请求示例:**
```json
DELETE /api/students/batch

[1, 2, 3]
```

**响应示例:**
```json
{
  "code": 200,
  "message": "批量删除成功",
  "data": null
}
```

---

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 参数校验失败 |
| 500 | 业务异常或服务器错误 |

## 常见错误信息

- `学号不能为空`: 创建或更新学生时未提供学号
- `姓名不能为空`: 创建或更新学生时未提供姓名
- `邮箱格式不正确`: 邮箱格式不符合规范
- `手机号格式不正确`: 手机号格式不符合规范 (需为11位数字,以1开头)
- `学号已存在: xxx`: 学号重复
- `学生不存在: id=xxx`: 根据ID未找到学生
- `学生不存在: studentNumber=xxx`: 根据学号未找到学生

## 数据库配置

在 `application.yml` 中配置数据库连接信息:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/student_management
    username: root
    password: root
```

**数据库初始化SQL:**

```sql
CREATE DATABASE IF NOT EXISTS student_management DEFAULT CHARACTER SET utf8mb4;

USE student_management;

-- 表会由 JPA 自动创建
```

## 测试建议

使用 Postman 或 curl 进行接口测试:

**示例: 创建学生**
```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{
    "studentNumber": "2024001",
    "name": "张三",
    "gender": "男",
    "age": 20,
    "major": "计算机科学与技术",
    "className": "软件1班",
    "email": "zhangsan@example.com",
    "phone": "13800138000",
    "address": "北京市海淀区"
  }'
```

**示例: 查询所有学生**
```bash
curl -X GET http://localhost:8080/api/students
```

**示例: 更新学生**
```bash
curl -X PUT http://localhost:8080/api/students/1 \
  -H "Content-Type: application/json" \
  -d '{
    "studentNumber": "2024001",
    "name": "张三",
    "gender": "男",
    "age": 21,
    "major": "软件工程",
    "className": "软件2班",
    "email": "zhangsan@example.com",
    "phone": "13800138000",
    "address": "北京市朝阳区"
  }'
```

**示例: 删除学生**
```bash
curl -X DELETE http://localhost:8080/api/students/1
```
