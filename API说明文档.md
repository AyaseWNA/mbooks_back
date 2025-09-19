# 后端API文档

版本: v1.0  
基础URL: http://localhost:8080
更新时间: 2025-01-12

## 项目架构
- 控制器：[AuthController.java](houduan/src/main/java/com/example/houduan/controller/AuthController.java) - 认证相关
- 控制器：[UserController.java](houduan/src/main/java/com/example/houduan/controller/UserController.java) - 用户管理
- 控制器：[BookController.java](houduan/src/main/java/com/example/houduan/controller/BookController.java) - 图书管理
- 控制器：[DataController.java](houduan/src/main/java/com/example/houduan/controller/DataController.java) - 数据管理
- 安全配置：[SecurityConfig.java](houduan/src/main/java/com/example/houduan/config/SecurityConfig.java) - 安全配置

## 统一响应格式
所有接口统一返回以下格式：
```json
{
  "success": true,
  "message": "操作成功",
  "data": {}
}
```

### HTTP状态码
- 200 OK：操作成功
- 400 Bad Request：请求参数错误
- 401 Unauthorized：未认证或令牌无效
- 403 Forbidden：权限不足
- 404 Not Found：资源不存在
- 409 Conflict：资源冲突（如用户名已存在）
- 500 Internal Server Error：服务器内部错误

## 鉴权说明
- **公开接口**：注册、登录、忘记密码、重置密码
- **登录接口**：获取当前用户、登出、个人信息管理、修改密码
- **管理员接口**：用户列表、用户状态管理、用户删除
- **令牌传递**：Authorization: Bearer {accessToken}

---

## 一、认证接口 (Auth)

### 1. 用户注册
**接口**: `POST /api/auth/register`  
**权限**: 公开  
**说明**: 注册新用户，默认状态为PENDING（待邮箱验证）

**请求体**:
```json
{
  "username": "testuser",
  "email": "test@example.com",
  "password": "password123",
  "confirmPassword": "password123"
}
```

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "注册成功",
  "data": {
    "userId": 1,
    "username": "testuser",
    "email": "test@example.com",
    "role": "USER"
  }
}
```

**失败情况**:
- 400: 参数为空、密码不一致
- 409: 用户名或邮箱已存在

**curl示例**:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username":"testuser",
    "email":"test@example.com",
    "password":"password123",
    "confirmPassword":"password123"
  }'
```

### 2. 用户登录
**接口**: `POST /api/auth/login`  
**权限**: 公开

**请求体**:
```json
{
  "usernameOrEmail": "testuser",
  "password": "password123"
}
```

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "登录成功（令牌签发待实现）",
  "data": {
    "accessToken": "TO_BE_IMPLEMENTED",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "user": {
      "id": 1,
      "username": "testuser",
      "email": "test@example.com",
      "role": "USER"
    }
  }
}
```

**失败情况**:
- 400: 用户名/邮箱或密码为空
- 401: 用户不存在或密码错误

### 3. 获取当前用户信息
**接口**: `GET /api/auth/me`  
**权限**: 登录用户  
**请求头**: `Authorization: Bearer {token}`

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "Token有效（占位）",
  "data": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "role": "USER",
    "emailVerified": false
  }
}
```

### 4. 用户登出
**接口**: `POST /api/auth/logout`  
**权限**: 登录用户  
**说明**: 无状态JWT实现，前端直接删除令牌即可

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "退出登录成功",
  "data": null
}
```

### 5. 发送验证邮件
**接口**: `POST /api/auth/send-email`  
**权限**: 公开  
**说明**: 发送6位数字验证码到指定邮箱

**请求体**:
```json
{
  "email": "test@example.com"
}
```

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "验证码已发送，请检查邮箱",
  "data": null
}
```

**失败情况**:
- 400: 邮箱地址为空
- 500: 邮件发送失败

### 6. 验证邮箱
**接口**: `POST /api/auth/verify-email`  
**权限**: 公开  
**说明**: 验证邮箱验证码，成功后用户状态变为ACTIVE

**请求体**:
```json
{
  "email": "test@example.com",
  "VerifyCode": "123456"
}
```

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "验证成功",
  "data": null
}
```

**失败情况**:
- 400: 邮箱或验证码为空、验证码错误
- 404: 用户不存在

### 7. 忘记密码
**接口**: `POST /api/auth/forgot-password`  
**权限**: 公开  
**说明**: 请求发送密码重置邮件（当前为占位实现）

**请求体**:
```json
{
  "email": "test@example.com"
}
```

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "若邮箱存在，已发送找回密码邮件（占位）",
  "data": null
}
```

