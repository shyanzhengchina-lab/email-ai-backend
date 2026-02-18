# 后端扩展功能开发进度

## 1. 用户认证系统 ✅ 90%

### 已完成
- ✅ User 实体模型
- ✅ JWT 工具类（生成、验证、解析）
- ✅ UserDetailsService 实现
- ✅ JWT 认证过滤器
- ✅ Security 配置
- ✅ 密码加密（BCrypt）
- ✅ 用户注册 API
- ✅ 用户登录 API
- ✅ UserRepository
- ✅ AuthService
- ✅ AuthController
- ✅ DTO 类（RegisterRequest, LoginRequest, AuthResponse）

### 待完成
- [ ] 刷新 Token 功能
- [ ] 密码重置功能
- [ ] 邮箱验证
- [ ] 用户信息更新 API

### API 接口
```
POST /api/auth/register - 用户注册
POST /api/auth/login - 用户登录
```

### 使用说明
1. 所有 API（除了 /api/auth/** 和 /api/health）都需要 JWT Token
2. 在请求头中添加：`Authorization: Bearer <token>`
3. Token 有效期：24小时（可配置）

---

## 2. 邮件发送功能 ⏳ 准备开始

### 计划实现
- [ ] 发送邮件 API
- [ ] SMTP 发送实现
- [ ] 草稿保存
- [ ] 发送队列
- [ ] 发送历史记录
- [ ] 附件支持

### 数据模型
```java
SentEmail {
    id, accountId, to, cc, bcc, subject,
    content, sentDate, status, attachments
}

Draft {
    id, accountId, to, subject, content,
    savedDate, attachments
}
```

---

## 3. 附件处理功能 ⏳ 准备开始

### 计划实现
- [ ] 附件下载
- [ ] 附件存储（本地/云存储）
- [ ] 附件预览
- [ ] 附件上传
- [ ] 附件大小限制
- [ ] 附件类型检测

### 数据模型
```java
Attachment {
    id, emailId, filename, fileSize,
    contentType, storagePath, uploadDate
}
```

---

## 4. 高级搜索功能 ⏳ 准备开始

### 计划实现
- [ ] Elasticsearch 集成
- [ ] 全文搜索
- [ ] 高级搜索条件
- [ ] 搜索结果高亮
- [ ] 搜索历史
- [ ] 搜索建议

---

## 5. 邮件规则功能 ⏳ 准备开始

### 计划实现
- [ ] 自动分类规则
- [ ] 自动转发规则
- [ ] 垃圾邮件过滤
- [ ] 规则管理 API
- [ ] 规则执行引擎

### 数据模型
```java
EmailRule {
    id, userId, name, conditions,
    actions, priority, enabled
}
```

---

## 配置更新

### application.properties 新增配置
```properties
# JWT 配置
jwt.secret=mySecretKeyForEmailAISystemThatIsLongEnoughForHS512Algorithm
jwt.expiration=86400000

# 文件上传配置
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# 附件存储路径
app.attachment.storage-path=/var/emailai/attachments
```

---

## 数据库更新

### 新增表
```sql
-- 用户表
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    last_login TIMESTAMP
);

-- 用户角色表
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role)
);

-- 更新 email_accounts 表
ALTER TABLE email_accounts
ADD COLUMN user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE;

-- 发送邮件表
CREATE TABLE sent_emails (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES email_accounts(id),
    to_address VARCHAR(255) NOT NULL,
    cc_address TEXT,
    bcc_address TEXT,
    subject VARCHAR(500),
    content TEXT,
    sent_date TIMESTAMP,
    status VARCHAR(20),
    created_at TIMESTAMP NOT NULL
);

-- 草稿表
CREATE TABLE drafts (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES email_accounts(id),
    to_address VARCHAR(255),
    subject VARCHAR(500),
    content TEXT,
    saved_date TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- 附件表
CREATE TABLE attachments (
    id BIGSERIAL PRIMARY KEY,
    email_id BIGINT REFERENCES emails(id) ON DELETE CASCADE,
    filename VARCHAR(255) NOT NULL,
    file_size BIGINT,
    content_type VARCHAR(100),
    storage_path VARCHAR(500),
    upload_date TIMESTAMP NOT NULL
);

-- 邮件规则表
CREATE TABLE email_rules (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    conditions TEXT NOT NULL,
    actions TEXT NOT NULL,
    priority INTEGER DEFAULT 0,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL
);
```

---

## 下一步计划

1. ✅ 完成用户认证系统
2. ⏳ 实现邮件发送功能
3. ⏳ 实现附件处理功能
4. ⏳ 集成 Elasticsearch
5. ⏳ 实现邮件规则引擎

---

## 测试计划

### 用户认证测试
```bash
# 注册用户
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "fullName": "Test User"
  }'

# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'

# 使用 Token 访问受保护的 API
curl -X GET http://localhost:8080/api/accounts \
  -H "Authorization: Bearer <your-token>"
```
