# 快速开始指南

## 环境准备

### 1. 安装依赖

- JDK 17+
- Maven 3.6+
- PostgreSQL 12+
- Redis 6+

### 2. 创建数据库

```bash
# 登录 PostgreSQL
psql -U postgres

# 创建数据库
CREATE DATABASE emailai;

# 退出
\q
```

### 3. 配置应用

复制配置文件：
```bash
cd src/main/resources
cp application.properties.example application.properties
```

编辑 `application.properties`：
```properties
# 数据库配置
spring.datasource.url=jdbc:postgresql://localhost:5432/emailai
spring.datasource.username=postgres
spring.datasource.password=your_password

# Redis 配置
spring.data.redis.host=localhost
spring.data.redis.port=6379

# OpenAI API Key
spring.ai.openai.api-key=sk-your-openai-api-key
```

### 4. 启动应用

```bash
mvn spring-boot:run
```

应用将在 http://localhost:8080 启动。

## 第一次使用

### 1. 添加邮箱账号

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "email": "your-email@qq.com",
    "authCode": "your-auth-code"
  }'
```

**获取授权码**：
- QQ邮箱：设置 -> 账户 -> 开启IMAP/SMTP -> 生成授权码
- 163邮箱：设置 -> POP3/SMTP/IMAP -> 开启服务 -> 设置授权密码

### 2. 等待同步完成

系统会自动同步最近 100 封邮件，并进行 AI 分析。可以查看日志：

```bash
tail -f logs/spring.log
```

### 3. 查看邮件列表

```bash
curl http://localhost:8080/api/emails?accountId=1&page=0&size=20
```

### 4. 查看 AI 分析结果

```bash
# 获取单封邮件详情（包含 AI 分析）
curl http://localhost:8080/api/emails/1

# 查看 AI 统计
curl http://localhost:8080/api/ai/stats/1
```

### 5. 按分类查看邮件

```bash
# 查看工作邮件
curl "http://localhost:8080/api/emails/by-category?accountId=1&category=工作"

# 查看高优先级邮件
curl "http://localhost:8080/api/emails/by-priority?accountId=1&minPriority=4"
```

## 常见问题

### Q: 邮件同步失败？
A: 检查以下几点：
1. 授权码是否正确
2. 邮箱是否开启了 IMAP 服务
3. 网络连接是否正常
4. 查看日志中的错误信息

### Q: AI 分析没有结果？
A: 可能的原因：
1. OpenAI API Key 未配置或无效
2. API 配额不足
3. 网络无法访问 OpenAI API
4. 邮件正在分析中（异步处理）

### Q: 如何手动触发 AI 分析？
A: 使用以下 API：
```bash
# 分析单封邮件
curl -X POST http://localhost:8080/api/ai/analyze/1

# 批量分析未处理邮件
curl -X POST "http://localhost:8080/api/ai/batch-analyze?accountId=1"
```

### Q: 如何停止自动同步？
A: 在 `application.properties` 中注释掉：
```properties
# spring.scheduling.enabled=false
```

或者删除 `EmailSchedulerService` 类中的 `@Scheduled` 注解。

### Q: 如何更改同步频率？
A: 修改 `EmailSchedulerService.java` 中的 `@Scheduled` 注解：
```java
@Scheduled(fixedRate = 300000)  // 300000ms = 5分钟
```

## 下一步

- 阅读 [API 测试文档](API_TESTING.md)
- 了解 [AI 功能详情](AI_FEATURES.md)
- 查看 [项目结构说明](../README.md)

## 技术支持

如遇到问题，请查看：
1. 应用日志：`logs/spring.log`
2. 数据库连接状态
3. Redis 连接状态
4. OpenAI API 状态