### 8. 重置密码
**接口**: `POST /api/auth/reset-password`  
**权限**: 公开  
**说明**: 通过重置令牌重置密码（当前为占位实现）

**请求体**:
```json
{
  "token": "reset-token",
  "newPassword": "newpassword123",
  "confirmPassword": "newpassword123"
}
```

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "密码重置成功（占位）",
  "data": null
}
```

---

## 二、用户管理接口 (Users)

### 1. 获取个人信息
**接口**: `GET /api/users/profile`  
**权限**: 登录用户

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "获取个人信息成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "role": "USER",
    "status": "ACTIVE",
    "realName": "张三",
    "avatarUrl": "http://example.com/avatar.jpg",
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-20T14:25:30",
    "lastLoginAt": "2024-01-20T14:25:30"
  }
}
```

### 2. 更新个人信息
**接口**: `PUT /api/users/profile`  
**权限**: 登录用户

**请求体**:
```json
{
  "realName": "李四",
  "avatarUrl": "http://example.com/new-avatar.jpg"
}
```

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "个人信息更新成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "realName": "李四",
    "avatarUrl": "http://example.com/new-avatar.jpg"
  }
}
```

### 3. 修改密码
**接口**: `PUT /api/users/change-password`  
**权限**: 登录用户

**请求体**:
```json
{
  "currentPassword": "oldpassword123",
  "newPassword": "newpassword123",
  "confirmPassword": "newpassword123"
}
```

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "密码修改成功",
  "data": null
}
```

**失败情况**:
- 400: 当前密码错误或新密码不一致
- 404: 用户不存在

### 4. 获取用户列表 (管理员)
**接口**: `GET /api/users?page=0&size=10&keyword=test`  
**权限**: 管理员

**查询参数**:
- `page`: 页码，从0开始，默认0
- `size`: 每页大小，默认10
- `keyword`: 搜索关键词（可选）

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "获取用户列表成功",
  "data": {
    "content": [
      {
        "id": 1,
        "username": "testuser",
        "email": "test@example.com",
        "role": "USER",
        "status": "ACTIVE",
        "realName": "张三",
        "createdAt": "2024-01-15T10:30:00"
      }
    ],
    "totalElements": 1,
    "totalPages": 1,
    "pageNumber": 0,
    "pageSize": 10
  }
}
```

### 5. 更新用户状态 (管理员)
**接口**: `PUT /api/users/{id}/status?status=DISABLED`  
**权限**: 管理员

**路径参数**: 
- `id`: 用户ID

**查询参数**: 
- `status`: 状态值（ACTIVE, DISABLED, PENDING）

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "用户状态更新成功",
  "data": null
}
```

**失败情况**:
- 400: 无效状态值
- 404: 用户不存在

### 6. 删除用户 (管理员)
**接口**: `DELETE /api/users/{id}`  
**权限**: 管理员

**路径参数**: 
- `id`: 用户ID

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "用户删除成功",
  "data": null
}
```

---

## 三、图书管理接口 (Books)

### 1. 获取所有图书
**接口**: `GET /api/books`  
**权限**: 公开

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "获取图书列表成功",
  "data": [
    {
      "id": 1,
      "title": "Java编程思想",
      "author": "Bruce Eckel",
      "isbn": "978-0131872486"
    }
  ]
}
```

### 2. 根据ID获取图书
**接口**: `GET /api/books/{id}`  
**权限**: 公开

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "获取图书成功",
  "data": {
    "id": 1,
    "title": "Java编程思想",
    "author": "Bruce Eckel",
    "isbn": "978-0131872486"
  }
}
```

### 3. 新增图书
**接口**: `POST /api/books`  
**权限**: 管理员

**请求体**:
```json
{
  "title": "Spring Boot实战",
  "author": "Craig Walls",
  "isbn": "978-7115404671"
}
```

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "图书添加成功",
  "data": {
    "id": 2,
    "title": "Spring Boot实战",
    "author": "Craig Walls",
    "isbn": "978-7115404671"
  }
}
```

### 4. 更新图书
**接口**: `PUT /api/books/{id}`  
**权限**: 管理员

