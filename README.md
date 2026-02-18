# Email AI Backend

基于 Spring Boot 的智能邮件管理系统后端服务。

## 功能特性

- ✅ 多邮箱账号管理
- ✅ 自动邮件同步（支持增量同步）
- ✅ 定时任务自动同步（每5分钟）
- ✅ 支持主流邮箱服务商（阿里云、QQ、163、Gmail等）
- ✅ RESTful API 接口
- ✅ 异步处理提升性能
- ✅ AI 邮件分析
  - ✅ 智能摘要生成
  - ✅ 任务提取
  - ✅ 情感分析
  - ✅ 智能回复建议
  - ✅ 邮件分类
  - ✅ 优先级评估

## 技术栈

- Java 17
- Spring Boot 3.2.2
- Spring Data JPA
- PostgreSQL
- Redis
- Jakarta Mail
- Spring AI (OpenAI)
- Lombok

## 快速开始

### 前置要求

- JDK 17+
- Maven 3.6+
- PostgreSQL 12+
- Redis 6+

### 安装步骤

1. 克隆项目

2. 创建数据库
```sql
CREATE DATABASE emailai;
```

3. 配置文件
复制 `application.properties.example` 为 `application.properties` 并修改配置：
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/emailai
spring.datasource.username=your_username
spring.datasource.password=your_password
```

4. 启动项目
```bash
mvn spring-boot:run
```

## API 接口

### 邮箱账号管理

#### 添加邮箱账号
```http
POST /api/accounts
Content-Type: application/json

{
  "email": "your-email@qq.com",
  "authCode": "your-auth-code"
}
```

#### 获取所有账号
```http
GET /api/accounts
```

#### 获取单个账号
```http
GET /api/accounts/{id}
```

#### 删除账号
```http
DELETE /api/accounts/{id}
```

#### 手动同步邮件
```http
POST /api/accounts/{id}/sync
```

### 邮件管理

#### 获取邮件列表
```http
GET /api/emails?accountId={accountId}&page=0&size=20
```

#### 获取邮件详情
```http
GET /api/emails/{id}
```

#### 标记为已读
```http
PUT /api/emails/{id}/read
```

#### 删除邮件
```http
DELETE /api/emails/{id}
```

#### 获取未读数量
```http
GET /api/emails/unread-count?accountId={accountId}
```

#### 按分类获取邮件
```http
GET /api/emails/by-category?accountId={accountId}&category=工作
```

#### 按优先级获取邮件
```http
GET /api/emails/by-priority?accountId={accountId}&minPriority=4
```

### AI 分析

#### 分析单封邮件
```http
POST /api/ai/analyze/{emailId}
```

#### 重新分析邮件
```http
POST /api/ai/reanalyze/{emailId}
```

#### 批量分析未处理邮件
```http
POST /api/ai/batch-analyze?accountId={accountId}
```

#### 获取 AI 统计信息
```http
GET /api/ai/stats/{accountId}
```

## 支持的邮箱服务商

| 服务商 | IMAP 地址 | IMAP 端口 | SMTP 地址 | SMTP 端口 |
|--------|-----------|-----------|-----------|-----------|
| 阿里云邮箱 | imap.aliyun.com | 993 | smtp.aliyun.com | 465 |
| QQ邮箱 | imap.qq.com | 993 | smtp.qq.com | 465 |
| 163邮箱 | imap.163.com | 993 | smtp.163.com | 465 |
| 126邮箱 | imap.126.com | 993 | smtp.126.com | 465 |
| Gmail | imap.gmail.com | 993 | smtp.gmail.com | 587 |
| Outlook | outlook.office365.com | 993 | smtp.office365.com | 587 |
| 企业微信邮箱 | imap.exmail.qq.com | 993 | smtp.exmail.qq.com | 465 |

## 项目结构

```
src/main/java/com/emailai/
├── config/              # 配置类
│   └── EmailProviderConfig.java
├── controller/          # 控制器
│   ├── EmailAccountController.java
│   └── EmailController.java
├── dto/                 # 数据传输对象
│   ├── ApiResponse.java
│   ├── EmailAccountRequest.java
│   ├── EmailAccountResponse.java
│   └── EmailResponse.java
├── exception/           # 异常处理
│   └── GlobalExceptionHandler.java
├── model/               # 实体类
│   ├── Email.java
│   └── EmailAccount.java
├── repository/          # 数据访问层
│   ├── EmailAccountRepository.java
│   └── EmailRepository.java
├── service/             # 业务逻辑层
│   ├── EmailAccountService.java
│   ├── EmailSchedulerService.java
│   ├── EmailService.java
│   └── EmailSyncService.java
└── EmailAiApplication.java
```

## 开发计划

- [x] 基础邮件同步功能
- [x] 多账号管理
- [x] 定时任务
- [x] RESTful API
- [x] AI 邮件摘要
- [x] AI 情感分析
- [x] AI 智能回复
- [x] 邮件分类
- [x] 优先级评估
- [ ] 附件下载和管理
- [ ] 邮件搜索
- [ ] 邮件发送功能
- [ ] 用户认证和授权

## 许可证

MIT License

