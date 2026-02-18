# API 测试指南

## 前提条件

在测试 API 之前，请确保：

1. ✅ 已安装 JDK 17+
2. ✅ 已安装 Maven 3.6+
3. ✅ PostgreSQL 数据库已运行
4. ✅ Redis 已运行
5. ✅ 已配置 `application.properties`
6. ✅ 已获取 OpenAI API Key（用于 AI 功能）

## 启动应用

### 方式一：使用 Maven

```bash
cd email-ai-backend
mvn spring-boot:run
```

### 方式二：打包后运行

```bash
cd email-ai-backend
mvn clean package -DskipTests
java -jar target/email-ai-backend-1.0.0.jar
```

应用启动后，访问 http://localhost:8080

## 测试方法

### 方法一：使用测试脚本

#### Linux/Mac:
```bash
cd email-ai-backend
chmod +x test-api.sh
./test-api.sh
```

#### Windows:
```bash
cd email-ai-backend
test-api.bat
```

### 方法二：使用 Postman

1. 打开 Postman
2. 导入 `Email-AI-Backend.postman_collection.json`
3. 修改变量：
   - `baseUrl`: http://localhost:8080
   - `accountId`: 你的账号ID
   - `emailId`: 你的邮件ID
4. 开始测试

### 方法三：使用 curl 命令

#### 1. 添加邮箱账号

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "email": "your-email@qq.com",
    "authCode": "your-auth-code"
  }'
```

**响应示例：**
```json
{
  "success": true,
  "message": "邮箱账号添加成功",
  "data": {
    "id": 1,
    "email": "your-email@qq.com",
    "imapHost": "imap.qq.com",
    "imapPort": 993,
    "smtpHost": "smtp.qq.com",
    "smtpPort": 465,
    "lastSyncTime": null,
    "createdAt": "2024-02-17T10:30:00"
  }
}
```

#### 2. 获取邮件列表

```bash
curl http://localhost:8080/api/emails?accountId=1&page=0&size=10
```

**响应示例：**
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "content": [
      {
        "id": 1,
        "subject": "项目进度更新",
        "fromAddress": "colleague@company.com",
        "toAddress": "your-email@qq.com",
        "receivedDate": "2024-02-17T09:00:00",
        "isRead": false,
        "aiSummary": "本周项目进度正常，已完成前端开发。",
        "aiSentiment": "中性",
        "aiCategory": "工作",
        "aiPriority": 3,
        "aiProcessed": true
      }
    ],
    "totalElements": 50,
    "totalPages": 5,
    "size": 10,
    "number": 0
  }
}
```

#### 3. 获取 AI 统计

```bash
curl http://localhost:8080/api/ai/stats/1
```

**响应示例：**
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "totalEmails": 100,
    "processedEmails": 95,
    "unprocessedEmails": 5,
    "positiveEmails": 30,
    "negativeEmails": 10,
    "urgentEmails": 15
  }
}
```

#### 4. 按分类查询

```bash
# 工作邮件
curl "http://localhost:8080/api/emails/by-category?accountId=1&category=工作"

# 通知邮件
curl "http://localhost:8080/api/emails/by-category?accountId=1&category=通知"
```

#### 5. 按优先级查询

```bash
# 高优先级邮件 (>= 4)
curl "http://localhost:8080/api/emails/by-priority?accountId=1&minPriority=4"

# 最高优先级邮件 (>= 5)
curl "http://localhost:8080/api/emails/by-priority?accountId=1&minPriority=5"
```

## 测试流程建议

### 第一步：添加账号并同步

1. 添加邮箱账号（会自动触发同步）
2. 等待 1-2 分钟，让邮件同步完成
3. 查看日志确认同步状态

### 第二步：查看邮件

1. 获取邮件列表
2. 查看邮件详情
3. 检查 AI 分析结果

### 第三步：测试 AI 功能

1. 查看 AI 统计信息
2. 如果有未处理邮件，触发批量分析
3. 等待分析完成（异步处理）
4. 再次查看邮件详情，确认 AI 字段已填充

### 第四步：测试分类和优先级

1. 按分类查询邮件
2. 按优先级查询邮件
3. 验证分类和优先级是否合理

## 常见测试场景

### 场景一：测试邮件同步

```bash
# 1. 添加账号
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"email":"test@qq.com","authCode":"xxx"}'

# 2. 等待自动同步完成（查看日志）

# 3. 查看邮件列表
curl "http://localhost:8080/api/emails?accountId=1&page=0&size=10"

# 4. 手动触发同步
curl -X POST http://localhost:8080/api/accounts/1/sync
```

### 场景二：测试 AI 分析

```bash
# 1. 查看未处理邮件数量
curl http://localhost:8080/api/ai/stats/1

# 2. 批量分析
curl -X POST "http://localhost:8080/api/ai/batch-analyze?accountId=1"

# 3. 等待 30 秒

# 4. 查看邮件详情，确认 AI 字段
curl http://localhost:8080/api/emails/1

# 5. 重新分析某封邮件
curl -X POST http://localhost:8080/api/ai/reanalyze/1
```

### 场景三：测试邮件管理

```bash
# 1. 获取未读数量
curl "http://localhost:8080/api/emails/unread-count?accountId=1"

# 2. 标记为已读
curl -X PUT http://localhost:8080/api/emails/1/read

# 3. 再次查看未读数量
curl "http://localhost:8080/api/emails/unread-count?accountId=1"

# 4. 删除邮件
curl -X DELETE http://localhost:8080/api/emails/1
```

## 验证清单

- [ ] 能成功添加邮箱账号
- [ ] 邮件能自动同步
- [ ] 能查看邮件列表和详情
- [ ] AI 分析能正常工作
- [ ] 邮件分类准确
- [ ] 优先级评估合理
- [ ] 能按分类查询
- [ ] 能按优先级查询
- [ ] 能标记已读/未读
- [ ] 定时任务正常运行（每5分钟）

## 故障排查

### 问题：邮件同步失败

**检查项：**
1. 授权码是否正确
2. IMAP 服务是否开启
3. 网络连接是否正常
4. 查看日志错误信息

### 问题：AI 分析没有结果

**检查项：**
1. OpenAI API Key 是否配置
2. 网络能否访问 OpenAI API
3. API 配额是否充足
4. 查看日志中的 AI 相关错误

### 问题：服务启动失败

**检查项：**
1. PostgreSQL 是否运行
2. Redis 是否运行
3. 数据库连接配置是否正确
4. 端口 8080 是否被占用

## 性能测试

### 测试邮件同步性能

```bash
# 记录开始时间
time curl -X POST http://localhost:8080/api/accounts/1/sync

# 查看日志中的同步时间
tail -f logs/spring.log | grep "Sync completed"
```

### 测试 AI 分析性能

```bash
# 分析单封邮件的时间
time curl -X POST http://localhost:8080/api/ai/analyze/1

# 批量分析的时间
time curl -X POST "http://localhost:8080/api/ai/batch-analyze?accountId=1"
```

## 下一步

测试完成后，可以：
1. 开发前端界面
2. 添加更多 AI 功能
3. 优化性能
4. 添加用户认证
5. 部署到生产环境