**请求体**:
```json
{
  "title": "Spring Boot实战（第2版）",
  "author": "Craig Walls",
  "isbn": "978-7115404671"
}
```

### 5. 删除图书
**接口**: `DELETE /api/books/{id}`  
**权限**: 管理员

### 6. 搜索图书
**接口**: `GET /api/books/search?keyword=Java`  
**权限**: 公开

**查询参数**:
- `keyword`: 搜索关键词（书名、作者）

### 7. 统计图书数量
**接口**: `GET /api/books/count`  
**权限**: 公开

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "统计完成",
  "data": 15
}
```

---

## 四、数据管理接口 (Data)

### 1. 初始化测试数据
**接口**: `POST /api/data/init`  
**权限**: 管理员  
**说明**: 初始化8本测试图书数据

**成功响应** (200 OK):
```json
{
  "success": true,
  "message": "测试数据初始化成功，共添加 8 本图书",
  "data": 8
}
```

### 2. 清空所有数据
**接口**: `POST /api/data/clear`  
**权限**: 管理员  
**说明**: 清空所有图书数据，谨慎使用

### 3. 重置数据
**接口**: `POST /api/data/reset`  
**权限**: 管理员  
**说明**: 清空现有数据并重新初始化测试数据

---

## 五、数据模型

### UserStatus 枚举
- `ACTIVE`: 已激活
- `DISABLED`: 已禁用  
- `PENDING`: 待验证（新注册用户默认状态）

### UserRole 枚举
- `USER`: 普通用户
- `ADMIN`: 管理员

### User 实体字段
- `id`: 用户ID
- `username`: 用户名（唯一）
- `email`: 邮箱（唯一）
- `password`: 加密密码
- `role`: 用户角色
- `status`: 用户状态
- `realName`: 真实姓名（可选）
- `avatarUrl`: 头像URL（可选）
- `createdAt`: 创建时间
- `updatedAt`: 更新时间
- `lastLoginAt`: 最后登录时间

### Book 实体字段
- `id`: 图书ID
- `title`: 书名
- `author`: 作者
- `isbn`: ISBN号

---

## 六、开发状态说明

### ✅ 已实现功能
- 用户注册/登录（基础版本）
- 邮箱验证码发送/验证
- 用户信息管理
- 图书CRUD操作
- 数据初始化管理
- 统一响应格式
- 跨域支持

### 🚧 待完善功能
- JWT令牌生成/验证
- 密码加密（BCrypt）
- 权限控制（Spring Security）
- 忘记密码/重置密码
- 输入验证（@Valid）
- DTO映射（隐藏敏感字段）

### 🔒 安全建议
1. 启用密码加密存储
2. 实现JWT认证授权
3. 添加请求频率限制
4. 完善输入验证
5. 隐藏敏感信息返回
6. 添加操作日志

---

## 七、前端对接示例

### Axios配置
```javascript
import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 5000
})

// 请求拦截器 - 添加认证头
api.interceptors.request.use(config => {
  const token = localStorage.getItem('accessToken')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器 - 统一错误处理
api.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      // 令牌失效，跳转登录
      localStorage.removeItem('accessToken')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)
```

### 使用示例
```javascript
// 用户注册
const register = async (userData) => {
  const response = await api.post('/api/auth/register', userData)
  return response
}

// 用户登录
const login = async (credentials) => {
  const response = await api.post('/api/auth/login', credentials)
  if (response.success) {
    localStorage.setItem('accessToken', response.data.accessToken)
  }
  return response
}

// 获取用户列表
const getUsers = async (page = 0, size = 10, keyword = '') => {
  const response = await api.get('/api/users', {
    params: { page, size, keyword }
  })
  return response
}
```

---

## 八、测试说明

### 快速测试命令
```bash
# 注册用户
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"123456","confirmPassword":"123456"}'

# 初始化图书数据
curl -X POST http://localhost:8080/api/data/init

# 获取图书列表
curl -X GET http://localhost:8080/api/books
```

### 邮箱验证测试流程
1. 发送验证码：`POST /api/auth/send-email`
2. 查收邮件获取6位验证码
3. 验证邮箱：`POST /api/auth/verify-email`
4. 用户状态从PENDING变为ACTIVE

---

**文档版本**: v1.0  
**最后更新**: 2025-01-12  
**维护者**: 开发团队