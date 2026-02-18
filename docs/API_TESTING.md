# API 测试示例

## 1. 添加邮箱账号

### QQ 邮箱示例
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "email": "your-email@qq.com",
    "authCode": "your-qq-auth-code"
  }'
```

### 163 邮箱示例
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "email": "your-email@163.com",
    "authCode": "your-163-auth-code"
  }'
```

### Gmail 示例
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "email": "your-email@gmail.com",
    "authCode": "your-app-password"
  }'
```

## 2. 获取所有账号

```bash
curl -X GET http://localhost:8080/api/accounts
```

## 3. 获取单个账号

```bash
curl -X GET http://localhost:8080/api/accounts/1
```

## 4. 手动同步邮件

```bash
curl -X POST http://localhost:8080/api/accounts/1/sync
```

## 5. 获取邮件列表

```bash
# 获取第一页，每页20条
curl -X GET "http://localhost:8080/api/emails?accountId=1&page=0&size=20"

# 获取第二页
curl -X GET "http://localhost:8080/api/emails?accountId=1&page=1&size=20"
```

## 6. 获取邮件详情

```bash
curl -X GET http://localhost:8080/api/emails/1
```

## 7. 标记邮件为已读

```bash
curl -X PUT http://localhost:8080/api/emails/1/read
```

## 8. 删除邮件

```bash
curl -X DELETE http://localhost:8080/api/emails/1
```

## 9. 获取未读邮件数量

```bash
curl -X GET "http://localhost:8080/api/emails/unread-count?accountId=1"
```

## 10. 删除账号

```bash
curl -X DELETE http://localhost:8080/api/accounts/1
```

## AI 分析功能

### 11. 分析单封邮件

```bash
curl -X POST http://localhost:8080/api/ai/analyze/1
```

### 12. 重新分析邮件

```bash
# 清除之前的 AI 分析结果并重新分析
curl -X POST http://localhost:8080/api/ai/reanalyze/1
```

### 13. 批量分析未处理邮件

```bash
# 分析指定账号下所有未处理的邮件
curl -X POST "http://localhost:8080/api/ai/batch-analyze?accountId=1"
```

### 14. 获取 AI 统计信息

```bash
curl -X GET http://localhost:8080/api/ai/stats/1
```

响应示例：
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

### 15. 按分类获取邮件

```bash
# 获取工作类邮件
curl -X GET "http://localhost:8080/api/emails/by-category?accountId=1&category=工作"

# 其他分类：个人、通知、营销、社交、财务、其他
curl -X GET "http://localhost:8080/api/emails/by-category?accountId=1&category=通知"
```

### 16. 按优先级获取邮件

```bash
# 获取优先级 >= 4 的邮件（高优先级）
curl -X GET "http://localhost:8080/api/emails/by-priority?accountId=1&minPriority=4"

# 获取优先级 >= 5 的邮件（最高优先级）
curl -X GET "http://localhost:8080/api/emails/by-priority?accountId=1&minPriority=5"
```

## 响应格式

所有 API 响应都遵循统一格式：

### 成功响应
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    // 具体数据
  }
}
```

### 错误响应
```json
{
  "success": false,
  "message": "错误信息",
  "data": null
}
```

## 邮箱授权码获取方法

### QQ 邮箱
1. 登录 QQ 邮箱
2. 设置 -> 账户
3. 开启 IMAP/SMTP 服务
4. 生成授权码

### 163 邮箱
1. 登录 163 邮箱
2. 设置 -> POP3/SMTP/IMAP
3. 开启 IMAP/SMTP 服务
4. 设置客户端授权密码

### Gmail
1. 登录 Google 账户
2. 安全性 -> 两步验证（必须开启）
3. 应用专用密码
4. 生成应用密码

## 注意事项

1. 首次添加账号会自动同步最近 100 封邮件
2. 系统每 5 分钟自动同步一次所有账号的新邮件
3. 可以手动触发同步
4. 邮件内容会自动提取纯文本（去除 HTML 标签）
5. 支持检测邮件是否有附件
6. 新同步的邮件会自动触发 AI 分析
7. AI 分析是异步执行的，可能需要几秒到几分钟完成

## AI 功能说明

### 邮件摘要
自动生成 2-3 句话的邮件核心内容摘要，帮助快速了解邮件主旨。

### 任务提取
从邮件中自动识别和提取待办事项，以列表形式呈现。

### 情感分析
分析邮件的情感倾向：
- **积极**：正面、友好的邮件
- **中性**：普通的工作邮件
- **消极**：负面、抱怨的邮件
- **紧急**：需要立即处理的紧急邮件

### 智能回复
根据邮件内容生成专业、礼貌的回复建议，节省回复时间。

### 邮件分类
自动将邮件分类到以下类别：
- **工作**：工作相关邮件
- **个人**：私人邮件
- **通知**：系统通知、订阅更新
- **营销**：广告、促销邮件
- **社交**：社交媒体通知
- **财务**：账单、交易通知
- **其他**：无法明确分类的邮件

### 优先级评估
自动评估邮件优先级（1-5）：
- **1**：非常低（垃圾邮件、营销邮件）
- **2**：低（一般通知）
- **3**：中等（普通工作邮件）
- **4**：高（重要工作邮件、需要回复）
- **5**：非常高（紧急、重要决策）

## 配置 OpenAI API

在 `application.properties` 中配置：

```properties
spring.ai.openai.api-key=your-openai-api-key
spring.ai.openai.chat.options.model=gpt-3.5-turbo
spring.ai.openai.chat.options.temperature=0.7
```

支持的模型：
- `gpt-3.5-turbo`（推荐，性价比高）
- `gpt-4`（更准确，但成本更高）
- `gpt-4-turbo`（速度快，准确度高）
