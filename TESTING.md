# 如何测试 Email AI Backend

## 快速测试

### 1. 检查环境

确保已安装：
- JDK 17+
- Maven 3.6+
- PostgreSQL
- Redis

### 2. 配置数据库

```sql
-- 创建数据库
CREATE DATABASE emailai;
```

### 3. 配置应用

编辑 `src/main/resources/application.properties`：

```properties
# 数据库
spring.datasource.url=jdbc:postgresql://localhost:5432/emailai
spring.datasource.username=postgres
spring.datasource.password=your_password

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# OpenAI (用于 AI 功能)
spring.ai.openai.api-key=sk-your-api-key
```

### 4. 启动应用

```bash
mvn spring-boot:run
```

### 5. 测试健康检查

```bash
curl http://localhost:8080/api/health
```

预期响应：
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "status": "UP",
    "timestamp": "2024-02-17T10:30:00",
    "service": "Email AI Backend",
    "version": "1.0.0"
  }
}
```

### 6. 查看服务信息

```bash
curl http://localhost:8080/api/info
```

## 完整测试

### 使用测试脚本

**Windows:**
```bash
test-api.bat
```

**Linux/Mac:**
```bash
chmod +x test-api.sh
./test-api.sh
```

### 使用 Postman

1. 导入 `Email-AI-Backend.postman_collection.json`
2. 按顺序执行测试

## 测试步骤

### 步骤 1: 添加邮箱账号

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "email": "your-email@qq.com",
    "authCode": "your-qq-auth-code"
  }'
```

**获取 QQ 邮箱授权码：**
1. 登录 QQ 邮箱
2. 设置 -> 账户
3. 开启 IMAP/SMTP 服务
4. 生成授权码

### 步骤 2: 等待同步

添加账号后，系统会自动同步最近 100 封邮件。查看日志：

```bash
# 查看同步日志
tail -f logs/spring.log | grep "Sync"
```

### 步骤 3: 查看邮件

```bash
# 获取邮件列表
curl "http://localhost:8080/api/emails?accountId=1&page=0&size=10"

# 获取邮件详情
curl http://localhost:8080/api/emails/1
```

### 步骤 4: 测试 AI 功能

```bash
# 查看 AI 统计
curl http://localhost:8080/api/ai/stats/1

# 如果有未处理邮件，批量分析
curl -X POST "http://localhost:8080/api/ai/batch-analyze?accountId=1"

# 等待 30 秒后查看结果
curl http://localhost:8080/api/emails/1
```

### 步骤 5: 测试分类和优先级

```bash
# 查看工作邮件
curl "http://localhost:8080/api/emails/by-category?accountId=1&category=工作"

# 查看高优先级邮件
curl "http://localhost:8080/api/emails/by-priority?accountId=1&minPriority=4"
```

## 验证清单

完成以下测试项：

- [ ] 服务能正常启动
- [ ] 健康检查返回 UP
- [ ] 能添加邮箱账号
- [ ] 邮件能自动同步
- [ ] 能查看邮件列表
- [ ] 能查看邮件详情
- [ ] AI 分析能正常工作
- [ ] 邮件分类功能正常
- [ ] 优先级评估合理
- [ ] 能按分类查询
- [ ] 能按优先级查询
- [ ] 能标记已读
- [ ] 定时任务正常运行

## 常见问题

### Q: 服务启动失败？

**A:** 检查：
1. PostgreSQL 是否运行：`psql -U postgres -c "SELECT version();"`
2. Redis 是否运行：`redis-cli ping`
3. 端口 8080 是否被占用：`netstat -ano | findstr :8080`

### Q: 邮件同步失败？

**A:** 检查：
1. 授权码是否正确
2. 邮箱 IMAP 服务是否开启
3. 查看日志：`tail -f logs/spring.log`

### Q: AI 分析没有结果？

**A:** 检查：
1. OpenAI API Key 是否配置
2. 网络能否访问 OpenAI
3. 查看日志中的错误信息

## 更多信息

- [完整测试指南](docs/TESTING_GUIDE.md)
- [API 文档](docs/API_TESTING.md)
- [AI 功能说明](docs/AI_FEATURES.md)
- [快速开始](docs/QUICK_START.md)

## 下一步

测试通过后，可以：
1. 开发前端界面
2. 部署到服务器
3. 添加更多功能
4. 性能优化
